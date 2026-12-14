package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.PriceComparison;
import com.example.groenthandler_backend.model.PriceStatus;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Service
public class PriceChangeService {

    private final InvoiceLineRepository invoiceLineRepository;

    public PriceChangeService(InvoiceLineRepository invoiceLineRepository) {

        this.invoiceLineRepository = invoiceLineRepository;
    }

    public PriceComparison compareInvoiceLine(InvoiceLine currentLine) {

        InvoiceLine previousLine =
                invoiceLineRepository.findPreviousPurchase(
                        currentLine.getProduct(),
                        currentLine.getInvoice().getInvoiceDate()
                );

        if (previousLine == null) {
            return new PriceComparison(null, null, null, PriceStatus.NEW);
        }

        if (!isComparable(currentLine, previousLine)) {
            return new PriceComparison(null, null, null, PriceStatus.NOT_COMPARABLE);
        }

        BigDecimal oldPrice = previousLine.getUnitPrice();
        BigDecimal newPrice = currentLine.getUnitPrice();

        BigDecimal difference = newPrice.subtract(oldPrice);

        PriceStatus status = switch (difference.signum()) {
            case 1 -> PriceStatus.INCREASE;
            case -1 -> PriceStatus.DECREASE;
            default -> PriceStatus.UNCHANGED;
        };

        BigDecimal percentage = oldPrice.signum() == 0
                ? null
                : difference.multiply(BigDecimal.valueOf(100))
                  .divide(oldPrice, 2, RoundingMode.HALF_UP);

        return new PriceComparison(oldPrice, difference, percentage, status);
    }

    private boolean isComparable(InvoiceLine current, InvoiceLine previous) {

        return current.getUnitPrice() != null
                && previous.getUnitPrice() != null
                && sameValue(
                current.getUnit(),
                previous.getUnit())
                && sameValue(
                current.getInvoice().getCurrency(),
                previous.getInvoice().getCurrency());
    }

    private boolean sameValue(String first, String second) {

        return first != null
                && second != null
                && !first.isBlank()
                && first.trim().equalsIgnoreCase(second.trim());
    }
}