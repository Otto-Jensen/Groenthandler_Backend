package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.model.*;
import com.example.groenthandler_backend.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/groenthandler_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "openai.api.key=test-key"
})
class InvoicePersistenceServiceTest {

    @Autowired
    private InvoicePersistenceService persistenceService;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private InvoiceLineRepository invoiceLineRepository;

    @BeforeEach
    void setUp() {
        invoiceLineRepository.deleteAll();
        invoiceRepository.deleteAll();
        productRepository.deleteAll();
        supplierRepository.deleteAll();
    }

    private AICallResponse createInvoice(String invoiceNumber, String unitPrice) {

        var line = new AICallResponse.ExtractedInvoiceLine(
                "100101",
                "Milk 1L",
                new BigDecimal("50"),
                new BigDecimal(unitPrice),
                "pcs"
        );

        return new AICallResponse(
                "Arla Foods",
                "12345678",
                invoiceNumber,
                LocalDate.of(2026, 12, 1),
                "DKK",
                List.of(line)
        );
    }

    @Test
    void saveNewInvoice() {
        AICallResponse response = createInvoice("INV-001", "8.40");

        Invoice invoice = persistenceService.saveInvoice(response);

        assertNotNull(invoice.getId());

        assertEquals(1, supplierRepository.count());
        assertEquals(1, productRepository.count());
        assertEquals(1, invoiceRepository.count());
        assertEquals(1, invoiceLineRepository.count());

        InvoiceLine savedLine = invoiceLineRepository.findAll().getFirst();

        assertEquals("INV-001", savedLine.getInvoice().getInvoiceNumber());

        assertEquals("100101", savedLine.getProduct().getProductNumber());

        assertEquals("Arla Foods", savedLine.getProduct().getSupplier().getName());

        assertEquals(invoice.getId(), savedLine.getInvoice().getId());

        assertEquals(0, new BigDecimal("8.40").compareTo(savedLine.getUnitPrice()));

        assertEquals(0, new BigDecimal("50").compareTo(savedLine.getQuantity()));

        assertEquals("pcs", savedLine.getUnit());
    }

    @Test
    void reuseExistingSupplier() {

        AICallResponse response1 = createInvoice("INV-001", "8.40");

        AICallResponse response2 = createInvoice("INV-002", "9.20");

        Invoice invoice1 = persistenceService.saveInvoice(response1);

        Invoice invoice2 = persistenceService.saveInvoice(response2);

        assertEquals(1, supplierRepository.count());
        assertEquals(2, invoiceRepository.count());

        assertEquals(invoice1.getSupplier().getId(), invoice2.getSupplier().getId());
    }

    @Test
    void reuseExistingProduct() {

        AICallResponse response1 = createInvoice("INV-001", "8.40");

        AICallResponse response2 = createInvoice("INV-002", "9.20");

        persistenceService.saveInvoice(response1);
        persistenceService.saveInvoice(response2);

        assertEquals(1, productRepository.count());
        assertEquals(2, invoiceLineRepository.count());

        List<InvoiceLine> lines = invoiceLineRepository.findAll();

        assertEquals(lines.get(0).getProduct().getId(), lines.get(1).getProduct().getId()
        );
    }

    @Test
    void preventDuplicateInvoice() {

        AICallResponse response = createInvoice("INV-001", "8.40");

        persistenceService.saveInvoice(response);

        assertThrows(IllegalArgumentException.class, () -> persistenceService.saveInvoice(response));

        assertEquals(1, supplierRepository.count());
        assertEquals(1, productRepository.count());
        assertEquals(1, invoiceRepository.count());
        assertEquals(1, invoiceLineRepository.count());
    }

    @Test
    void preserveHistoricalPrices() {

        AICallResponse response1 = createInvoice("INV-001", "8.40");

        AICallResponse response2 = createInvoice("INV-002", "9.20");

        persistenceService.saveInvoice(response1);
        persistenceService.saveInvoice(response2);

        assertEquals(1, productRepository.count());
        assertEquals(2, invoiceLineRepository.count());

        List<InvoiceLine> lines = invoiceLineRepository.findAll();

        InvoiceLine firstLine = lines.stream().filter(line -> line.getInvoice().getInvoiceNumber().equals("INV-001")).findFirst().orElseThrow();

        InvoiceLine secondLine = lines.stream().filter(line -> line.getInvoice().getInvoiceNumber().equals("INV-002")).findFirst().orElseThrow();

        assertEquals(0, new BigDecimal("8.40").compareTo(firstLine.getUnitPrice()));

        assertEquals(0, new BigDecimal("9.20").compareTo(secondLine.getUnitPrice()));
    }
}
