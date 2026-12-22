package ru.supplymanagement.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.supplymanagement.dto.request.DeliveryCreateRequest;
import ru.supplymanagement.dto.response.DeliveryResponse;
import ru.supplymanagement.entity.*;
import ru.supplymanagement.exception.ApiException;
import ru.supplymanagement.repository.DeliveryRepository;
import ru.supplymanagement.repository.SupplierPriceRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeliveryService {

    private static final DateTimeFormatter RU_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final BigDecimal ZERO_WEIGHT = new BigDecimal("0.000");
    private static final BigDecimal ZERO_COST = new BigDecimal("0.00");

    private final DeliveryRepository deliveryRepository;
    private final SupplierPriceRepository supplierPriceRepository;
    private final CatalogService catalogService;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            SupplierPriceRepository supplierPriceRepository,
            CatalogService catalogService
    ) {
        this.deliveryRepository = deliveryRepository;
        this.supplierPriceRepository = supplierPriceRepository;
        this.catalogService = catalogService;
    }

    @Transactional
    public DeliveryResponse accept(DeliveryCreateRequest request) {
        validateRequest(request);

        Supplier supplier = catalogService.requireSupplier(request.supplierId());
        Set<Long> productIds = new HashSet<>();
        for (DeliveryCreateRequest.DeliveryItemRequest item : request.items()) {
            if (!productIds.add(item.productId())) {
                throw ApiException.badRequest("Вид продукции с id=" + item.productId() + " указан в поставке несколько раз");
            }
        }

        Delivery delivery = new Delivery(supplier, request.deliveryDate());

        for (DeliveryCreateRequest.DeliveryItemRequest itemRequest : request.items()) {
            Product product = catalogService.requireProduct(itemRequest.productId());
            SupplierPrice price = supplierPriceRepository.findActivePrice(supplier.getId(), product.getId(), request.deliveryDate())
                    .orElseThrow(() -> ApiException.unprocessableEntity(
                            "Для продукции «%s» у поставщика %s не установлена цена на %s. Настройте прайс-лист поставщика.".formatted(
                                    product.getName(),
                                    supplier.getName(),
                                    request.deliveryDate().format(RU_DATE))));

            BigDecimal weightKg = itemRequest.weightKg().setScale(3, RoundingMode.HALF_UP);
            if (weightKg.signum() <= 0) {
                throw ApiException.badRequest("Вес продукции «%s» должен быть больше нуля".formatted(product.getName()));
            }

            BigDecimal pricePerKg = price.getPricePerKg().setScale(2, RoundingMode.HALF_UP);
            BigDecimal cost = weightKg.multiply(pricePerKg).setScale(2, RoundingMode.HALF_UP);
            if (cost.precision() - cost.scale() > 12) {
                throw ApiException.badRequest(
                        "Стоимость позиции «%s» превышает допустимый предел".formatted(product.getName()));
            }

            delivery.addItem(new DeliveryItem(product, weightKg, pricePerKg, cost));
        }

        Delivery saved = deliveryRepository.saveAndFlush(delivery);
        return DeliveryResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> list(LocalDate from, LocalDate to, Long supplierId) {
        validatePeriod(from, to);
        if (supplierId != null) {
            catalogService.requireSupplier(supplierId);
        }

        List<Specification<Delivery>> specifications = new ArrayList<>();
        if (from != null) {
            specifications.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("deliveryDate"), from));
        }
        if (to != null) {
            specifications.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("deliveryDate"), to));
        }
        if (supplierId != null) {
            specifications.add((root, query, cb) -> cb.equal(root.get("supplier").get("id"), supplierId));
        }

        Specification<Delivery> specification = specifications.isEmpty()
                ? Specification.unrestricted()
                : Specification.allOf(specifications);

        Sort sort = Sort.by(Sort.Order.desc("deliveryDate"), Sort.Order.desc("id"));
        return deliveryRepository.findAll(specification, sort).stream()
                .map(DeliveryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse get(Long deliveryId) {
        return DeliveryResponse.from(findDelivery(deliveryId));
    }

    @Transactional
    public void delete(Long deliveryId) {
        Delivery delivery = findDelivery(deliveryId);
        deliveryRepository.delete(delivery);
    }

    private Delivery findDelivery(Long deliveryId) {
        return deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> ApiException.notFound("Поставка с id=" + deliveryId + " не найдена"));
    }

    private static void validateRequest(DeliveryCreateRequest request) {
        if (request == null) {
            throw ApiException.badRequest("Тело запроса не может быть пустым");
        }
        if (request.supplierId() == null) {
            throw ApiException.badRequest("Укажите поставщика");
        }
        if (request.deliveryDate() == null) {
            throw ApiException.badRequest("Укажите дату поставки");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw ApiException.badRequest("Добавьте хотя бы один вид продукции");
        }
        for (DeliveryCreateRequest.DeliveryItemRequest item : request.items()) {
            if (item == null || item.productId() == null) {
                throw ApiException.badRequest("Укажите вид продукции для каждой позиции поставки");
            }
            if (item.weightKg() == null || item.weightKg().signum() <= 0) {
                throw ApiException.badRequest("Вес продукции должен быть больше нуля");
            }
        }
    }

    private static void validatePeriod(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw ApiException.badRequest("Дата начала периода не может быть позже даты окончания");
        }
    }
}
