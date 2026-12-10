package com.alexs.retail.service;

import com.alexs.retail.model.Allocation;
import com.alexs.retail.model.ReplenishmentRequest;

import java.util.List;


public record AllocationSummary(List<Allocation> allocations,
                                List<ReplenishmentRequest> unfulfilled) {

    public AllocationSummary {
       
        allocations = List.copyOf(allocations);

        unfulfilled = List.copyOf(unfulfilled);
    }

    public int totalUnitsAllocated() {
        //return allocations.size();
        
        int total = 0;
        for (Allocation a : allocations) {
            total +=a.quantity();
        }
        return total;


    }
}