package ru.supplymanagement.dto.response;

import ru.supplymanagement.dto.ProductDto;
import ru.supplymanagement.dto.SupplierDto;
import ru.supplymanagement.entity.Delivery;
import ru.supplymanagement.entity.DeliveryItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DeliveryResponse(
        Long id,
        SupplierDto supplier,
        LocalDate deliveryDate,
        Instant createdAt,
        List<DeliveryItemResponse> items,
        BigDecimal totalWeightKg,
        BigDecimal totalCost
) {

    public static DeliveryResponse from(Delivery delivery) {
        List<DeliveryItemResponse> itemResponses = delivery.getItems().stream()
                .map(DeliveryItemResponse::from)
                .toList();

        BigDecimal totalWeight = itemResponses.stream()
                .map(DeliveryItemResponse::weightKg)
                .reduce(new BigDecimal("0.000"), BigDecimal::add)
                .setScale(3, RoundingMode.UNNECESSARY);

        BigDecimal totalCost = itemResponses.stream()
                .map(DeliveryItemResponse::cost)
                .reduce(new BigDecimal("0.00"), BigDecimal::add)
                .setScale(2, RoundingMode.UNNECESSARY);

        return new DeliveryResponse(
                delivery.getId(),
                SupplierDto.from(delivery.getSupplier()),
                delivery.getDeliveryDate(),
                delivery.getCreatedAt(),
                itemResponses,
                totalWeight,
                totalCost);
    }

    public record DeliveryItemResponse(
            Long id,
            ProductDto product,
            BigDecimal weightKg,
            BigDecimal pricePerKg,
            BigDecimal cost) {

        public static DeliveryItemResponse from(DeliveryItem item) {
            return new DeliveryItemResponse(
                    item.getId(),
                    ProductDto.from(item.getProduct()),
                    item.getWeightKg().setScale(3, RoundingMode.UNNECESSARY),
                    item.getPricePerKg().setScale(2, RoundingMode.UNNECESSARY),
                    item.getCost().setScale(2, RoundingMode.UNNECESSARY));
        }
    }
}
