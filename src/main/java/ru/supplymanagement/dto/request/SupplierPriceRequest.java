package ru.supplymanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SupplierPriceRequest(

        @NotNull(message = "Укажите вид продукции")
        Long productId,

        @NotNull(message = "Укажите цену за кг")
        @DecimalMin(value = "0.01", message = "Цена должна быть больше нуля")
        @Digits(integer = 10, fraction = 2, message = "Цена: не более 2 знаков после запятой")
        BigDecimal pricePerKg,

        @NotNull(message = "Укажите дату начала периода")
        LocalDate validFrom,

        @NotNull(message = "Укажите дату окончания периода")
        LocalDate validTo) {
}
