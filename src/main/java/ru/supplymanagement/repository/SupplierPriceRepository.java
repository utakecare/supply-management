package ru.supplymanagement.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.supplymanagement.entity.SupplierPrice;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SupplierPriceRepository extends JpaRepository<SupplierPrice, Long> {

    @EntityGraph(attributePaths = "product")
    List<SupplierPrice> findAllBySupplierId(Long supplierId);

    @EntityGraph(attributePaths = "product")
    @Query("""
            select sp from SupplierPrice sp
            where sp.supplier.id = :supplierId
              and sp.validFrom <= :date
              and sp.validTo >= :date
            """)
    List<SupplierPrice> findActivePrices(Long supplierId, LocalDate date);

    @EntityGraph(attributePaths = "product")
    @Query("""
            select sp from SupplierPrice sp
            where sp.supplier.id = :supplierId
              and sp.product.id = :productId
              and sp.validFrom <= :date
              and sp.validTo >= :date
           """)
    Optional<SupplierPrice> findActivePrice(
            Long supplierId,
            Long productId,
            LocalDate date);

    @Query("""
             select count(sp) from SupplierPrice sp
             where sp.supplier.id = :supplierId
               and sp.product.id = :productId
               and sp.validFrom <= :validTo
               and sp.validTo >= :validFrom
            """)
    long countOverlapping(
            @Param("supplierId") Long supplierId,
            @Param("productId") Long productId,
            @Param("validFrom") LocalDate validFrom,
            @Param("validTo") LocalDate validTo);

    Optional<SupplierPrice> findByIdAndSupplierId(Long id, Long supplierId);
}
