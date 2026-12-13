
package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceDeleteServiceTest {

    private final InvoiceRepository invoices =
            mock(InvoiceRepository.class);

    private final InvoiceLineRepository lines =
            mock(InvoiceLineRepository.class);

    private final InvoiceDeleteService service =
            new InvoiceDeleteService(invoices, lines);

    @Test
    void deletesExistingInvoice() {

        Invoice invoice = new Invoice();

        when(invoices.findById(1))
                .thenReturn(Optional.of(invoice));

        when(lines.findByInvoice_Id(1))
                .thenReturn(List.of());

        service.delete(1);

        verify(invoices).delete(invoice);
        verify(invoices).flush();
    }

    @Test
    void deletesInvoiceLinesBeforeInvoice() {

        Invoice invoice = new Invoice();

        InvoiceLine line = new InvoiceLine();

        List<InvoiceLine> invoiceLines = List.of(line);

        when(invoices.findById(1))
                .thenReturn(Optional.of(invoice));

        when(lines.findByInvoice_Id(1))
                .thenReturn(invoiceLines);

        service.delete(1);

        InOrder order = inOrder(lines, invoices);

        order.verify(lines).deleteAll(invoiceLines);
        order.verify(lines).flush();
        order.verify(invoices).delete(invoice);
        order.verify(invoices).flush();
    }

    @Test
    void throwsNotFoundWhenInvoiceDoesNotExist() {

        when(invoices.findById(99))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.delete(99)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        assertEquals(
                "Fakturaen findes ikke.",
                exception.getReason()
        );
    }

    @Test
    void doesNotDeleteAnythingWhenInvoiceDoesNotExist() {

        when(invoices.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.delete(99)
        );

        verify(invoices).findById(99);
        verifyNoMoreInteractions(invoices);
        verifyNoInteractions(lines);
    }
}
