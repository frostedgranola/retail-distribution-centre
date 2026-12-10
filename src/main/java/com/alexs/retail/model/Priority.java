package com.alexs.retail.model;


public enum Priority {
    URGENT(4),
    HIGH(3),

    NORMAL(2),
    LOW(1);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;


    }

    public int getWeight() {
        return weight;
    }

    
}