package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Finder varen ud fra varenummer og leverandør (undgår dubletter på tværs af leverandører)
    Optional<Product> findByProductNumberAndSupplier(String productNumber, Supplier supplier);
}
