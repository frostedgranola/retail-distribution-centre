package com.alexs.retail.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StockRecordTest {

    private final Supplier supplier =
      new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");
    private final Product milk =
          new Product("P001", "Semi-skimmed Milk", Category.DAIRY, supplier);

    @Test
    void addStockIncreasesQuantity() {
        // first number is how many we got and the second one is the lowest its allowed to get before we worry
        StockRecord stock_recrd = new StockRecord(milk, 10, 5);
        stock_recrd.addStock(15);

        assertEquals(25, stock_recrd.getQuantity());
    }

    @Test
    void removeStockDecreasesQuantity() {
        StockRecord record = new StockRecord(milk, 10, 5);

        record.removeStock(4);
        //System.out.println("left: " + record.getQuantity());

        assertEquals(6, record.getQuantity());
    }

    @Test
    void canRemoveExactlyAllStock() {
        StockRecord record = new StockRecord(milk, 10, 5);

        record.removeStock(10);

        assertEquals(0,record.getQuantity());
    }





    @Test
    void cannotRemoveMoreThanAvailable() {
        StockRecord record = new StockRecord(milk, 10, 5);

        assertThrows(IllegalStateException.class, () -> record.removeStock(11));
        // make sure it didnt take any before it broke so there should definatly still be 10
        assertEquals(10, record.getQuantity());
    }



    @Test
    void rejectsNegativeAmounts() {
        StockRecord record = new StockRecord(milk, 10, 5);
        assertThrows(IllegalArgumentException.class, () -> record.addStock(-5));
        assertThrows(IllegalArgumentException.class, () -> record.removeStock(-5));
    }



    @Test
    void rejectsNegativeInitialQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new StockRecord(milk, -1, 5));
    }



    @Test
    void detectsWhenBelowMinimum() {
        StockRecord low_stock = new StockRecord(milk, 3, 5);
        StockRecord fine = new StockRecord(milk, 5, 5);

        assertTrue(low_stock.isBelowMinimum());
        // 5 is the minimum and we have 5 so thats ok it only counts as low when its under
        //assertTrue(fine.isBelowMinimum());
        assertFalse(fine.isBelowMinimum());




    }

    @Test
    void shortfallIsZeroWhenAboveMinimum() {
        StockRecord low = new StockRecord(milk, 20, 50);
        StockRecord plentyStock = new StockRecord(milk, 80, 50);

        // shortfall just means how many more we need to get back up to the minimun
        // so 50 take away 20 is 30 but if we got loads already its 0 and not a minus number
        assertEquals(30, low.getShortfall());
        assertEquals( 0, plentyStock.getShortfall());
    }
}