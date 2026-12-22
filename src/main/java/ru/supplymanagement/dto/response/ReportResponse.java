package ru.supplymanagement.dto.response;

import ru.supplymanagement.entity.ProductCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public record ReportResponse(
        LocalDate from,
        LocalDate to,
        List<SupplierReport> suppliers,
        List<ProductReport> totalsByProduct,
        BigDecimal totalWeightKg,
        BigDecimal totalCost) {

    public record SupplierReport(
            Long supplierId,
            String supplierName,
            List<ProductReport> products,
            BigDecimal totalWeightKg,
            BigDecimal totalCost) {
    }

    public record ProductReport(
            Long productId,
            String productName,
            ProductCategory category,
            String categoryLabel,
            BigDecimal totalWeightKg,
            BigDecimal totalCost) {
    }
}
