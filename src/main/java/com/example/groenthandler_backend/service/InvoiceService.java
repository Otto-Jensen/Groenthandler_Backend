package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class InvoiceService {

    private final InvoiceExtractor extractor;

    public InvoiceService(InvoiceExtractor extractor) {
        this.extractor = extractor;
    }

    public AICallResponse upload(MultipartFile file) throws IOException {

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

        return extractor.extractInvoice(bytes);
    }
}