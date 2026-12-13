package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.PriceHistoryResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import com.example.groenthandler_backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class PriceHistoryService {

    private final ProductRepository productRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final Clock clock;

    @Autowired
    public PriceHistoryService(
            ProductRepository productRepository,
            InvoiceLineRepository invoiceLineRepository) {
        this(productRepository, invoiceLineRepository, Clock.systemDefaultZone());
    }

    PriceHistoryService(
            ProductRepository productRepository,
            InvoiceLineRepository invoiceLineRepository,
            Clock clock) {
        this.productRepository = productRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.clock = clock;
    }

    public PriceHistoryResponse getPriceHistory(
            Integer productId,
            String period,
            LocalDate fromDate,
            LocalDate toDate) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Varen blev ikke fundet."
                ));

        LocalDate effectiveFromDate = resolveFromDate(period, fromDate);

        if (effectiveFromDate != null && toDate != null && effectiveFromDate.isAfter(toDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fra-dato kan ikke være efter til-dato."
            );
        }

        List<PriceHistoryResponse.PriceHistoryEntry> entries =
                invoiceLineRepository.findPriceHistoryByProductId(productId, effectiveFromDate, toDate)
                        .stream()
                        .sorted(Comparator
                                .comparing((InvoiceLine line) -> line.getInvoice().getInvoiceDate(),
                                        Comparator.nullsLast(Comparator.naturalOrder()))
                                .thenComparing(line -> line.getInvoice().getId(),
                                        Comparator.nullsLast(Comparator.naturalOrder()))
                                .thenComparing(InvoiceLine::getId,
                                        Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(line -> mapToEntry(line, product))
                        .toList();

        String supplierName = product.getSupplier() != null
                ? product.getSupplier().getName()
                : null;

        return new PriceHistoryResponse(
                product.getId(),
                product.getProductNumber(),
                product.getName(),
                supplierName,
                entries
        );
    }

    private LocalDate resolveFromDate(String period, LocalDate fromDate) {
        if (fromDate != null) {
            return fromDate;
        }
        if (period == null || period.isBlank()) {
            return null;
        }

        LocalDate today = LocalDate.now(clock);
        return switch (period.trim().toLowerCase(Locale.ROOT)) {
            case "3m" -> today.minusMonths(3);
            case "6m" -> today.minusMonths(6);
            case "1y" -> today.minusYears(1);
            case "all" -> null;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ugyldig tidsperiode. Brug 3m, 6m, 1y eller all."
            );
        };
    }

    private PriceHistoryResponse.PriceHistoryEntry mapToEntry(InvoiceLine line, Product product) {
        Invoice invoice = line.getInvoice();
        Supplier supplier = invoice.getSupplier() != null
                ? invoice.getSupplier()
                : product.getSupplier();

        return new PriceHistoryResponse.PriceHistoryEntry(
                line.getId(),
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                supplier != null ? supplier.getName() : null,
                line.getUnitPrice(),
                line.getQuantity(),
                line.getUnit(),
                invoice.getCurrency()
        );
    }
}
