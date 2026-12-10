package com.alexs.retail.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreTest {

    private final Supplier supplier =
         new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
    private final Product milk =
           new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);
    private final Product bread =
         new Product("P002", "White Loaf", Category.BAKERY, supplier);

    @Test
    void addedProductCanBeLookedUp() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 20, 10);

        assertTrue(store.stocks("P001"));
        assertEquals(20, store.getQuantity("P001"));
    }

    @Test
    void unstockedProductHasZeroQuantity() {
        Store empty_store = new Store("ST01", "Leeds Central");
//
        assertFalse(empty_store.stocks("P999"));
        assertEquals(0, empty_store.getQuantity("P999"));
    }

    @Test
    void cannotAddSameProductTwice() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 20, 10);
        assertThrows(IllegalStateException.class, () -> store.addProduct(milk, 5, 5));
    }


    @Test
    void removeProductStopsStockingIt() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 20, 10);

        // first time it says true becuase there was a milk to get rid of
        // second time its false cos its already gone and you cant bin the same thing twice
        assertTrue(store.removeProduct("P001"));
        assertFalse(store.stocks("P001"));
        assertFalse(store.removeProduct("P001"));
    }

    @Test
    void stockUpdatesGoToTheRightProduct() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 20, 10);
        store.addProduct(bread, 15, 5);

        store.addStock("P001", 30);
        store.removeStock("P002",5);
        //System.out.println(store.getQuantity("P001") + " " + store.getQuantity("P002"));

        assertEquals(50, store.getQuantity("P001"));
        assertEquals(10, store.getQuantity("P002"));
    }

    @Test
    void cannotUpdateStockOfUnstockedProduct() {
        Store store = new Store("ST01", "Leeds Central");

        assertThrows(IllegalArgumentException.class, () -> store.addStock("P999", 10));
    }

    @Test
    void findsRecordsBelowMinimum() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 3, 10); // to low
        store.addProduct(bread, 15, 5);

        var low_recrds = store.getRecordsBelowMinimum();
        assertNotNull(low_recrds);

        assertEquals(1, low_recrds.size());
        assertEquals(milk, low_recrds.get(0).getProduct());
    }
    @Test
    void totalShortfallAddsUpAllProducts() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 3, 10);
        store.addProduct(bread, 1, 5);

        // milk needs 7 more and bread needs 4 more so 11 all together
        assertEquals( 11, store.getTotalShortfall());
    }

    @Test
    void stockRecordsCannotBeModifiedFromOutside() {
        Store store = new Store("ST01", "Leeds Central");
        store.addProduct(milk, 20, 10);

        // you can look at the list but your not allowed to touch it so if someone trys to wipe it java shouts at them
        //store.getStockRecords().clear();
        assertThrows(UnsupportedOperationException.class,
             () -> store.getStockRecords().clear());
        assertTrue(store.stocks("P001"));
    }


    @Test
    void toStringUsesStoreType() {
        Store store = new Store("ST01", "Leeds Central");
        assertEquals("Store ST01 - Leeds Central", store.toString());
    }

}