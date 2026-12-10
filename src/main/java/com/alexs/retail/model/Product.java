package com.alexs.retail.model;

import java.util.Objects;


public class Product {

    private final String code;
    private final String name;
    private final Category category;
    private final Supplier supplier;
    // this one isnt final because it can change if we run out or stop selling it
    private boolean available;

    public Product(String code, String name, Category category, Supplier supplier) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Product code cannot be blank");
        }

        if (name == null ||name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        this.code = code;
        this.name = name;
        //this.category = category;
        this.category = Objects.requireNonNull(category, "Category cannot be null");
        this.supplier = Objects.requireNonNull(supplier, "Supplier cannot be null");
        this.available = true;


    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
    public Category getCategory() {
        return category;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public boolean isAvailable() {
        return available;
    }

    public void markUnavailable() {
        this.available = false;
        //System.out.println(name + " is now off " + available);
    }

    public void markAvailable() {
        this.available = true;
    }

    // ok so this is how we tell if two products are the same one and first we check if its
    // litrally the exact same thing and if it is then easy its a yes and then we check if the
    // other thing is even a product because you cant compare milk to a lorry and then if the
    // codes match its the same product and we dont care about the name or anything else
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (!(o instanceof Product othr_product)) return false;

        return code.equals(othr_product.code);
    }

    @Override
    public int hashCode() {
        // has to use the code aswell becuase equals uses the code and they have to match up
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code + " - " + name + " ("+ category + ")";
    }

}