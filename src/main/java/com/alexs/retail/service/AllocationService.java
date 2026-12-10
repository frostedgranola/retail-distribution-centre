package com.alexs.retail.service;

import com.alexs.retail.model.Allocation;
import com.alexs.retail.model.DistributionCentre;
import com.alexs.retail.model.Product;
import com.alexs.retail.model.ReplenishmentRequest;
import com.alexs.retail.model.Store;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;







public class AllocationService {

    private final InventoryManager inventory;
    private final RequestManager requests;

    public AllocationService(InventoryManager inventory, RequestManager requests) {
        this.inventory = Objects.requireNonNull(inventory, "Inventory cannot be null");
        this.requests = Objects.requireNonNull(requests, "Request manager cannot be null");
    }


    public AllocationSummary allocateAll() {
        List<Allocation> allocations = new ArrayList<>();
        List<ReplenishmentRequest> not_finished = new ArrayList<>();

        // optional is like a box that might have somthing in it or might be empty so you have to
        // check if theres anything in the box before you take it out
        Optional<ReplenishmentRequest> nextOne = requests.pollNextOpen();
        while (nextOne.isPresent()) {
            ReplenishmentRequest req = nextOne.get();
            allocateRequest(req, allocations);
            if (req.isOpen()) {
                //requests.requeue(req);
                // DONT do that here it just keeps picking the same one back up forever and never
                // stops so we put them to one side and stick them back in the queue at the end
                not_finished.add(req);
            }

            nextOne = requests.pollNextOpen();
        }
        for (ReplenishmentRequest req : not_finished) {
            requests.requeue(req);
        }

        return new AllocationSummary(allocations, not_finished);
    }

    private void allocateRequest(ReplenishmentRequest request, List<Allocation> allocations) {
        Product product = request.getProduct();
        if (!product.isAvailable()) {
            return;
        }

        String code = product.getCode();
        Store store = request.getStore();
        // if the shop has never sold this before we have to make a space on the shelf for it first
        if (!store.stocks(code)) {
            store.addProduct(product, 0,0);
        }

        // keep going untill they have everything they asked for or theres nothing left anywhere
        while (request.getRemainingQuantity() > 0) {
            DistributionCentre warehouse = findBestSource(code);
            if (warehouse == null) {
                return;
            }


            // min picks the smaller number so if they want 50 and we only have 30 then we send 30
            // and if they want 50 and we have 200 we still only send 50 because thats all they want
            int amount_to_send = Math.min(request.getRemainingQuantity(), warehouse.getQuantity(code));
            //System.out.println("sending " + amount_to_send + " from " + warehouse.getId());
            if (amount_to_send <= 0) {
                break;
            }

            warehouse.removeStock(code, amount_to_send);
            store.addStock(code, amount_to_send);
            request.recordAllocation(amount_to_send);

            allocations.add(new Allocation(request.getId(), warehouse.getId(),
                    store.getId(), code, amount_to_send));

        }
    }

    // looks at every warehouse and rembers whichever one has the most so far and if it finds one
    // with more then that one is the new winner and if nobody has any you get null
    private DistributionCentre findBestSource(String productCode) {
        DistributionCentre best = null;
        int most_so_far = 0;
        for (DistributionCentre dc : inventory.getDistributionCentres()) {
            int qty = dc.getQuantity(productCode);
            if (qty > most_so_far) {
                best = dc;
                most_so_far= qty;
            }
        }
        return best;
    }
}