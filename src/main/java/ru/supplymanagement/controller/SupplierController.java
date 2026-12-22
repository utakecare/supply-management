package ru.supplymanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.supplymanagement.dto.SupplierDto;
import ru.supplymanagement.service.CatalogService;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final CatalogService catalogService;

    public SupplierController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<SupplierDto> list() {
        return catalogService.getSuppliers();
    }
}
