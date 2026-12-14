package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.InvoiceUpdateRequest;
import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.model.*;
import com.example.groenthandler_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;

@Service
public class InvoiceUpdateService {
    private final InvoiceRepository invoices;
    private final InvoiceLineRepository lines;
    private final ProductService productService;
    private final InvoiceQueryService query;

    public InvoiceUpdateService(InvoiceRepository invoices, InvoiceLineRepository lines,ProductService productService, InvoiceQueryService query) {
        this.invoices = invoices;
        this.lines = lines;
        this.productService = productService;
        this.query = query;
    }

    @Transactional
    public InvoiceResponse update(Integer id, InvoiceUpdateRequest request) {
        Invoice invoice = invoices.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Fakturaen findes ikke."));
        if (request == null || request.invoiceLines() == null || request.invoiceLines().isEmpty()) {
            throw bad("Ingen varelinjer modtaget.");
        }
        Map<Integer, InvoiceLine> existing = new HashMap<>();
        for (InvoiceLine line : lines.findByInvoice_Id(id)) existing.put(line.getId(), line);
        Set<Integer> seen = new HashSet<>();
        for (var change : request.invoiceLines()) {
            if (change == null || !existing.containsKey(change.id()) || !seen.add(change.id()))
                throw bad("Ugyldig eller gentaget varelinje.");
            if (change.productName() == null || change.productName().isBlank()
                    || change.quantity() == null || change.quantity().signum() <= 0
                    || change.unitPrice() == null || change.unitPrice().signum() < 0)
                throw bad("Kontrollér varenavn, antal og pris.");

            InvoiceLine line = existing.get(change.id());

            Product product = productService.correctProduct(
                    line.getProduct(),
                    change.productNumber(),
                    change.productName()
            );

            line.setProduct(product);
            line.setQuantity(change.quantity());
            line.setUnitPrice(change.unitPrice());
        }
        lines.flush();
        return query.getInvoiceById(id);
    }

    @Transactional
    public void deleteInvoice(Integer id) {

        Invoice invoice = invoices.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fakturaen findes ikke."
                ));

        lines.deleteAll(lines.findByInvoice_Id(id));
        lines.flush();

        invoices.delete(invoice);
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
