package com.example.groenthandler_backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceUpdateRequest(List<InvoiceLineUpdate> invoiceLines) {
    public record InvoiceLineUpdate(Integer id, String productNumber,
                                    String productName, BigDecimal quantity, BigDecimal unitPrice) {
    }
}
