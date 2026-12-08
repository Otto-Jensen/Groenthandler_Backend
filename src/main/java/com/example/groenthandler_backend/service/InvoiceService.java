package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.validation.InvoiceValidator;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private final InvoiceExtractor invoiceExtractor;
    private final InvoiceValidator invoiceValidator;
    private final InvoicePersistenceService invoicePersistenceService;

    public InvoiceService(InvoiceExtractor invoiceExtractor, InvoiceValidator invoiceValidator, InvoicePersistenceService invoicePersistenceService) {
        this.invoiceExtractor = invoiceExtractor;
        this.invoiceValidator = invoiceValidator;
        this.invoicePersistenceService = invoicePersistenceService;
    }

    public Invoice processInvoice(byte[] pdfBytes) {

        AICallResponse response =
                invoiceExtractor.extractInvoice(pdfBytes);

        invoiceValidator.validate(response);

        return invoicePersistenceService.saveInvoice(response);
    }
}