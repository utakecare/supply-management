package ru.supplymanagement.dto;

import ru.supplymanagement.entity.Product;
import ru.supplymanagement.entity.ProductCategory;

public record ProductDto(Long id, String name, ProductCategory category, String categoryLabel) {

    public static ProductDto from(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getCategory().getLabel());
    }
}
