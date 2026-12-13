package com.example.groenthandler_backend.repository;

import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceLineRepository
        extends JpaRepository<InvoiceLine, Integer> {

    List<InvoiceLine> findByInvoice_Id(Integer invoiceId);

    List<InvoiceLine> findTop2ByProductOrderByInvoiceInvoiceDateDescIdDesc(Product product);

    @Query("""
    SELECT il FROM InvoiceLine il
    WHERE il.product = :product
    AND il.invoice.invoiceDate < :invoiceDate
    ORDER BY il.invoice.invoiceDate DESC,
             il.invoice.id DESC,
             il.id DESC
    LIMIT 1
    """)
    InvoiceLine findPreviousPurchase(@Param("product") Product product, @Param ("invoiceDate") LocalDate invoiceDate);

    // US9 - Henter prishistorik for en vare sorteret kronologisk (ældste først) med valgfri datofiltrering
    @Query("""
    SELECT il FROM InvoiceLine il
    WHERE il.product.id = :productId
    AND (:fromDate IS NULL OR il.invoice.invoiceDate >= :fromDate)
    AND (:toDate IS NULL OR il.invoice.invoiceDate <= :toDate)
    ORDER BY il.invoice.invoiceDate ASC,
             il.invoice.id ASC,
             il.id ASC
    """)
    List<InvoiceLine> findPriceHistoryByProductId(
            @Param("productId") Integer productId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}
