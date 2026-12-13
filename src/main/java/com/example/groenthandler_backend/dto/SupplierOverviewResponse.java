package com.example.groenthandler_backend.dto;

import java.time.LocalDate;

public record SupplierOverviewResponse(Integer id, String name, String cvr) {

    public record ProductResponse(Integer id, String productNumber, String name) {
    }

    public record InvoiceResponse(Integer id, String invoiceNumber, LocalDate invoiceDate) {
    }
}
