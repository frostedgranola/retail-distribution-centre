package com.alexs.retail.service;
import com.alexs.retail.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class AllocationServiceTest {

    private static final LocalDateTime NINE_AM = LocalDateTime.of(2026, 12, 1, 9, 0);

    private InventoryManager inventory;
    private RequestManager requests;
    private AllocationService allocator;
    private Product milk;

    @BeforeEach
    void setUp() {
        inventory = new InventoryManager();
        Supplier supplier = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
        milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);
        inventory.addProduct(milk);

        inventory.addDistributionCentre(new DistributionCentre("DC01", "North Hub"));
        inventory.addDistributionCentre(new DistributionCentre("DC02", "South Hub"));

        // makes 5 shops 
        inventory.addStore(new Store("ST01", "Store 1"));
        inventory.stockProductAt("ST01", "P001", 10, 50);

        inventory.addStore(new Store("ST02", "Store 2"));
        inventory.stockProductAt("ST02", "P001", 10, 50);

        inventory.addStore(new Store("ST03", "Store 3"));
        inventory.stockProductAt("ST03", "P001", 10, 50);
        inventory.addStore(new Store("ST04", "Store 4"));
        inventory.stockProductAt("ST04", "P001", 10, 50);

        inventory.addStore(new Store("ST05", "Store 5"));
        inventory.stockProductAt("ST05", "P001", 10, 50);
        

        requests = new RequestManager(inventory);
        allocator = new AllocationService(inventory, requests);
    }

    private ReplenishmentRequest request(String storeId, int quantity, Priority priority, int deadlineHours) {
        return requests.submitRequest(storeId, "P001", quantity, priority,
           NINE_AM, NINE_AM.plusHours(deadlineHours), quantity);
    }

    private int quantityAt(String locationId) {
        return inventory.findStore(locationId)
            .map(store -> store.getQuantity("P001"))
            .orElseGet(() -> inventory.findDistributionCentre(locationId)
            .orElseThrow().getQuantity("P001"));
    }

    @Test
    void fullyFulfilsRequestWhenStockIsSufficient() {
        inventory.stockProductAt("DC01", "P001", 500, 0);
        ReplenishmentRequest r = request("ST01", 100, Priority.NORMAL, 8);

        AllocationSummary summary = allocator.allocateAll();

        assertEquals(RequestStatus.FULFILLED, r.getStatus());
        assertEquals(400, quantityAt("DC01"));
        //assertEquals(100, quantityAt("ST01"));
        assertEquals(110, quantityAt("ST01")); // forgot it already had 10
        assertEquals(1, summary.allocations().size());
        assertTrue(summary.unfulfilled().isEmpty());
    }


    @Test
    void briefExampleServesMostUrgentFirstWhenStockIsShort() {
        inventory.stockProductAt("DC01", "P001", 500, 0);
        ReplenishmentRequest urgent = request("ST01", 200, Priority.URGENT, 8);
        ReplenishmentRequest high_late = request("ST02", 150, Priority.HIGH, 24);
        ReplenishmentRequest highSoon = request("ST03", 150, Priority.HIGH, 6);
        ReplenishmentRequest normal = request("ST04", 150, Priority.NORMAL, 8);
        ReplenishmentRequest low = request("ST05", 100, Priority.LOW, 8);

        AllocationSummary summary = allocator.allocateAll();

        // everyone wants 750 all together but theres only 500 so somebody is going home with nothing
        // urgent takes 200 and the two high ones take 150 each and thats all of it gone
        assertEquals(500, summary.totalUnitsAllocated());
        assertEquals(0, quantityAt("DC01"));

        assertEquals(RequestStatus.FULFILLED, urgent.getStatus());
        assertEquals(RequestStatus.FULFILLED, highSoon.getStatus());
        assertEquals(RequestStatus.FULFILLED, high_late.getStatus());
        assertEquals(RequestStatus.PENDING, normal.getStatus());
        assertEquals(RequestStatus.PENDING,low.getStatus());
        assertEquals(2, summary.unfulfilled().size());
    }

    @Test
    void takesFromLargestDistributionCentreFirstAndSplitsIfNeeded() {
        inventory.stockProductAt("DC01", "P001", 30, 0);
        inventory.stockProductAt("DC02", "P001", 50, 0);
        ReplenishmentRequest r = request("ST01", 70, Priority.NORMAL, 8);

        AllocationSummary summary = allocator.allocateAll();

        // no warehouse has 70 on its own so it emptys the big one first and then gets the last 20 from the other one
        assertEquals(RequestStatus.FULFILLED, r.getStatus());
        assertEquals(2, summary.allocations().size());

        assertEquals("DC02", summary.allocations().get(
            0).fromLocationId());
        assertEquals(50, summary.allocations().get(0).quantity());

        assertEquals("DC01", summary.allocations().get(1).fromLocationId());
        assertEquals(20, summary.allocations().get(1).quantity());
        assertEquals(10, quantityAt("DC01"));
        
        assertEquals(0, quantityAt("DC02"));
    }

    @Test
    void partiallyFilledRequestIsCompletedAfterDelivery() {
        inventory.stockProductAt("DC01", "P001", 40, 0);
        ReplenishmentRequest half_reqest = request("ST01", 100, Priority.HIGH, 8);
        assertNotNull(half_reqest);

        allocator.allocateAll();
        assertEquals(RequestStatus.PARTIALLY_FULFILLED, half_reqest.getStatus());

        assertEquals(60, half_reqest.getRemainingQuantity());


        //
        inventory.recordDelivery("DC01", "P001", 200);
        allocator.allocateAll();

        assertEquals(RequestStatus.FULFILLED, half_reqest.getStatus());
        assertEquals( 140, quantityAt("DC01"));
    }

    @Test
    void unavailableProductIsNotAllocated() {
        inventory.stockProductAt("DC01", "P001", 500, 0);
        ReplenishmentRequest r = request("ST01", 100, Priority.URGENT, 8);

        milk.markUnavailable();

        AllocationSummary summary = allocator.allocateAll();

        assertEquals(RequestStatus.PENDING, r.getStatus());
        assertEquals(500, quantityAt("DC01"));
        assertEquals(0, summary.totalUnitsAllocated());}

    @Test
    void totalStockIsConserved() {

        inventory.stockProductAt("DC01", "P001", 300, 0);

        inventory.stockProductAt("DC02", "P001", 200, 0);
        int stock_befor = totalStockEverywhere();

        request("ST01", 250, Priority.HIGH, 8);
        request("ST02", 400, Priority.LOW, 8);
        allocator.allocateAll();

        // milk only moves around it doesnt appear or dissapear so the total has to be the same as before
        assertEquals(stock_befor, totalStockEverywhere());
    }

    private int totalStockEverywhere() {
        int total = 0;
        for (Store store : inventory.getStores()) {
            total += store.getQuantity("P001");
        }
        for (DistributionCentre dc : inventory.getDistributionCentres()) {
            total += dc.getQuantity("P001");
        }
        return total;
    }
}