package com.alexs.retail.service;
import java.util.List;
import com.alexs.retail.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RequestManagerTest {

    private static final LocalDateTime NINE_AM = LocalDateTime.of(2026, 12, 1, 9, 0);

    private RequestManager requests;

    @BeforeEach
    void setUp() {
        InventoryManager inventry = new InventoryManager();
        Supplier supplier = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
        inventry.addProduct(new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier));
        inventry.addProduct(new Product("P003", "White Loaf", Category.BAKERY, supplier));
        inventry.addStore(new Store("ST01", "Leeds Central"));
        inventry.stockProductAt("ST01", "P001", 5, 20);

        requests = new RequestManager(inventry);}

    private ReplenishmentRequest submit(Priority priority, int createdAfterMins, int deadlineAfterHours) {
        LocalDateTime created_at = NINE_AM.plusMinutes(createdAfterMins);
        return requests.submitRequest("ST01", "P001", 10, priority,
          created_at, NINE_AM.plusHours(deadlineAfterHours), 15);
    }

    @Test
    void higherPriorityComesFirstEvenIfLater() {
        ReplenishmentRequest low = submit(Priority.LOW, 0, 8);
        ReplenishmentRequest urgent = submit(Priority.URGENT, 30, 8);

        // like at the hospital if your leg fell off and broke to peices  you go in before the guy with a cold even if he was there first
        assertEquals(urgent, requests.pollNextOpen().orElseThrow());
        assertEquals(low, requests.pollNextOpen().orElseThrow());
    }

    @Test
    void earlierDeadlineBreaksPriorityTie() {
        ReplenishmentRequest relaxed = submit(Priority.HIGH, 0, 24);
        ReplenishmentRequest tight_deadlne = submit(Priority.HIGH, 30, 3);

        assertEquals(tight_deadlne, requests.pollNextOpen().orElseThrow());
        assertEquals(relaxed, requests.pollNextOpen().orElseThrow());
    }


    @Test
    void earlierCreationBreaksFullTie() {
        ReplenishmentRequest first = submit(Priority.NORMAL, 0, 8);
        ReplenishmentRequest second = submit(Priority.NORMAL, 30, 8);
        // same priority and same deadline so now its just whoever asked first
        assertEquals(first, requests.pollNextOpen().orElseThrow());
        assertEquals(second, requests.pollNextOpen().orElseThrow());
    }

    @Test
    void cancelledRequestsAreSkipped() {
        ReplenishmentRequest urgent = submit(Priority.URGENT, 0, 8);
        ReplenishmentRequest normal = submit(Priority.NORMAL, 0, 8);

        assertTrue(requests.cancelRequest(urgent.getId()));
        //System.out.println(urgent.getStatus());

        assertEquals(normal, requests.pollNextOpen().orElseThrow());
        assertTrue(requests.pollNextOpen().isEmpty());
    }

    @Test
    void cannotCancelUnknownOrFinishedRequest() {
        ReplenishmentRequest request = submit(Priority.NORMAL, 0, 8);
        request.recordAllocation(10); 

        assertFalse(requests.cancelRequest("R9999"));
        assertFalse(requests.cancelRequest( request.getId() ));
    }

    @Test
    void assignsSequentialIds() {
        assertEquals("R0001", submit(Priority.LOW, 0, 8).getId());
        assertEquals("R0002", submit(Priority.LOW, 0, 8).getId());
    }

    @Test
    void rejectsRequestForUnknownStore() {
    assertThrows(IllegalArgumentException.class,
       () -> requests.submitRequest("ST99", "P001", 10, Priority.LOW,
         NINE_AM, NINE_AM.plusHours(8), 15));
    }

    @Test
    void partiallyFulfilledRequestCanBeRequeued() {
        ReplenishmentRequest request = submit(Priority.HIGH, 0, 8);

        ReplenishmentRequest taken_one = requests.pollNextOpen().orElseThrow();
        assertNotNull(taken_one);
        // poll takes it out the queue for good so if it still needs more milk we have to put it back ourselfs
        taken_one.recordAllocation(4);
        requests.requeue(taken_one);

        assertTrue(requests.hasOpenRequests());
        assertEquals(request, requests.pollNextOpen().orElseThrow());
    }

    @Test
    void emptyQueueReturnsNothing() {
        assertFalse(requests.hasOpenRequests());
        assertTrue(requests.pollNextOpen().isEmpty());
    }
        @Test
    void listsOpenRequestsInPriorityOrderWithoutRemovingThem() {
        ReplenishmentRequest low = submit(Priority.LOW, 0, 8);
        ReplenishmentRequest urgent = submit(Priority.URGENT, 0, 8);
        ReplenishmentRequest high = submit(Priority.HIGH, 0, 8);

        //assertEquals(List.of(low, urgent, high), requests.getOpenRequestsInPriorityOrder());
        assertEquals(List.of(urgent, high, low), requests.getOpenRequestsInPriorityOrder());
        assertEquals(urgent, requests.pollNextOpen().orElseThrow());
    }

    @Test
    void ranksProductsByTotalRequestedExcludingCancelled() {
       
        submit(Priority.LOW, 0, 8);
        submit(Priority.LOW, 0, 8);

        requests.submitRequest("ST01", "P003", 15, Priority.LOW,
                NINE_AM, NINE_AM.plusHours(8), 15);
        ReplenishmentRequest cancelled = requests.submitRequest("ST01", "P003", 30, Priority.LOW,
                NINE_AM, NINE_AM.plusHours(8), 30);
   
        requests.cancelRequest(cancelled.getId());


        List<ProductDemand> ranking = requests.rankProductsByDemand();

        assertEquals(2, ranking.size());
        assertEquals("P001", ranking.get(0).product().getCode());
        assertEquals(20,ranking.get(0).totalRequested());
        assertEquals("P003", ranking.get(1).product().getCode());
        assertEquals(15, ranking.get(1).totalRequested());
    }
}