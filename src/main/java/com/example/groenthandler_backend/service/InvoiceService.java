package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.validation.InvoiceValidator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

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


    public Invoice upload(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Vælg en PDF-faktura.");
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("Filen må højst være 10 MB.");
        }

        String name = file.getOriginalFilename();
        byte[] bytes = file.getBytes();

        if (name == null ||
                !name.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf") ||
                bytes.length < 5 ||
                !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {

            throw new IllegalArgumentException("Kun PDF-filer accepteres.");
        }

        String hash;
        try {
            hash = java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        if (invoicePersistenceService.alreadyUploaded(hash)) {
            throw new IllegalArgumentException("Denne PDF er allerede registreret.");
        }
        AICallResponse response = invoiceExtractor.extractInvoice(bytes);
        invoiceValidator.validate(response);
        return invoicePersistenceService.saveInvoice(response, hash);
    }
}