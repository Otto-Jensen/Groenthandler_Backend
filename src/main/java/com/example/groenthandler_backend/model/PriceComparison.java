package com.example.groenthandler_backend.model;

import java.math.BigDecimal;

public record PriceComparison(
        BigDecimal previousPrice,
        BigDecimal difference,
        BigDecimal percentage,
        PriceStatus status
) {

}
