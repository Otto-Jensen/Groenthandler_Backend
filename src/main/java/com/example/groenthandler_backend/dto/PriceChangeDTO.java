package com.example.groenthandler_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceChangeDTO(
        Integer productId,
        String productName,
        String supplierName,
        BigDecimal oldPrice,
        BigDecimal newPrice,
        BigDecimal difference,
        LocalDate latestInvoiceDate,
        String status // "INCREASE", "DECREASE", "UNCHANGED" eller "NEW"
) {
}