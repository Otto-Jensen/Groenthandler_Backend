package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.ProductRepository;
import com.example.groenthandler_backend.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierOverviewServiceTest {

    private final SupplierRepository suppliers = mock(SupplierRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final InvoiceRepository invoices = mock(InvoiceRepository.class);
    private final SupplierOverviewService service =
            new SupplierOverviewService(suppliers, products, invoices);
    private final Supplier supplier = new Supplier(4, "39839628", "Leziz Food ApS");

    @Test
    void returnsSuppliers() {
        when(suppliers.findAll(Sort.by("name", "id"))).thenReturn(List.of(supplier));

        var result = service.getSuppliers();

        assertEquals(1, result.size());
        assertEquals(4, result.getFirst().id());
        assertEquals("Leziz Food ApS", result.getFirst().name());
        assertEquals("39839628", result.getFirst().cvr());
    }

    @Test
    void returnsEmptySupplierList() {
        when(suppliers.findAll(Sort.by("name", "id"))).thenReturn(List.of());

        assertTrue(service.getSuppliers().isEmpty());
    }

    @Test
    void returnsProductsForSelectedSupplier() {
        when(suppliers.existsById(4)).thenReturn(true);
        when(products.findBySupplier_Id(4)).thenReturn(List.of(
                new Product(10, supplier, "270240", "Takis"),
                new Product(11, supplier, null, "Chips")));

        var result = service.getProducts(4);

        assertEquals(2, result.size());
        assertEquals(10, result.getFirst().id());
        assertEquals("270240", result.getFirst().productNumber());
        assertEquals("Takis", result.getFirst().name());
        assertNull(result.get(1).productNumber());
        verify(products).findBySupplier_Id(4);
    }

    @Test
    void returnsInvoicesForSelectedSupplier() {
        LocalDate date = LocalDate.of(2026, 11, 25);
        when(suppliers.existsById(4)).thenReturn(true);
        when(invoices.findBySupplier_IdOrderByInvoiceDateDesc(4)).thenReturn(List.of(
                new Invoice(14, date, supplier, "16006", "DKK")));

        var result = service.getInvoices(4);

        assertEquals(1, result.size());
        assertEquals(14, result.getFirst().id());
        assertEquals("16006", result.getFirst().invoiceNumber());
        assertEquals(date, result.getFirst().invoiceDate());
    }

    @Test
    void returnsEmptyProductList() {
        when(suppliers.existsById(4)).thenReturn(true);
        when(products.findBySupplier_Id(4)).thenReturn(List.of());

        assertTrue(service.getProducts(4).isEmpty());
    }

    @Test
    void returnsEmptyInvoiceList() {
        when(suppliers.existsById(4)).thenReturn(true);
        when(invoices.findBySupplier_IdOrderByInvoiceDateDesc(4)).thenReturn(List.of());

        assertTrue(service.getInvoices(4).isEmpty());
    }

    @Test
    void rejectsProductsForUnknownSupplier() {
        when(suppliers.existsById(99999)).thenReturn(false);

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.getProducts(99999));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(products);
    }

    @Test
    void rejectsInvoicesForUnknownSupplier() {
        when(suppliers.existsById(99999)).thenReturn(false);

        var exception = assertThrows(ResponseStatusException.class,
                () -> service.getInvoices(99999));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(invoices);
    }
}
