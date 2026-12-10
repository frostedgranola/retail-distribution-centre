package com.alexs.retail.model;




// this just holds the info for moving some stock from one place to a shop
public record Allocation(String requestId, String fromLocationId, String toStoreId,
String productCode, int quantity) {

    public Allocation {
        // so quantity is how many items we are sending and you cant send 0 items becuase
        // then your not sending anything and you cant send minus 5 items either because thats
        // not a real thing so if its 0 or less we just stop right here and throw an eror
        //if (quantity < 0) {
        // the one above let 0 through so had to change it
        if (quantity <=0) {
            throw new IllegalArgumentException("Allocated quantity must be positive");
        }
    }
    
}