
package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.validation.InvoiceValidator;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceServiceTest {

    private final InvoiceExtractor extractor =
            mock(InvoiceExtractor.class);

    private final InvoiceValidator validator =
            mock(InvoiceValidator.class);

    private final InvoicePersistenceService persistenceService =
            mock(InvoicePersistenceService.class);

    private final InvoiceService service =
            new InvoiceService(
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

    @Test
    void rejectsDuplicatePdf() throws Exception {

        byte[] bytes = "%PDF-1.7\n"
                .getBytes(StandardCharsets.US_ASCII);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "duplicate.pdf",
                "application/pdf",
                bytes
        );

        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(bytes)
        );

        when(persistenceService.alreadyUploaded(hash))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.upload(file)
        );

        assertEquals(
                "Denne PDF er allerede registreret.",
                exception.getMessage()
        );

        verify(persistenceService).alreadyUploaded(hash);
        verifyNoMoreInteractions(persistenceService);
        verifyNoInteractions(extractor);
        verifyNoInteractions(validator);
    }

    @Test
    void checksPdfHash() throws Exception {

        byte[] bytes = "%PDF-1.7\n"
                .getBytes(StandardCharsets.US_ASCII);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "invoice.pdf",
                "application/pdf",
                bytes
        );

        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(bytes)
        );

        when(persistenceService.alreadyUploaded(hash))
                .thenReturn(false);

        service.upload(file);

        verify(persistenceService).alreadyUploaded(hash);
        verify(extractor).extractInvoice(bytes);
        verify(persistenceService).saveInvoice(isNull(), eq(hash));
    }
}
