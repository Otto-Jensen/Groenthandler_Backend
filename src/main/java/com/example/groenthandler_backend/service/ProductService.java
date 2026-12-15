package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product findOrCreateProduct(
            String productNumber, String productName, Supplier supplier) {

        String number = normalizeNumber(productNumber);
        String name = productName.strip();

        Product product;
        if (number == null) {
            product = productRepository.findByNameIgnoreCaseAndSupplier(name, supplier);
        } else {
            product = productRepository.findByProductNumberAndSupplier(number, supplier);
        }

        if (product != null) {
            return product;
        }

        return productRepository.save(
                new Product(null, supplier, number, name)
        );
    }

    public Product correctProduct(
            Product product, String productNumber, String productName) {

        String number = normalizeNumber(productNumber);

        if (!Objects.equals(number, product.getProductNumber())) {
            product = findOrCreateProduct(number, productName, product.getSupplier()
            );
        }

        product.setName(productName.strip());

        return product;
    }

    private String normalizeNumber(String number) {
        if (number == null || number.isBlank()) {
            return null;
        }
        return number.strip();
    }
}