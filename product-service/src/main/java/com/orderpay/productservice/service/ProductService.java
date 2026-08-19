package com.orderpay.productservice.service;

import com.orderpay.productservice.dto.ProductRequest;
import com.orderpay.productservice.entity.Product;
import com.orderpay.productservice.enums.ProductStatus;
import com.orderpay.productservice.exception.ProductNotFoundException;
import com.orderpay.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // CREATE
    public Product createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new IllegalArgumentException(
                    "Product already exists with SKU: " + request.getSku()
            );
        }

        Product product = new Product();

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());

        return productRepository.save(product);
    }

    // GET ALL
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // GET BY ID
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    // GET BY SKU
    public Product getProductBySku(String sku) {

        return productRepository.findBySku(sku)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found with SKU: " + sku
                        )
                );
    }

    // GET BY CATEGORY
    public List<Product> getProductsByCategory(String category) {

        return productRepository.findByCategory(category);
    }

    // GET BY STATUS
    public List<Product> getProductsByStatus(ProductStatus status) {

        return productRepository.findByStatus(status);
    }

    // UPDATE
    public Product updateProduct(
            Long id,
            ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (!product.getSku().equals(request.getSku())
                && productRepository.existsBySku(request.getSku())) {

            throw new IllegalArgumentException(
                    "Product already exists with SKU: " + request.getSku()
            );
        }

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());

        return productRepository.save(product);
    }

    // DELETE
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        productRepository.delete(product);
    }
}