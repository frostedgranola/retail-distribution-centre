package com.alexs.retail.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ProductTest {

    private final Supplier supplier =
      new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");

    @Test
    void createsProductWithValidDetails() {
        Product milk_prodct = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);

        // make a milk then ask it for its details back and see if its the same stuff we gave it
        assertEquals("P001", milk_prodct.getCode());
        assertEquals(Category.DAIRY, milk_prodct.getCategory());
        assertEquals(supplier,milk_prodct.getSupplier());
    }

    @Test
    void newProductIsAvailable() {
        Product milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);
        assertTrue(milk.isAvailable());
    }

    @Test
    void canBeMarkedUnavailableAndAvailableAgain() {
        Product milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);
        milk.markUnavailable();
        //System.out.println("available = " + milk.isAvailable());
        assertFalse(milk.isAvailable());

        milk.markAvailable();
        assertTrue(milk.isAvailable());
    }

    @Test
    void rejectsBlankCode() {
        //..
        assertThrows(IllegalArgumentException.class,
      () -> new Product("", "Semi-skimmed Milk", Category.DAIRY, supplier));
    }

    @Test
    void rejectsNullCategory() {
        assertThrows(NullPointerException.class,
         () -> new Product("P001", "Semi-skimmed Milk", null, supplier));}
    @Test
    void productsWithSameCodeAreEqual() {
        Product first_milk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);
        Product secondMilk = new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);

        // these are two seperate milks in memory but they got the same code so java should treat them as the same thing
        // hashcode is like a number made from the object and if two things are equal the number has to match aswell
        //assertTrue(first_milk == secondMilk);
        assertEquals(first_milk, secondMilk);
        assertEquals( first_milk.hashCode(), secondMilk.hashCode());
    }
}