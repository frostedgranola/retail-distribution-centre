package com.alexs.retail.service;

import com.alexs.retail.model.Priority;
import com.alexs.retail.model.Product;
import com.alexs.retail.model.ReplenishmentRequest;
import com.alexs.retail.model.Store;
import com.alexs.retail.model.RequestStatus;
import com.alexs.retail.util.MergeSort;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

public class RequestManager {

    private final InventoryManager inventory;
    // a normal queue is like the post office where whoever gets there first goes first but this one
    // is like the hospital where if your leg is hanging off you go before the guy with a cough
    private final PriorityQueue<ReplenishmentRequest> queue =
    new PriorityQueue<>(new RequestPriorityComparator());
    private final Map<String, ReplenishmentRequest> requestsById = new HashMap<>();
    private int nextId = 1;


    public RequestManager(InventoryManager inventory) {
        this.inventory = Objects.requireNonNull(inventory, "Inventory cannot be null");
    }

    public ReplenishmentRequest submitRequest(String storeId, String productCode, int quantity,
                  Priority priority, LocalDateTime createdAt,
             LocalDateTime deadline, int expectedDemand) {
        Store store = inventory.findStore(storeId)
                .orElseThrow(() -> new IllegalArgumentException("No store " + storeId));
        Product product = inventory.findProductByCode(productCode)
            .orElseThrow(() -> new IllegalArgumentException("No product " + productCode));

        //String id = "R" + nextId;
        // the 04 means always make it 4 numbers long and fill the gaps with zeros so 1 turns into
        // R0001 and it looks alot more profesional
        String id = String.format("R%04d", nextId);
        ReplenishmentRequest new_request = new ReplenishmentRequest(id, store, product, quantity,
                priority, createdAt, deadline, expectedDemand);
        nextId++;

        requestsById.put(id, new_request);
        queue.add(new_request);

        return new_request;
    }

    public Optional<ReplenishmentRequest> findRequest(String id) {
        return Optional.ofNullable(requestsById.get(id));
    }

    public boolean cancelRequest(String id) {
        ReplenishmentRequest request = requestsById.get(id);
        if (request == null ||!request.isOpen()) {
            return false;
        }
        // we dont take it out of the queue here we just mark it as cancelled and then when it gets
        // to the front it gets chucked away this is lazy deletion 
        request.cancel();
        return true;
    }
    public Optional<ReplenishmentRequest> pollNextOpen() {
        // poll means take the one at the front and if its a dead one bin it and grab the next one
        // and keep doing that untill we find a good one or we run out
        while (!queue.isEmpty()) {
            ReplenishmentRequest next = queue.poll();
            if (next.isOpen()) {
                return Optional.of(next);
            }

        }
        return Optional.empty();
    }

    public void requeue(ReplenishmentRequest request) {
        if (request.isOpen()) {
            queue.add(request);
        }
    }

    public boolean hasOpenRequests() {
        // peek is the same as poll but you only look at it and dont take it
        while (!queue.isEmpty() && !queue.peek().isOpen()) {
            queue.poll();
        }
        return !queue.isEmpty();
    }


    public List<ReplenishmentRequest> getOpenRequests() {
        List<ReplenishmentRequest> open_ones = new ArrayList<>();
        int count = 0;
        for (ReplenishmentRequest r : requestsById.values()) {
            if (r.isOpen()) {
                open_ones.add(r);
                count++;
            }
        }
        //System.out.println("open requests " + count);
        return open_ones;
    }

    public List<ReplenishmentRequest> getOpenRequestsInPriorityOrder() {
        return MergeSort.sort(getOpenRequests(), new RequestPriorityComparator());
    }

    public List<ProductDemand> rankProductsByDemand() {
        Map<Product, Integer> totals = new HashMap<>();
        for (ReplenishmentRequest request : requestsById.values()) {
            if (request.getStatus() != RequestStatus.CANCELLED) {
                Product prod = request.getProduct();
                // this is like a tally chart so get the number we have so far for this product and
                // if we havent got one yet pretend its 0 and then add the new amount on top
                totals.put(prod, totals.getOrDefault(prod, 0) + request.getQuantityRequested());
            }
        }

        List<ProductDemand> demandList = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : totals.entrySet()) {
            demandList.add(new ProductDemand(entry.getKey(),entry.getValue()));
        }


        // most wanted at the top same thing as the shops one
        return MergeSort.sort(demandList, (a, b) -> {
            int byDemand = Integer.compare(b.totalRequested(), a.totalRequested());
            if (byDemand != 0) {
                return byDemand;
            }

            return a.product().getCode().compareTo(b.product().getCode());
        });
    }
}