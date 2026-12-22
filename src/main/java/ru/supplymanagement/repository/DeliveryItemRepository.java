package ru.supplymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.supplymanagement.entity.DeliveryItem;

import java.time.LocalDate;
import java.util.List;

public interface DeliveryItemRepository extends JpaRepository<DeliveryItem, Long> {

    @Query("""
            select d.supplier.id as supplierId,
                   d.supplier.name as supplierName,
                   i.product.id as productId,
                   i.product.name as productName,
                   i.product.category as category,
                   sum(i.weightKg) as totalWeightKg,
                   sum(i.cost) as totalCost
            from DeliveryItem i
            join i.delivery d
            where d.deliveryDate >= :from and d.deliveryDate <= :to
            group by d.supplier.id, d.supplier.name, i.product.id, i.product.name, i.product.category
            """)
    List<SupplierProductAggregate> aggregateBySupplierAndProduct(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}
