package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
}
