package com.orderpay.productservice.repository;

import com.orderpay.productservice.entity.Product;
import com.orderpay.productservice.enums.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    List<Product> findByCategory(String category);

    List<Product> findByStatus(ProductStatus status);

    boolean existsBySku(String sku);
}