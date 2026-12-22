package ru.supplymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.supplymanagement.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();
}
