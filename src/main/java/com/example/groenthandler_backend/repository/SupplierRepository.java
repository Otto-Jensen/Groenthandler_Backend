package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {

    Supplier findByCvr(String cvr);

    Supplier findByNameIgnoreCase(String name);
}
