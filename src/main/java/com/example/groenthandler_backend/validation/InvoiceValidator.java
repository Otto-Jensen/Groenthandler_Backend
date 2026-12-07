package com.example.groenthandler_backend.validation;

import com.example.groenthandler_backend.dto.AICallResponse;
import org.springframework.stereotype.Component;

import java.util.Currency;

@Component
public class InvoiceValidator {

    public void validate(AICallResponse response) {

        if (response == null) {
            throw new IllegalArgumentException("Invoice response is missing");
        }

        validateSupplier(response);
        validateInvoice(response);
        validateInvoiceLines(response);
    }

    private void validateSupplier(AICallResponse response) {

        if (response.supplierName() == null || response.supplierName().isBlank()) {

            throw new IllegalArgumentException("Supplier name is missing");
        }
    }

    private void validateInvoice(AICallResponse response) {

        if (response.invoiceNumber() == null || response.invoiceNumber().isBlank()) {

            throw new IllegalArgumentException("Invoice number is missing");
        }

        if (response.invoiceDate() == null) {

            throw new IllegalArgumentException("Invoice date is missing");
        }

        if (response.currency() == null || response.currency().isBlank()) {

            throw new IllegalArgumentException("Currency is missing");
        }

        Currency.getInstance(response.currency());
    }

    private void validateInvoiceLines(AICallResponse response) {

        if (response.invoiceLines() == null ||
                response.invoiceLines().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invoice contains no products");
        }

        for (var line : response.invoiceLines()) {

            if (line == null) {
                throw new IllegalArgumentException("Invoice line is missing");
            }

            if (line.productName() == null || line.productName().isBlank()) {

                throw new IllegalArgumentException("Product name is missing");
            }

            if (line.quantity() == null || line.quantity().signum() <= 0) {

                throw new IllegalArgumentException("Invalid product quantity");
            }

            if (line.unitPrice() == null || line.unitPrice().signum() < 0) {

                throw new IllegalArgumentException("Invalid unit price");
            }
        }
    }
}