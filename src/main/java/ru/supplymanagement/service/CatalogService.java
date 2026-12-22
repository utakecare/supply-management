package ru.supplymanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.supplymanagement.dto.ProductDto;
import ru.supplymanagement.dto.SupplierDto;
import ru.supplymanagement.entity.Product;
import ru.supplymanagement.entity.Supplier;
import ru.supplymanagement.exception.ApiException;
import ru.supplymanagement.repository.ProductRepository;
import ru.supplymanagement.repository.SupplierRepository;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private static final Comparator<Product> PRODUCT_ORDER = Comparator
            .comparingInt((Product product) -> product.getCategory().ordinal())
            .thenComparing(Product::getId);

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public CatalogService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    public List<SupplierDto> getSuppliers() {
        return supplierRepository.findAllByOrderByIdAsc().stream()
                .map(SupplierDto::from)
                .toList();
    }

    public List<ProductDto> getProducts() {
        return productRepository.findAllByOrderByIdAsc().stream()
                .sorted(PRODUCT_ORDER)
                .map(ProductDto::from)
                .toList();
    }

    public Supplier requireSupplier(Long supplierId) {
        if (supplierId == null) {
            throw ApiException.badRequest("Не указан поставщик");
        }
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> ApiException.notFound("Поставщик с id=" + supplierId + " не найден"));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Supplier requireSupplierForUpdate(Long supplierId) {
        if (supplierId == null) {
            throw ApiException.badRequest("Не указан поставщик");
        }
        return supplierRepository.findByIdForUpdate(supplierId)
                .orElseThrow(() -> ApiException.notFound("Поставщик с id=" + supplierId + " не найден"));
    }

    public Product requireProduct(Long productId) {
        if (productId == null) {
            throw ApiException.badRequest("Не указан вид продукции");
        }
        return productRepository.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Вид продукции с id=" + productId + " не найден"));
    }
}
