package com.alexs.retail;
import com.alexs.retail.model.Allocation;
import com.alexs.retail.model.Category;
import com.alexs.retail.model.DistributionCentre;
import com.alexs.retail.model.Priority;
import com.alexs.retail.model.Product;
import com.alexs.retail.model.Store;
import com.alexs.retail.model.Supplier;
import com.alexs.retail.service.AllocationService;
import com.alexs.retail.service.AllocationSummary;
import com.alexs.retail.service.InventoryManager;
import com.alexs.retail.service.ProductDemand;
import com.alexs.retail.service.RequestManager;
import com.alexs.retail.service.StoreRequirement;
import com.alexs.retail.util.MergeSort;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class Main {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);

    public static void main(String[] args) {
        InventoryManager inventory = new InventoryManager();
        RequestManager requests = new RequestManager(inventory);
        AllocationService allocater = new AllocationService(inventory, requests);

        buildNetwork(inventory);
        demonstrateSearches(inventory);
        demonstrateAllocation(inventory, requests, allocater);
        demonstrateDynamicChanges(inventory, requests, allocater);
        demonstrateDynamicChanges(inventory, requests, allocater);
        demonstrateRankings(inventory, requests);
    }

    private static void buildNetwork(InventoryManager inventory) {
        heading("1. Building the distribution network");

        Supplier fresh_farms = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
        Supplier bakeHouse = new Supplier("S002", "Northern Bake House", "sales@bakehouse.co.uk");
        int num_stores = 5;

        inventory.addProduct(new Product("P001", "Semi-skimmed Milk", Category.DAIRY, fresh_farms));
        inventory.addProduct(new Product("P002", "Mature Cheddar", Category.DAIRY, fresh_farms));
        inventory.addProduct(new Product("P003", "White Loaf", Category.BAKERY, bakeHouse));
        inventory.addProduct(new Product("P004", "Wholemeal Loaf", Category.BAKERY, bakeHouse));
        inventory.addProduct(new Product("P005", "Frozen Peas", Category.FROZEN, fresh_farms));
        inventory.addDistributionCentre(new DistributionCentre("DC01", "North Hub"));
        inventory.addDistributionCentre(new DistributionCentre("DC02", "South Hub"));
        inventory.addStore(new Store("ST01", "Leeds Central"));
        inventory.addStore(new Store("ST02", "York Road"));
        inventory.addStore(new Store("ST03", "Sheffield East"));
        inventory.addStore(new Store("ST04", "Hull Marina"));
        inventory.addStore(new Store("ST05", "Bradford North"));
        inventory.stockProductAt("DC01", "P001", 500, 0);
        inventory.stockProductAt("DC01", "P002", 120, 0);
        inventory.stockProductAt("DC01", "P003", 200, 0);
        inventory.stockProductAt("DC02", "P001", 0, 0);
        inventory.stockProductAt("DC02", "P003", 150, 0);
        inventory.stockProductAt("DC02", "P005", 300, 0);
        inventory.stockProductAt("ST01", "P001", 5, 50);
        inventory.stockProductAt("ST01", "P003", 8, 20);
        inventory.stockProductAt("ST02", "P001", 40, 50);
        inventory.stockProductAt("ST03", "P001", 12, 50);
        inventory.stockProductAt("ST04", "P001", 30,50);
        inventory.stockProductAt("ST05", "P001", 45, 50);

        System.out.println("Products: 5, distribution centres: "
                + inventory.getDistributionCentres().size()
                + ", stores: " + inventory.getStores().size());
    }

    private static void demonstrateSearches(InventoryManager inventory) {
        heading("2. Inventory searches");

        System.out.println("Find product by code P003:");
        printFound(inventory.findProductByCode("P003"));

        System.out.println("Find product by code P999:");
        printFound(inventory.findProductByCode("P999"));

        System.out.println("Products in category DAIRY:");
        printList(inventory.findProductsByCategory(Category.DAIRY));

        System.out.println("Products with 'loaf' in the name:");
        printList(inventory.findProductsByName("loaf"));

        System.out.println("Products at ST01 with fewer than 10 units:");
        printList(inventory.findLowStock("ST01", 10));
        System.out.println("Distribution centres holding P001:");
        printList(inventory.findDistributionCentresHolding("P001"));
    }

    private static void demonstrateAllocation(InventoryManager inventory, RequestManager requests,
            AllocationService allocator) {
        heading("3. Brief example: 500 units available, 5 stores need 750");

        requests.submitRequest("ST01", "P001", 200, Priority.URGENT, NOW, NOW.plusHours(8), 180);
        requests.submitRequest("ST02", "P001", 150, Priority.HIGH, NOW, NOW.plusHours(24), 120);
        requests.submitRequest("ST03", "P001", 150, Priority.HIGH, NOW, NOW.plusHours(6), 140);
        requests.submitRequest("ST04", "P001", 150, Priority.NORMAL, NOW, NOW.plusHours(8), 100);
        requests.submitRequest("ST05", "P001", 100, Priority.LOW, NOW, NOW.plusHours(8), 60);

        // ST03 goes before ST02 even tho there both high becuase it needs it in 6 hours and the other one can wait a day
        System.out.println("Open requests, in the order they will be processed:");
        printList(requests.getOpenRequestsInPriorityOrder());

        AllocationSummary alloc_sumary = allocator.allocateAll();
        printSummary(alloc_sumary);

        System.out.println("P001 stock after allocation:");
        printMilkStock(inventory);
    }

    private static void demonstrateDynamicChanges(InventoryManager inventory, RequestManager requests,
            AllocationService allocator) {
        heading("4. Dynamic changes");

        System.out.println("ST05 cancels request R0005: " + requests.cancelRequest("R0005"));

        System.out.println("Delivery of 300 x P001 arrives at DC02");
        inventory.recordDelivery("DC02", "P001", 300);
        //System.out.println(inventory.findDistributionCentresHolding("P001"));

        System.out.println("ST03 submits a new URGENT request for 50 x P001");
        requests.submitRequest("ST03", "P001", 50, Priority.URGENT,
           NOW.plusHours(2), NOW.plusHours(4), 50);

        System.out.println("Running allocation again...");
        printSummary( allocator.allocateAll() );

        System.out.println("P001 stock after second allocation:");
        printMilkStock(inventory);
    }


    private static void demonstrateRankings(InventoryManager inventory, RequestManager requests) {
    heading("5. Rankings (merge sort)");

    requests.submitRequest("ST01", "P003", 40, Priority.NORMAL, NOW, NOW.plusHours(12), 35);
    requests.submitRequest("ST02", "P003", 30, Priority.LOW, NOW, NOW.plusHours(24), 25);
    requests.submitRequest("ST04", "P005", 60, Priority.NORMAL, NOW, NOW.plusHours(24), 50);

    System.out.println("Stores with the greatest replenishment requirements:");
    for (StoreRequirement r : inventory.rankStoresByShortfall()) {
            System.out.println(r.store().getId() + " " + r.store().getName() + " shortfall " + r.totalShortfall());
    }

    System.out.println("Products ranked by demand (total units requested, excluding cancelled):");
     for (ProductDemand d : requests.rankProductsByDemand()) {
            System.out.println(d.product() + " " + d.totalRequested());
    }
    }

    private static void heading(String title) {
        System.out.println();
        //System.out.println("------------------------------");
        System.out.println("|_|".repeat(25));
        System.out.println(title);
        System.out.println("|_|".repeat(25));
    }

    private static void printFound(Optional<Product> result) {
        if (result.isPresent()) {
            System.out.println("  " + result.get());
        } else {
            System.out.println("  (not found)");
        }
    }

    private static void printList(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Object item : items) {
            System.out.println("  " + item);
        }
    }

    private static void printSummary(AllocationSummary summary) {
        System.out.println("Allocations made:");
        for (Allocation a : summary.allocations()) {
            System.out.printf("  %s: %4d x %s  %s -> %s%n",
              a.requestId(), a.quantity(), a.productCode(),
                a.fromLocationId(), a.toStoreId());
        }
        System.out.println("Total units allocated: " + summary.totalUnitsAllocated());

        System.out.println("Still waiting for stock:");
        printList(summary.unfulfilled());
    }

    private static void printMilkStock(InventoryManager inventory) {
        List<DistributionCentre> dc_list = MergeSort.sort(
                List.copyOf(inventory.getDistributionCentres()),
             Comparator.comparing(DistributionCentre::getId));
        List<Store> sortedstores = MergeSort.sort(
             List.copyOf(inventory.getStores()),
                Comparator.comparing(Store::getId));

        for (DistributionCentre dc : dc_list) {
            System.out.printf("  %-5s %4d%n", dc.getId(), dc.getQuantity("P001"));
        }
        for (Store store : sortedstores) {
            System.out.printf("  %-5s %4d%n", store.getId(), store.getQuantity("P001"));
        }
    }
}

