package com.alexs.retail.model;

import java.util.Objects;

public class StockRecord {

    private final Product product;
    private int quantity;
    private int minimumLevel;

    public StockRecord(Product product, int initialQuantity, int minimumLevel) {
        this.product = Objects.requireNonNull(product, "Product cannot be null");
        if (initialQuantity < 0) {
            throw new IllegalArgumentException("Initial quantity cannot be negative");
        }
        if (minimumLevel < 0) {

            throw new IllegalArgumentException("Minimum level cannot be negative");
        }
        this.quantity = initialQuantity;
        this.minimumLevel =minimumLevel;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }


    public int getMinimumLevel() {
        return minimumLevel;
    }

    public void setMinimumLevel(int minimumLevel) {
        if (minimumLevel < 0) {
            throw new IllegalArgumentException("Minimum level cannot be negative");
        }
        // the one with this in front is the one that belongs to the class and the other one is the
        // new number someone gave us and yes they have the same name and yes it is confuseing
        this.minimumLevel = minimumLevel;
    }

    public void addStock(int amount) {
        check_positve(amount);
        quantity += amount;
    }
    public void removeStock(int amount) {
        check_positve(amount);
        // if you have 5 apples you cant give someone 10 apples so it shouts at you
        if (amount > quantity) {
            throw new IllegalStateException(
                    "Cannot remove " + amount + " of " + product.getCode()
                    + ": only " + quantity + " in stock");
        }
        quantity -= amount;
        // just incase
        if (quantity < 0) {
            quantity = 0;
        }
    }

    public boolean isBelowMinimum() {
        return quantity < minimumLevel;
    }

    public int getShortfall() {
        //return minimumLevel - quantity;
        // that gave minus numbers when we had loads of stock so now max picks whichever number is
        // biger out of 0 and the answer so the lowest it can ever be is 0
        return Math.max( 0, minimumLevel - quantity);
    }

    private void check_positve(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive, was " + amount);
        }

    }

    @Override
    public String toString() {
        return product.getCode() + ": " + quantity + " (min " + minimumLevel + ")";
    }
}