package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.dto.InvoiceUpdateRequest;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.PriceComparison;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final PriceService priceService;
    private final ProductService productService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoiceLineRepository invoiceLineRepository,
            PriceService priceService,
            ProductService productService) {

        this.invoiceRepository = invoiceRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.priceService = priceService;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse.InvoiceSummary> getAllInvoices() {

        List<Invoice> invoices = invoiceRepository.findAll(
                Sort.by(Sort.Direction.DESC, "invoiceDate", "id"));

        List<InvoiceResponse.InvoiceSummary> summaries = new ArrayList<>();

        for (Invoice invoice : invoices) {

            InvoiceResponse.InvoiceSummary summary =
                    new InvoiceResponse.InvoiceSummary(
                            invoice.getId(),
                            invoice.getInvoiceNumber(),
                            invoice.getSupplier().getName(),
                            invoice.getInvoiceDate()
                    );

            summaries.add(summary);
        }

        return summaries;
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Integer id) {
        return mapToResponse(findInvoice(id));
    }

    @Transactional
    public InvoiceResponse update(Integer id, InvoiceUpdateRequest request) {

        Invoice invoice = findInvoice(id);

        if (request == null || request.invoiceLines() == null || request.invoiceLines().isEmpty()) {

            throw badRequest("Ingen varelinjer modtaget.");
        }

        Map<Integer, InvoiceLine> existing = new HashMap<>();

        for (InvoiceLine line : invoiceLineRepository.findByInvoice_Id(id)) {
            existing.put(line.getId(), line);
        }

        Set<Integer> seen = new HashSet<>();

        for (var change : request.invoiceLines()) {

            if (change == null || !existing.containsKey(change.id()) || !seen.add(change.id())) {

                throw badRequest("Ugyldig eller gentaget varelinje.");
            }

            validateLineUpdate(change);

            InvoiceLine line = existing.get(change.id());

            Product product = productService.correctProduct(line.getProduct(), change.productNumber(), change.productName());

            line.setProduct(product);
            line.setQuantity(change.quantity());
            line.setUnitPrice(change.unitPrice());
        }

        invoiceLineRepository.flush();

        return mapToResponse(invoice);
    }

    @Transactional
    public void deleteInvoice(Integer id) {

        Invoice invoice = findInvoice(id);

        invoiceLineRepository.deleteAll(invoiceLineRepository.findByInvoice_Id(id)
        );

        invoiceLineRepository.flush();

        invoiceRepository.delete(invoice);
    }

    private Invoice findInvoice(Integer id) {

        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fakturaen findes ikke."
                ));
    }

    private void validateLineUpdate(
            InvoiceUpdateRequest.InvoiceLineUpdate change) {

        if (change.productName() == null
                || change.productName().isBlank()
                || change.quantity() == null
                || change.quantity().signum() <= 0
                || change.unitPrice() == null
                || change.unitPrice().signum() < 0) {

            throw badRequest("Kontrollér varenavn, antal og pris.");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {

        List<InvoiceResponse.InvoiceLineResponse> lines =
                invoiceLineRepository.findByInvoice_Id(invoice.getId()).stream().map(this::mapInvoiceLine).toList();

        return new InvoiceResponse(invoice.getId(), invoice.getInvoiceNumber(), invoice.getSupplier().getName(), invoice.getInvoiceDate(), lines
        );
    }

    private InvoiceResponse.InvoiceLineResponse mapInvoiceLine(InvoiceLine line) {

        PriceComparison comparison = priceService.compareInvoiceLine(line);

        return new InvoiceResponse.InvoiceLineResponse(
                line.getId(),
                line.getProduct().getId(),
                line.getProduct().getProductNumber(),
                line.getProduct().getName(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getUnit(),
                comparison.previousPrice(),
                comparison.difference(),
                comparison.status(),
                comparison.percentage()
        );
    }
}