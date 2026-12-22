package ru.supplymanagement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DeliveryCreateRequest(

        @NotNull(message = "Укажите поставщика")
        Long supplierId,

        @NotNull(message = "Укажите дату поставки")
        LocalDate deliveryDate,

        @NotEmpty(message = "Добавьте хотя бы один вид продукции")
        List<@Valid DeliveryItemRequest> items) {

    public record DeliveryItemRequest(

            @NotNull(message = "Укажите вид продукции")
            Long productId,

            @NotNull(message = "Укажите вес продукции")
            @DecimalMin(value = "0.001", message = "Вес должен быть больше нуля")
            @Digits(integer = 9, fraction = 3, message = "Вес: не более 3 знаков после запятой")
            BigDecimal weightKg) {
    }
}
