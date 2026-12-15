package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.PriceHistoryResponse;
import com.example.groenthandler_backend.model.*;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import com.example.groenthandler_backend.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class PriceService {

    private final ProductRepository productRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final Clock clock;

    @Autowired
    public PriceService(
            ProductRepository productRepository,
            InvoiceLineRepository invoiceLineRepository) {

        this(productRepository, invoiceLineRepository, Clock.systemDefaultZone());
    }

    PriceService(ProductRepository productRepository, InvoiceLineRepository invoiceLineRepository, Clock clock) {

        this.productRepository = productRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.clock = clock;
    }

    public PriceComparison compareInvoiceLine(InvoiceLine currentLine) {

        InvoiceLine previousLine = invoiceLineRepository.findPreviousPurchase(currentLine.getProduct(), currentLine.getInvoice().getInvoiceDate());

        return comparePrices(previousLine, currentLine);
    }

    public PriceHistoryResponse getPriceHistory(
            Integer productId,
            String period,
            LocalDate fromDate,
            LocalDate toDate) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Varen blev ikke fundet."
                ));

        LocalDate effectiveFromDate = resolveFromDate(period, fromDate);

        if (effectiveFromDate != null && toDate != null && effectiveFromDate.isAfter(toDate)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fra-dato kan ikke være efter til-dato.");
        }

        List<InvoiceLine> lines =
                invoiceLineRepository.findPriceHistoryByProductId(productId, effectiveFromDate, toDate)
                        .stream()
                        .sorted(Comparator
                                .comparing((InvoiceLine line) ->
                                        line.getInvoice().getInvoiceDate())
                                .thenComparing(line ->
                                        line.getInvoice().getId())
                                .thenComparing(InvoiceLine::getId))
                        .toList();

        List<PriceHistoryResponse.PriceHistoryEntry> entries = new ArrayList<>();

        InvoiceLine previousLine = null;

        for (InvoiceLine line : lines) {

            PriceComparison comparison = null;

            if (previousLine != null) {
                comparison = comparePrices(previousLine, line);
            }

            entries.add(mapToEntry(line, product, comparison));

            previousLine = line;
        }

        boolean comparableSeries = isComparableSeries(lines);

        PriceComparison periodComparison = null;

        if (lines.size() > 1) {

            if (comparableSeries) {
                periodComparison = comparePrices(
                        lines.getFirst(),
                        lines.getLast()
                );
            } else {
                periodComparison = new PriceComparison(null, null, null, PriceStatus.NOT_COMPARABLE);
            }
        }

        return new PriceHistoryResponse(
                product.getId(),
                product.getProductNumber(),
                product.getName(),
                supplierName(product.getSupplier()),
                entries,
                periodComparison,
                comparableSeries
        );
    }

    private PriceComparison comparePrices(
            InvoiceLine previous, InvoiceLine current) {

        if (previous == null) {
            return new PriceComparison(
                    null, null, null, PriceStatus.NEW);
        }

        if (!isComparable(previous, current)) {
            return new PriceComparison(null, null, null, PriceStatus.NOT_COMPARABLE);
        }

        BigDecimal oldPrice = previous.getUnitPrice();
        BigDecimal newPrice = current.getUnitPrice();

        BigDecimal difference = newPrice.subtract(oldPrice);

        PriceStatus status = switch (difference.signum()) {
            case 1 -> PriceStatus.INCREASE;
            case -1 -> PriceStatus.DECREASE;
            default -> PriceStatus.UNCHANGED;
        };

        BigDecimal percentage = null;

        if (oldPrice.signum() != 0) {
            percentage = difference.multiply(BigDecimal.valueOf(100)).divide(oldPrice, 2, RoundingMode.HALF_UP);
        }

        return new PriceComparison(oldPrice, difference, percentage, status);
    }

    private boolean isComparable(InvoiceLine previous, InvoiceLine current) {

        return previous.getUnitPrice() != null
                && current.getUnitPrice() != null
                && sameValue(previous.getUnit(), current.getUnit())
                && sameValue(
                previous.getInvoice().getCurrency(),
                current.getInvoice().getCurrency());
    }

    private boolean isComparableSeries(List<InvoiceLine> lines) {

        if (lines.isEmpty()) {
            return true;
        }

        InvoiceLine first = lines.getFirst();

        if (lines.size() == 1) {
            return first.getUnitPrice() != null;
        }

        for (InvoiceLine line : lines) {
            if (!isComparable(first, line)) {
                return false;
            }
        }

        return true;
    }

    private boolean sameValue(String first, String second) {

        return first != null
                && second != null
                && !first.isBlank()
                && first.strip().equalsIgnoreCase(second.strip());
    }

    private LocalDate resolveFromDate(String period, LocalDate fromDate) {

        if (fromDate != null) {
            return fromDate;
        }

        if (period == null || period.isBlank()) {
            return null;
        }

        LocalDate today = LocalDate.now(clock);

        return switch (period.strip().toLowerCase(Locale.ROOT)) {
            case "3m" -> today.minusMonths(3);
            case "6m" -> today.minusMonths(6);
            case "1y" -> today.minusYears(1);
            case "all" -> null;

            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ugyldig tidsperiode."
            );
        };
    }

    private PriceHistoryResponse.PriceHistoryEntry mapToEntry(
            InvoiceLine line,
            Product product,
            PriceComparison comparison) {

        Invoice invoice = line.getInvoice();
        Supplier supplier = invoice.getSupplier();

        if (supplier == null) {
            supplier = product.getSupplier();
        }

        return new PriceHistoryResponse.PriceHistoryEntry(
                line.getId(),
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                supplierName(supplier),
                line.getUnitPrice(),
                line.getQuantity(),
                line.getUnit(),
                invoice.getCurrency(),
                comparison
        );
    }

    private String supplierName(Supplier supplier) {

        if (supplier == null) {
            return null;
        }

        return supplier.getName();
    }
}