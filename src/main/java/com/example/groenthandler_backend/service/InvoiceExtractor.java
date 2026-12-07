package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;

public interface InvoiceExtractor {
    AICallResponse extractInvoice (byte[] pdfBytes);
}
