package com.example.groenthandler_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AICallResponse(
        String supplierName,
        String supplierCvr,
        String invoiceNumber,
        LocalDate invoiceDate,
        String currency,
        List<ExtractedInvoiceLine> invoiceLines) {

    public record ExtractedInvoiceLine(
            String productNumber,
            String productName,
            BigDecimal quantity,
            BigDecimal unitPrice,
            String unit) {
    }
}