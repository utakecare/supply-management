package ru.supplymanagement.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.supplymanagement.dto.request.SupplierPriceRequest;
import ru.supplymanagement.dto.response.SupplierPriceResponse;
import ru.supplymanagement.service.SupplierPriceService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers/{supplierId}/prices")
public class SupplierPriceController {

    private final SupplierPriceService supplierPriceService;

    public SupplierPriceController(SupplierPriceService supplierPriceService) {
        this.supplierPriceService = supplierPriceService;
    }

    @GetMapping
    public List<SupplierPriceResponse> list(
            @PathVariable Long supplierId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate onDate) {
        return supplierPriceService.getPrices(supplierId, onDate);
    }

    @PostMapping
    public ResponseEntity<SupplierPriceResponse> create(
            @PathVariable Long supplierId,
            @Valid @RequestBody SupplierPriceRequest request) {
        SupplierPriceResponse created = supplierPriceService.create(supplierId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{priceId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long supplierId,
            @PathVariable Long priceId) {
        supplierPriceService.delete(supplierId, priceId);
        return ResponseEntity.noContent().build();
    }
}
