package com.alexs.retail.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ReplenishmentRequest {

    private final String id;
    private final Store store;
    private final Product product;
    private final int quantityRequested;
    private final int stockAtRequestTime;
    private final Priority priority;
    private final LocalDateTime createdAt;
    private final LocalDateTime deadline;
    private final int expectedDemand;

    // these two are not final because they change when stock gets sent
    private int quantityAllocated;
    private RequestStatus status;

    public ReplenishmentRequest(String id, Store store, Product product,
                                int quantityRequested, Priority priority,
                                LocalDateTime createdAt, LocalDateTime deadline,
                                int expectedDemand) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Request id cannot be blank");
        }
        this.store = Objects.requireNonNull(store, "Store cannot be null");
        this.product = Objects.requireNonNull(product, "Product cannot be null");
        this.priority = Objects.requireNonNull(priority, "Priority cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created time cannot be null");
        this.deadline = Objects.requireNonNull(deadline, "Deadline cannot be null");


        if (quantityRequested <= 0) {
            throw new IllegalArgumentException("Quantity requested must be positive");
        }
        if (expectedDemand <0) {
            throw new IllegalArgumentException("Expected demand cannot be negative");
        }
        // you cant need something yesterday if you only asked for it today so the deadline has
        // to be after the request was made or at the exact same time unless you have a time machiene
        if (deadline.isBefore(createdAt)) {
            throw new IllegalArgumentException("Deadline cannot be before the request was made");

        }

        this.id = id;
        this.quantityRequested = quantityRequested;
        this.expectedDemand = expectedDemand;
        // this is like taking a photo of how much the shop had when they asked so even if the
        // stock changes later we still rember what it was
        this.stockAtRequestTime = store.getQuantity(product.getCode());
        this.quantityAllocated = 0;
        this.status = RequestStatus.PENDING;
    }

    public String getId() { return id; }
    public Store getStore() { return store; }
    public Product getProduct() { return product; }
    public int getQuantityRequested() { return quantityRequested; }
    public int getStockAtRequestTime() { return stockAtRequestTime; }

    public Priority getPriority() { return priority; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeadline() { return deadline;}
    public int getExpectedDemand() { return expectedDemand; }
    public int getQuantityAllocated() { return quantityAllocated; }
    public RequestStatus getStatus() { return status; }

    // what they asked for take away what they already got
    public int getRemainingQuantity() {
        return quantityRequested - quantityAllocated;
    }

    public boolean isOpen() {
        //return status != RequestStatus.FULFILLED;
        // forgot about the cancelled ones with that so now it checks for the two open ones
        return status == RequestStatus.PENDING
                || status == RequestStatus.PARTIALLY_FULFILLED;
    }
    public boolean isOverdue(LocalDateTime now) {
        return isOpen() && deadline.isBefore(now);
    }

    public void recordAllocation(int amount) {
        if (!isOpen()) {
            throw new IllegalStateException("Request " + id + " is " + status + " and cannot receive stock");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Allocation must be positive, was " + amount);
        }
        if (amount > getRemainingQuantity()) {
            throw new IllegalArgumentException("Cannot allocate " + amount
                    + ": only " + getRemainingQuantity() + " still needed");
        }

        int amount_befor = quantityAllocated;
        quantityAllocated += amount;
        //System.out.println(id + " went from " + amount_befor + " to " + quantityAllocated);

        // the question mark is just a squashed up if so if theres nothing left to send then its
        // all done and if theres still some left then its only partly done and we have to wait
        // for the rest to turn up
        status = (getRemainingQuantity() == 0)
                ? RequestStatus.FULFILLED
                : RequestStatus.PARTIALLY_FULFILLED;

    }


    public void cancel() {
        if (!isOpen()) {
            throw new IllegalStateException("Request " + id + " is " + status + " and cannot be cancelled");
        }
        status = RequestStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return id + ": " + store.getId() + " needs " + getRemainingQuantity()
                + " x " + product.getCode() + " [" + priority + ", " + status +"]";
    }
}