package com.alexs.retail.model;



public record Supplier(String id, String name, String contactEmail) {

    public Supplier {
        


        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Supplier id cannot be blank");
        }

        if (name == null || name.isBlank() ) {
            throw new IllegalArgumentException("Supplier name cannot be blank");
        }
        //if (contactEmail == null) {
        // left this out becuase not everyone has an email
    }
}