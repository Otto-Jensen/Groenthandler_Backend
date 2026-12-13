package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository
        extends JpaRepository<Invoice, Integer> {

    boolean existsByPdfHash(String pdfHash);

    boolean existsByInvoiceNumberAndSupplier(String invoiceNumber, Supplier supplier);
}
