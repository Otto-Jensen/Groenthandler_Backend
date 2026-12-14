package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.InvoiceUpdateRequest;
import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.model.*;
import com.example.groenthandler_backend.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceUpdateServiceTest {

    private InvoiceRepository invoices;
    private InvoiceLineRepository lines;
    private ProductRepository products;
    private InvoiceQueryService query;
    private InvoiceUpdateService service;

    private Invoice invoice;
    private InvoiceLine line;
    private Product product;
    private Supplier supplier;

    @BeforeEach
    void setUp() {

        invoices = mock(InvoiceRepository.class);
        lines = mock(InvoiceLineRepository.class);
        products = mock(ProductRepository.class);
        query = mock(InvoiceQueryService.class);

        service = new InvoiceUpdateService(
                invoices,
                lines,
                new ProductService(products),
                query
        );

        supplier = new Supplier();
        supplier.setName("Testleverandør");

        invoice = new Invoice();
        invoice.setId(1);
        invoice.setInvoiceNumber("9636");
        invoice.setSupplier(supplier);

        product = new Product();
        product.setProductNumber("280511");
        product.setName("Testvare");
        product.setSupplier(supplier);

        line = new InvoiceLine();
        line.setId(1);
        line.setInvoice(invoice);
        line.setProduct(product);
        line.setQuantity(new BigDecimal("1"));
        line.setUnitPrice(new BigDecimal("160.80"));

        when(invoices.findById(1))
                .thenReturn(Optional.of(invoice));

        when(lines.findByInvoice_Id(1))
                .thenReturn(List.of(line));
    }

    // Test 1 - Ændring af indkøbspris
    @Test
    void shouldUpdateUnitPrice() {

        service.update(1, createRequest(
                "280511", "Testvare", "1", "165.00"
        ));

        assertEquals(
                new BigDecimal("165.00"),
                line.getUnitPrice()
        );

        verify(lines).flush();
        verify(query).getInvoiceById(1);
    }

    // Test 2 - Ændring af varenavn
    @Test
    void shouldUpdateProductName() {

        service.update(1, createRequest(
                "280511", "Nyt varenavn", "1", "160.80"
        ));

        assertEquals("Nyt varenavn", product.getName());

        verify(lines).flush();
    }

    // Test 3 - Ændring af varenummer
    @Test
    void shouldUpdateProductNumber() {

        when(products.findByProductNumberAndSupplier(
                "999999", supplier
        )).thenReturn(null);

        when(products.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.update(1, createRequest(
                "999999", "Testvare", "1", "160.80"
        ));

        assertEquals(
                "999999",
                line.getProduct().getProductNumber()
        );

        verify(products).save(any(Product.class));
        verify(lines).flush();
    }

    // Test 4 - Ændring af antal
    @Test
    void shouldUpdateQuantity() {

        service.update(1, createRequest(
                "280511", "Testvare", "3", "160.80"
        ));

        assertEquals(
                new BigDecimal("3"),
                line.getQuantity()
        );

        verify(lines).flush();
    }

    // Test 5 - Negativ pris afvises
    @Test
    void shouldRejectNegativePrice() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, createRequest(
                        "280511", "Testvare", "1", "-100"
                ))
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        assertEquals(
                new BigDecimal("160.80"),
                line.getUnitPrice()
        );

        verify(lines, never()).flush();
    }

    // Test 6 - Ugyldigt antal afvises
    @Test
    void shouldRejectInvalidQuantity() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, createRequest(
                        "280511", "Testvare", "0", "160.80"
                ))
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(lines, never()).flush();
    }

    // Test 7 - Tomt varenavn afvises
    @Test
    void shouldRejectEmptyProductName() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, createRequest(
                        "280511", "", "1", "160.80"
                ))
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(lines, never()).flush();
    }

    // Test 8 - Ugyldig varelinje afvises
    @Test
    void shouldRejectInvalidInvoiceLine() {

        InvoiceUpdateRequest request =
                new InvoiceUpdateRequest(List.of(
                        new InvoiceUpdateRequest.InvoiceLineUpdate(
                                999,
                                "280511",
                                "Testvare",
                                new BigDecimal("1"),
                                new BigDecimal("160.80")
                        )
                ));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, request)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(lines, never()).flush();
    }

    // Test 9 - Gentaget varelinje afvises
    @Test
    void shouldRejectDuplicateInvoiceLine() {

        var change = new InvoiceUpdateRequest.InvoiceLineUpdate(
                1,
                "280511",
                "Testvare",
                new BigDecimal("1"),
                new BigDecimal("160.80")
        );

        InvoiceUpdateRequest request =
                new InvoiceUpdateRequest(List.of(change, change));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, request)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(lines, never()).flush();
    }

    // Test 10 - Fakturaen eksisterer ikke
    @Test
    void shouldRejectUnknownInvoice() {

        when(invoices.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(999, createRequest(
                        "280511", "Testvare", "1", "160.80"
                ))
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    // Test 11 - Tom liste med varelinjer afvises
    @Test
    void shouldRejectEmptyInvoiceLines() {

        InvoiceUpdateRequest request =
                new InvoiceUpdateRequest(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(1, request)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(lines, never()).flush();
    }

    // Hjælpemetode til oprettelse af testdata
    private InvoiceUpdateRequest createRequest(
            String productNumber,
            String productName,
            String quantity,
            String unitPrice
    ) {

        return new InvoiceUpdateRequest(List.of(
                new InvoiceUpdateRequest.InvoiceLineUpdate(
                        1,
                        productNumber,
                        productName,
                        new BigDecimal(quantity),
                        new BigDecimal(unitPrice)
                )
        ));
    }
}