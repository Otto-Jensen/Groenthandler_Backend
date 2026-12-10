package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Integer> {

    // Henter de 2 seneste fakturalinjer for et givent produkt, sorteret nyeste først
    List<InvoiceLine> findTop2ByProductOrderByInvoiceInvoiceDateDescIdDesc(Product product);

    List<InvoiceLine> findByInvoice_Id(Integer invoiceId);
}