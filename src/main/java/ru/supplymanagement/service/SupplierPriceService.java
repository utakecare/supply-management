package ru.supplymanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.supplymanagement.dto.ProductDto;
import ru.supplymanagement.dto.request.SupplierPriceRequest;
import ru.supplymanagement.dto.response.SupplierPriceResponse;
import ru.supplymanagement.entity.Product;
import ru.supplymanagement.entity.Supplier;
import ru.supplymanagement.entity.SupplierPrice;
import ru.supplymanagement.exception.ApiException;
import ru.supplymanagement.repository.SupplierPriceRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class SupplierPriceService {

    private static final DateTimeFormatter RU_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final Comparator<SupplierPrice> PRICE_ORDER = Comparator
            .comparingInt((SupplierPrice price) -> price.getProduct().getCategory().ordinal())
            .thenComparing(price -> price.getProduct().getId())
            .thenComparing(SupplierPrice::getValidFrom);

    private final SupplierPriceRepository supplierPriceRepository;
    private final CatalogService catalogService;

    public SupplierPriceService(SupplierPriceRepository supplierPriceRepository, CatalogService catalogService) {
        this.supplierPriceRepository = supplierPriceRepository;
        this.catalogService = catalogService;
    }

    @Transactional(readOnly = true)
    public List<SupplierPriceResponse> getPrices(Long supplierId, LocalDate onDate) {
        catalogService.requireSupplier(supplierId);

        List<SupplierPrice> prices = onDate == null
                ? supplierPriceRepository.findAllBySupplierId(supplierId)
                : supplierPriceRepository.findActivePrices(supplierId, onDate);

        return prices.stream()
                .sorted(PRICE_ORDER)
                .map(SupplierPriceService::toResponse)
                .toList();
    }

    @Transactional
    public SupplierPriceResponse create(Long supplierId, SupplierPriceRequest request) {
        Supplier supplier = catalogService.requireSupplierForUpdate(supplierId);
        Product product = catalogService.requireProduct(request.productId());

        if (request.validTo().isBefore(request.validFrom())) {
            throw ApiException.badRequest("Дата окончания периода не может быть раньше даты начала");
        }

        if (supplierPriceRepository.countOverlapping(supplierId, product.getId(), request.validFrom(), request.validTo()) > 0) {
            throw ApiException.conflict(
                    "Для продукции «%s» у поставщика %s уже задана цена на период, пересекающийся с %s — %s".formatted(
                            product.getName(),
                            supplier.getName(),
                            request.validFrom().format(RU_DATE),
                            request.validTo().format(RU_DATE)));
        }

        BigDecimal pricePerKg = request.pricePerKg().setScale(2, RoundingMode.HALF_UP);
        SupplierPrice saved = supplierPriceRepository.saveAndFlush(
                new SupplierPrice(supplier, product, pricePerKg, request.validFrom(), request.validTo()));
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long supplierId, Long priceId) {
        catalogService.requireSupplierForUpdate(supplierId);
        SupplierPrice price = supplierPriceRepository.findByIdAndSupplierId(priceId, supplierId)
                .orElseThrow(() -> ApiException.notFound(
                        "Цена с id=" + priceId + " у поставщика с id=" + supplierId + " не найдена"));
        supplierPriceRepository.delete(price);
    }

    private static SupplierPriceResponse toResponse(SupplierPrice price) {
        return new SupplierPriceResponse(
                price.getId(),
                price.getSupplier().getId(),
                ProductDto.from(price.getProduct()),
                price.getPricePerKg().setScale(2, RoundingMode.UNNECESSARY),
                price.getValidFrom(),
                price.getValidTo());
    }
}
