package com.alexs.retail.service;

import com.alexs.retail.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryManagerTest {

    private InventoryManager inventory;
    private Product milk;
    private Product cheese;
    private Product bread;

    @BeforeEach
    void setUp() {
        inventory = new InventoryManager();
        Supplier farmSuplier = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");

        milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, farmSuplier);
        cheese = new Product("P002", "Mature Cheddar", Category.DAIRY, farmSuplier);
        bread = new Product("P003", "White Loaf", Category.BAKERY, farmSuplier);
        inventory.addProduct(milk);
        inventory.addProduct(cheese);
        inventory.addProduct(bread);

        inventory.addStore(new Store("ST01", "Leeds Central"));
        inventory.addDistributionCentre(new DistributionCentre("DC01", "North Hub"));
        
        inventory.addDistributionCentre(new DistributionCentre("DC02", "South Hub"));
    }

    @Test
    void findsProductByCode() {
        assertEquals(milk, inventory.findProductByCode("P001").orElseThrow());
        assertTrue(inventory.findProductByCode("P999").isEmpty());
    }

    @Test
    void cannotAddDuplicateProduct() {
        // milk already got added at the top so adding it agian should break in theory 
        assertThrows(IllegalStateException.class, () -> inventory.addProduct(milk));
    }

    @Test
    void findsProductsByCategory() {
        List<Product> dairy_list = inventory.findProductsByCategory(Category.DAIRY);
        //System.out.println(dairy_list);

        assertEquals(2, dairy_list.size());
        assertTrue(dairy_list.contains(milk));
        assertTrue(dairy_list.contains(cheese));
        assertTrue(inventory.findProductsByCategory(Category.FROZEN).isEmpty());
    }

    @Test

    void findsProductsByNameIgnoringCase() {
        List<Product> results = inventory.findProductsByName("MILK");
        assertEquals(List.of(milk),results);
    }


    @Test
    void removingProductUpdatesIndexAndLocations() {
        inventory.stockProductAt("ST01", "P001", 20, 10);

        assertTrue(inventory.removeProduct("P001"));

        //when you delete milk it has to be gone from everywere not just one place
        // so we check the main list and then the dairy list and then the actual shop
        assertTrue(inventory.findProductByCode("P001").isEmpty());
        assertFalse(inventory.findProductsByCategory(Category.DAIRY).contains(milk));
        assertFalse(inventory.findStore("ST01").orElseThrow().stocks("P001"));
    }

    @Test
    void locationIdsMustBeUniqueAcrossStoresAndDcs() {
        assertThrows(IllegalStateException.class,
                () -> inventory.addStore(new Store("DC01", "Clashing Store")));
    }

    @Test

    void deliveryAndSaleUpdateStock() {
        inventory.stockProductAt("ST01", "P001", 20, 10);
        int expected = 20 + 30 - 5;

        inventory.recordDelivery("ST01", "P001", 30);
        inventory.recordSale("ST01", "P001", 5);

        assertEquals(45, inventory.findStore("ST01").orElseThrow().getQuantity("P001"));
    }

    @Test
    void findsLowStockBelowThreshold() {
        inventory.stockProductAt("ST01", "P001", 5, 10);
        inventory.stockProductAt("ST01", "P003", 50, 10);

        List<StockRecord> lowStok = inventory.findLowStock("ST01", 10);

        assertEquals(1, lowStok.size());
        assertEquals(milk, lowStok.get(0).getProduct());}

    @Test
    void findsOnlyDistributionCentresActuallyHoldingStock() {
        inventory.stockProductAt("DC01", "P001", 500, 0);
        inventory.stockProductAt("DC02", "P001", 0, 0);

        List<DistributionCentre> holding = inventory.findDistributionCentresHolding("P001");
        //assertEquals(2, holding.size());
        assertEquals(1, holding.size());
        assertEquals("DC01", holding.get(0).getId());

    }

    @Test
    void ranksStoresByGreatestShortfall() {
        inventory.addStore(new Store("ST02", "York Road"));
        inventory.addStore(new Store("ST03", "Sheffield East"));

        inventory.stockProductAt("ST01", "P001", 45, 50);   // needs 5
        inventory.stockProductAt("ST02", "P001", 10, 50);   // needs 40
        inventory.stockProductAt("ST03", "P001", 20, 50);  // needs 30
        inventory.stockProductAt("ST03", "P003", 10, 20); // needs 10 so thats 40 aswell

        List<StoreRequirement> ranking = inventory.rankStoresByShortfall();

        // the shop that needs the most goes first but two of them both need 40 so its a draw
        // when its a draw it goes by the id and st02 comes before st03 so that one wins
        assertEquals("ST02", ranking.get(0).store().getId());
        assertEquals("ST03", ranking.get(1).store().getId());
        assertEquals("ST01", ranking.get(2).store().getId());
        assertEquals( 40, ranking.get(0).totalShortfall());
    }



}