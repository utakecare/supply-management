package ru.supplymanagement.dto;

import ru.supplymanagement.entity.Supplier;

public record SupplierDto(Long id, String name) {

    public static SupplierDto from(Supplier supplier) {
        return new SupplierDto(supplier.getId(), supplier.getName());
    }
}
