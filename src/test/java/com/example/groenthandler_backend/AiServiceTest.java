package com.example.groenthandler_backend;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.service.InvoiceExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class AiServiceTest {

    @Autowired
    private InvoiceExtractor invoiceExtractor;

    @Test
    void extractArlaInvoice() throws IOException {

        byte[] pdfBytes = Files.readAllBytes(Path.of("src/main/resources/invoices/Arla_eksempelfaktura (1).pdf"));

        AICallResponse response = invoiceExtractor.extractInvoice(pdfBytes);

        System.out.println(response);

        assertNotNull(response);
        assertEquals("TEST-2026-10452", response.invoiceNumber());
        assertEquals("DKK", response.currency());
        assertEquals(10, response.invoiceLines().size());

        assertEquals("100101", response.invoiceLines().getFirst().productNumber());

        assertEquals(0, new BigDecimal("8.40").compareTo(response.invoiceLines().getFirst().unitPrice()));
    }
}
