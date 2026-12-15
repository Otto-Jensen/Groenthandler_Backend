package com.example.groenthandler_backend.dto;

import com.example.groenthandler_backend.model.PriceComparison;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PriceHistoryResponse(
        Integer productId,
        String productNumber,
        String productName,
        String supplierName,
        List<PriceHistoryEntry> priceHistory,
        PriceComparison periodComparison,
        boolean comparableSeries
) {

    public record PriceHistoryEntry(
            Integer invoiceLineId,
            Integer invoiceId,
            String invoiceNumber,
            LocalDate invoiceDate,
            String supplierName,
            BigDecimal unitPrice,
            BigDecimal quantity,
            String unit,
            String currency,
            PriceComparison comparison
    ) {}
}
