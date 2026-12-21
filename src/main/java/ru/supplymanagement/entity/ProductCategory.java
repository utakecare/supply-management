package ru.supplymanagement.entity;

public enum ProductCategory {

    APPLE("Яблоки"),
    PEAR("Груши");

    private final String label;

    ProductCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
