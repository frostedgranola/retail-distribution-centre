package com.alexs.retail.model;



import org.junit.jupiter.api.BeforeEach  ;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
class ReplenishmentRequestTest {

    private static final LocalDateTime NINE_AM = LocalDateTime.of(2026, 12, 1, 9, 0);
    private static final LocalDateTime FIVE_PM = LocalDateTime.of(2026, 12, 1, 17, 0);

    private Store store;
    private Product milk;

    // this runs before every single test so they all start with a fresh shop and a fresh milk
    @BeforeEach
    void setUp() {
        Supplier suplier = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
        milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, suplier);
        store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 4, 20);
    }

    private ReplenishmentRequest newRequest(int quantity) {
        return new ReplenishmentRequest("R001", store, milk, quantity,
              Priority.HIGH, NINE_AM, FIVE_PM, 30);
    }

    @Test
    void newRequestIsPendingWithNothingAllocated() {
        ReplenishmentRequest request = newRequest(50);

        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals(0, request.getQuantityAllocated());
        assertEquals(50, request.getRemainingQuantity());
        assertTrue(request.isOpen());
    }
    @Test
    void recordsStoreStockAtTimeOfRequest() { //
        ReplenishmentRequest request  = newRequest(50);
        store.removeStock("P001", 2);
        // the shop had 4 when we asked and now it has 2 but the request has to remeber the 4
        // its like taking a photo and the photo doesnt change when the shop does
        //assertEquals(2, request.getStockAtRequestTime());
        assertEquals(4, request.getStockAtRequestTime());
    }

    @Test
    void partialAllocationMakesRequestPartiallyFulfilled() {
        ReplenishmentRequest part_request = newRequest(50);
        part_request.recordAllocation(30);

        assertEquals(RequestStatus.PARTIALLY_FULFILLED, part_request.getStatus());
        assertEquals(20,part_request.getRemainingQuantity());
        assertTrue(part_request.isOpen());
    }

    @Test
    void fullAllocationMakesRequestFulfilled() {
        ReplenishmentRequest request = newRequest(50);
        int total = 30 + 20;

        request.recordAllocation(30);
        request.recordAllocation(20);
        //System.out.println(request.getStatus() + " left " + request.getRemainingQuantity());

        assertEquals(RequestStatus.FULFILLED, request.getStatus());
        assertEquals(0, request.getRemainingQuantity());
        assertFalse(request.isOpen());
    }


    @Test
    void cannotAllocateMoreThanRemaining() {
        ReplenishmentRequest request  = newRequest(50);

        assertThrows(IllegalArgumentException.class, () -> request.recordAllocation(51));
        // still 0 becuase the bad one shouldnt of counted at all
        assertEquals(0, request.getQuantityAllocated());
    }
    @Test
    void cannotAllocateToFulfilledRequest() {
        ReplenishmentRequest full_reqest = newRequest(50);
        full_reqest.recordAllocation(50);

        assertThrows(IllegalStateException.class, () -> full_reqest.recordAllocation(1));
    }
    @Test
    void canCancelOpenRequest() {
        ReplenishmentRequest request = newRequest(50);
        request.cancel();

        assertEquals(RequestStatus.CANCELLED, request.getStatus());
        assertThrows(IllegalStateException.class, () -> request.recordAllocation(10));}

    @Test
    void cannotCancelFulfilledRequest() {
        ReplenishmentRequest request = newRequest(50);
        request.recordAllocation(50);

        assertThrows(IllegalStateException.class, request::cancel);}

    @Test
    void isOverdueOnlyWhenOpenAndPastDeadline() {
        ReplenishmentRequest request =  newRequest(50);
        LocalDateTime six_pm = FIVE_PM.plusHours(1);

        // deadline is 5 so at 4 its fine and at 6 its late
        assertFalse(request.isOverdue( FIVE_PM.minusHours(1) ));
        assertTrue(request.isOverdue(six_pm));
        // now we give it everything it wanted so it cant be late anymore even tho its still 6
        request.recordAllocation(50);
        assertFalse(request.isOverdue(six_pm));
    }

    @Test
    void rejectsDeadlineBeforeCreation() {
        assertThrows(IllegalArgumentException.class,
           () -> new ReplenishmentRequest("R001", store, milk, 50,
          Priority.HIGH, FIVE_PM, NINE_AM, 30));
    }


}