package ru.supplymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.supplymanagement.entity.Supplier;

import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findAllByOrderByIdAsc();
}
