package com.alexs.retail.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;





class SupplierTest {

    @Test
    void createsSupplierWithValidDetails() {
        Supplier supplier = new Supplier("S001", "Fresh Farms Ltd", "orders@freshfarms.co.uk");

        assertEquals("S001", supplier.id());
        assertEquals("Fresh Farms Ltd", supplier.name());
    }

    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class,
       () -> new Supplier("   ", "Fresh Farms Ltd", "orders@freshfarms.co.uk"));
    }}