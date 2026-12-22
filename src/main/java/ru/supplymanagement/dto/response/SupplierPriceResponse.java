package ru.supplymanagement.dto.response;

import ru.supplymanagement.dto.ProductDto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SupplierPriceResponse(
        Long id,
        Long supplierId,
        ProductDto product,
        BigDecimal pricePerKg,
        LocalDate validFrom,
        LocalDate validTo) {
}
