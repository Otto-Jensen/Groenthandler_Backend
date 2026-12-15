package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.validation.InvoiceValidator;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceImportServiceTest {

    private final InvoiceExtractor extractor =
            mock(InvoiceExtractor.class);

    private final InvoiceValidator validator =
            mock(InvoiceValidator.class);

    private final InvoicePersistenceService persistenceService =
            mock(InvoicePersistenceService.class);

    private final InvoiceImportService service =
            new InvoiceImportService(
                    extractor,
                    validator,
                    persistenceService
            );

    @Test
    void rejectsEmptyFile() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.upload(file)
        );

        verifyNoInteractions(extractor);
        verifyNoInteractions(validator);
        verifyNoInteractions(persistenceService);
    }

    @Test
    void rejectsFakePdf() {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "fake.pdf",
                "application/pdf",
                "hello".getBytes(StandardCharsets.UTF_8)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.upload(file)
        );

        verifyNoInteractions(extractor);
        verifyNoInteractions(validator);
        verifyNoInteractions(persistenceService);
    }

    @Test
    void forwardsPdfBytes() throws Exception {

        byte[] bytes = "%PDF-1.7\n"
                .getBytes(StandardCharsets.US_ASCII);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "invoice.pdf",
                "application/pdf",
                bytes
        );

        service.upload(file);

        verify(extractor).extractInvoice(bytes);
    }
}