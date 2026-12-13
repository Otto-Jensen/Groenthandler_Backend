package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceQueryServiceTest {

    private InvoiceRepository invoiceRepository;
    private InvoiceLineRepository invoiceLineRepository;
    private InvoiceQueryService invoiceQueryService;
    private PriceChangeService priceChangeService;

    @BeforeEach
    void setUp() {
        invoiceRepository = mock(InvoiceRepository.class);
        invoiceLineRepository = mock(InvoiceLineRepository.class);
        priceChangeService = mock(PriceChangeService.class);
        invoiceQueryService = new InvoiceQueryService(invoiceRepository, invoiceLineRepository, priceChangeService);
    }

    // Test 1 - Henter alle fakturaer
    @Test
    void shouldReturnAllInvoices() {

        Invoice invoice = createInvoice();

        when(invoiceRepository.findAll(any(Sort.class)))
                .thenReturn(List.of(invoice));

        when(invoiceLineRepository.findByInvoice_Id(1))
                .thenReturn(List.of());

        List<InvoiceResponse> result =
                invoiceQueryService.getAllInvoices();

        assertEquals(1, result.size());
        assertEquals("9636", result.get(0).invoiceNumber());
        assertEquals("Leziz Food ApS", result.get(0).supplierName());
    }

    // Test 2 - Kontrollerer sortering efter fakturadato
    @Test
    void shouldSortInvoicesByNewestDate() {

        Sort expectedSort = Sort.by(
                Sort.Direction.DESC,
                "invoiceDate",
                "id"
        );

        when(invoiceRepository.findAll(expectedSort))
                .thenReturn(List.of());

        invoiceQueryService.getAllInvoices();

        verify(invoiceRepository).findAll(expectedSort);
    }

    // Test 3 - Henter en bestemt faktura
    @Test
    void shouldReturnInvoiceById() {

        Invoice invoice = createInvoice();

        when(invoiceRepository.findById(1))
                .thenReturn(Optional.of(invoice));

        when(invoiceLineRepository.findByInvoice_Id(1))
                .thenReturn(List.of());

        InvoiceResponse result =
                invoiceQueryService.getInvoiceById(1);

        assertEquals(1, result.id());
        assertEquals("9636", result.invoiceNumber());
        assertEquals("Leziz Food ApS", result.supplierName());
        assertEquals(
                LocalDate.of(2025, 3, 13),
                result.invoiceDate()
        );
    }

    // Test 4 - Fakturaen eksisterer ikke
    @Test
    void shouldThrowExceptionWhenInvoiceNotFound() {

        when(invoiceRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> invoiceQueryService.getInvoiceById(999)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    // Test 5 - Ingen fakturaer i databasen
    @Test
    void shouldReturnEmptyListWhenNoInvoicesExist() {

        when(invoiceRepository.findAll(any(Sort.class)))
                .thenReturn(List.of());

        List<InvoiceResponse> result =
                invoiceQueryService.getAllInvoices();

        assertTrue(result.isEmpty());
    }

    // Hjælpemetode til oprettelse af testdata
    private Invoice createInvoice() {

        Supplier supplier = new Supplier();
        supplier.setName("Leziz Food ApS");

        Invoice invoice = new Invoice();
        invoice.setId(1);
        invoice.setInvoiceNumber("9636");
        invoice.setInvoiceDate(LocalDate.of(2025, 3, 13));
        invoice.setSupplier(supplier);

        return invoice;
    }
}