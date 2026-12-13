package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.PriceHistoryResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import com.example.groenthandler_backend.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PriceHistoryServiceTest {

    private ProductRepository productRepository;
    private InvoiceLineRepository invoiceLineRepository;
    private PriceHistoryService priceHistoryService;

    private Supplier supplier;
    private Product product;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        invoiceLineRepository = mock(InvoiceLineRepository.class);

        Clock fixedClock = Clock.fixed(
                LocalDate.of(2026, 12, 13).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault()
        );

        priceHistoryService = new PriceHistoryService(
                productRepository,
                invoiceLineRepository,
                fixedClock
        );

        supplier = new Supplier(1, "12345678", "GrøntGrossisten ApS");
        product = new Product(10, supplier, "1001", "Økologiske tomater");

        when(productRepository.findById(10))
                .thenReturn(Optional.of(product));
    }

    // Test 1 - Udtrækker og sorterer prishistorik kronologisk efter fakturadato (ældste først)
    @Test
    void shouldReturnPriceHistorySortedChronologically() {
        InvoiceLine newest = createInvoiceLine(3, 103, "INV-103", LocalDate.of(2026, 11, 20), "32.50");
        InvoiceLine oldest = createInvoiceLine(1, 101, "INV-101", LocalDate.of(2026, 2, 10), "24.00");
        InvoiceLine middle = createInvoiceLine(2, 102, "INV-102", LocalDate.of(2026, 6, 15), "28.75");

        when(invoiceLineRepository.findPriceHistoryByProductId(10, null, null))
                .thenReturn(List.of(newest, oldest, middle));

        PriceHistoryResponse result = priceHistoryService.getPriceHistory(10, "all", null, null);

        assertEquals(10, result.productId());
        assertEquals("1001", result.productNumber());
        assertEquals("Økologiske tomater", result.productName());
        assertEquals("GrøntGrossisten ApS", result.supplierName());
        assertEquals(3, result.priceHistory().size());

        assertEquals(LocalDate.of(2026, 2, 10), result.priceHistory().get(0).invoiceDate());
        assertEquals(new BigDecimal("24.00"), result.priceHistory().get(0).unitPrice());
        assertEquals("INV-101", result.priceHistory().get(0).invoiceNumber());

        assertEquals(LocalDate.of(2026, 6, 15), result.priceHistory().get(1).invoiceDate());
        assertEquals(new BigDecimal("28.75"), result.priceHistory().get(1).unitPrice());

        assertEquals(LocalDate.of(2026, 11, 20), result.priceHistory().get(2).invoiceDate());
        assertEquals(new BigDecimal("32.50"), result.priceHistory().get(2).unitPrice());
    }

    // Test 2 - Sorterer stabilt efter faktura-ID og varelinje-ID ved samme fakturadato
    @Test
    void shouldSortByInvoiceIdAndLineIdWhenDatesAreEqual() {
        LocalDate sameDate = LocalDate.of(2026, 9, 1);
        InvoiceLine second = createInvoiceLine(20, 202, "INV-202", sameDate, "30.00");
        InvoiceLine first = createInvoiceLine(10, 201, "INV-201", sameDate, "27.00");

        when(invoiceLineRepository.findPriceHistoryByProductId(10, null, null))
                .thenReturn(List.of(second, first));

        PriceHistoryResponse result = priceHistoryService.getPriceHistory(10, null, null, null);

        assertEquals(2, result.priceHistory().size());
        assertEquals(201, result.priceHistory().get(0).invoiceId());
        assertEquals(202, result.priceHistory().get(1).invoiceId());
    }

    // Test 3 - En enkelt registreret pris returneres uden fejl
    @Test
    void shouldReturnSingleRegisteredPriceWithoutErrors() {
        InvoiceLine singleLine = createInvoiceLine(1, 101, "INV-101", LocalDate.of(2026, 10, 5), "19.95");

        when(invoiceLineRepository.findPriceHistoryByProductId(10, null, null))
                .thenReturn(List.of(singleLine));

        PriceHistoryResponse result = priceHistoryService.getPriceHistory(10, null, null, null);

        assertEquals(1, result.priceHistory().size());
        assertEquals(new BigDecimal("19.95"), result.priceHistory().get(0).unitPrice());
        assertEquals(LocalDate.of(2026, 10, 5), result.priceHistory().get(0).invoiceDate());
        assertEquals("GrøntGrossisten ApS", result.priceHistory().get(0).supplierName());
    }

    // Test 4 - Filtrering på tidsperioder (3m, 6m, 1y)
    @Test
    void shouldApplyPeriodFiltersCorrectly() {
        LocalDate expected3m = LocalDate.of(2026, 9, 13);
        LocalDate expected6m = LocalDate.of(2026, 6, 13);
        LocalDate expected1y = LocalDate.of(2025, 12, 13);

        when(invoiceLineRepository.findPriceHistoryByProductId(eq(10), any(), isNull()))
                .thenReturn(List.of());

        priceHistoryService.getPriceHistory(10, "3m", null, null);
        priceHistoryService.getPriceHistory(10, "6m", null, null);
        priceHistoryService.getPriceHistory(10, "1y", null, null);

        verify(invoiceLineRepository).findPriceHistoryByProductId(10, expected3m, null);
        verify(invoiceLineRepository).findPriceHistoryByProductId(10, expected6m, null);
        verify(invoiceLineRepository).findPriceHistoryByProductId(10, expected1y, null);
    }

    // Test 5 - Eksplicit fra- og til-dato videresendes til repository
    @Test
    void shouldFilterByExplicitDateRange() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 6, 30);

        InvoiceLine line = createInvoiceLine(5, 105, "INV-105", LocalDate.of(2026, 3, 15), "25.00");
        when(invoiceLineRepository.findPriceHistoryByProductId(10, from, to))
                .thenReturn(List.of(line));

        PriceHistoryResponse result = priceHistoryService.getPriceHistory(10, null, from, to);

        assertEquals(1, result.priceHistory().size());
        verify(invoiceLineRepository).findPriceHistoryByProductId(10, from, to);
    }

    // Test 6 - Ukendt vare-ID giver 404 Not Found
    @Test
    void shouldThrowNotFoundWhenProductDoesNotExist() {
        when(productRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> priceHistoryService.getPriceHistory(999, "all", null, null)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(invoiceLineRepository);
    }

    // Test 7 - Ugyldig tidsperiode giver 400 Bad Request
    @Test
    void shouldRejectInvalidPeriod() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> priceHistoryService.getPriceHistory(10, "2w", null, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(invoiceLineRepository);
    }

    // Test 8 - Fra-dato efter til-dato giver 400 Bad Request
    @Test
    void shouldRejectFromDateAfterToDate() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 1, 1);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> priceHistoryService.getPriceHistory(10, null, from, to)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(invoiceLineRepository);
    }

    private InvoiceLine createInvoiceLine(
            Integer lineId,
            Integer invoiceId,
            String invoiceNumber,
            LocalDate invoiceDate,
            String unitPrice) {

        Invoice invoice = new Invoice(invoiceId, invoiceDate, supplier, invoiceNumber, "DKK");
        return new InvoiceLine(
                lineId,
                invoice,
                product,
                "kg",
                new BigDecimal(unitPrice),
                new BigDecimal("10")
        );
    }
}
