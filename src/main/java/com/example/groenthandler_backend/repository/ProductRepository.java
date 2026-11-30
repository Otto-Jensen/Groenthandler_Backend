package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {
}
