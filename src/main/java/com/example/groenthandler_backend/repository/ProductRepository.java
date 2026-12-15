package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    Product findByProductNumberAndSupplier(
            String productNumber, Supplier supplier);

    Product findByNameIgnoreCaseAndSupplier(
            String name, Supplier supplier);

    List<Product> findBySupplier_Id(Integer supplierId);
}