package com.example.groenthandler_backend.dto;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

public record InvoiceResponse(
        Integer id,
        String invoiceNumber,
        String supplierName,
        LocalDate invoiceDate,
        List<InvoiceLineResponse> invoiceLines
) {

    public record InvoiceLineResponse(
            Integer id,
            Integer productId,
            String productNumber,
            String productName,
            BigDecimal quantity,
            BigDecimal unitPrice,
            String unit,
            BigDecimal previousPrice,
            BigDecimal priceDifference,
            String priceStatus
    ) {
    }
}