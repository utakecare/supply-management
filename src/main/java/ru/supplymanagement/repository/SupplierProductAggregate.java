package ru.supplymanagement.repository;

import java.math.BigDecimal;

import ru.supplymanagement.entity.ProductCategory;

public interface SupplierProductAggregate {

    Long getSupplierId();

    String getSupplierName();

    Long getProductId();

    String getProductName();

    ProductCategory getCategory();

    BigDecimal getTotalWeightKg();

    BigDecimal getTotalCost();
}
