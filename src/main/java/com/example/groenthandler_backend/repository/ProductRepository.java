package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Product findByProductNumberAndSupplier(String productNumber, Supplier supplier);

    Product findByNameIgnoreCaseAndSupplier(String name, Supplier supplier);

}
