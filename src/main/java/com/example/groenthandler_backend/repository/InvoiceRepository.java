package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    boolean existsByInvoiceNumberAndSupplier(String invoiceNumber, Supplier supplier);

    List<Invoice> findBySupplier_IdOrderByInvoiceDateDesc(Integer supplierId);

}
