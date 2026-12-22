package ru.supplymanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.supplymanagement.dto.response.ReportResponse;
import ru.supplymanagement.entity.ProductCategory;
import ru.supplymanagement.exception.ApiException;
import ru.supplymanagement.repository.DeliveryItemRepository;
import ru.supplymanagement.repository.SupplierProductAggregate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final BigDecimal ZERO_WEIGHT = new BigDecimal("0.000");
    private static final BigDecimal ZERO_COST = new BigDecimal("0.00");

    private static final Comparator<ReportResponse.ProductReport> PRODUCT_ORDER = Comparator
            .comparingInt((ReportResponse.ProductReport product) -> product.category().ordinal())
            .thenComparing(ReportResponse.ProductReport::productId);

    private final DeliveryItemRepository deliveryItemRepository;

    public ReportService(DeliveryItemRepository deliveryItemRepository) {
        this.deliveryItemRepository = deliveryItemRepository;
    }

    public ReportResponse buildReport(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw ApiException.badRequest("Укажите начало и окончание периода отчёта");
        }
        if (from.isAfter(to)) {
            throw ApiException.badRequest("Дата начала периода не может быть позже даты окончания");
        }

        List<SupplierProductAggregate> rows = deliveryItemRepository.aggregateBySupplierAndProduct(from, to);

        Map<Long, SupplierAccumulator> suppliers = new HashMap<>();
        Map<Long, ProductAccumulator> productTotals = new HashMap<>();

        for (SupplierProductAggregate row : rows) {
            BigDecimal weight = row.getTotalWeightKg().setScale(3, RoundingMode.HALF_UP);
            BigDecimal cost = row.getTotalCost().setScale(2, RoundingMode.HALF_UP);

            SupplierAccumulator supplier = suppliers.computeIfAbsent(
                    row.getSupplierId(), id -> new SupplierAccumulator(id, row.getSupplierName()));
            supplier.add(new ReportResponse.ProductReport(
                    row.getProductId(),
                    row.getProductName(),
                    row.getCategory(),
                    row.getCategory().getLabel(),
                    weight,
                    cost));

            productTotals.computeIfAbsent(
                    row.getProductId(),
                    id -> new ProductAccumulator(id, row.getProductName(), row.getCategory())).add(weight, cost);
        }

        List<ReportResponse.SupplierReport> supplierReports = new ArrayList<>();
        BigDecimal totalWeight = ZERO_WEIGHT;
        BigDecimal totalCost = ZERO_COST;

        for (SupplierAccumulator supplier : suppliers.values().stream()
                .sorted(Comparator.comparing(s -> s.id))
                .toList()) {
            List<ReportResponse.ProductReport> products = supplier.products.stream()
                    .sorted(PRODUCT_ORDER)
                    .toList();

            supplierReports.add(new ReportResponse.SupplierReport(
                    supplier.id,
                    supplier.name,
                    products,
                    supplier.totalWeight,
                    supplier.totalCost));

            totalWeight = totalWeight.add(supplier.totalWeight);
            totalCost = totalCost.add(supplier.totalCost);
        }

        List<ReportResponse.ProductReport> productReports = productTotals.values().stream()
                .map(ProductAccumulator::toReport)
                .sorted(PRODUCT_ORDER)
                .toList();

        return new ReportResponse(from, to, supplierReports, productReports, totalWeight, totalCost);
    }

    private static final class SupplierAccumulator {

        private final Long id;
        private final String name;
        private final List<ReportResponse.ProductReport> products = new ArrayList<>();
        private BigDecimal totalWeight = ZERO_WEIGHT;
        private BigDecimal totalCost = ZERO_COST;

        private SupplierAccumulator(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        private void add(ReportResponse.ProductReport product) {
            products.add(product);
            totalWeight = totalWeight.add(product.totalWeightKg());
            totalCost = totalCost.add(product.totalCost());
        }
    }

    private static final class ProductAccumulator {

        private final Long id;
        private final String name;
        private final ProductCategory category;
        private BigDecimal totalWeight = ZERO_WEIGHT;
        private BigDecimal totalCost = ZERO_COST;

        private ProductAccumulator(Long id, String name, ProductCategory category) {
            this.id = id;
            this.name = name;
            this.category = category;
        }

        private void add(BigDecimal weight, BigDecimal cost) {
            totalWeight = totalWeight.add(weight);
            totalCost = totalCost.add(cost);
        }

        private ReportResponse.ProductReport toReport() {
            return new ReportResponse.ProductReport(
                    id,
                    name,
                    category,
                    category.getLabel(),
                    totalWeight,
                    totalCost);
        }
    }
}
