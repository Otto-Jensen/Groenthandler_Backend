package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.mapper.InvoiceMapper;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import com.example.groenthandler_backend.repository.ProductRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class InvoicePersistenceService {

    private final SupplierService supplierService;
    private final ProductService productService;
    private final InvoiceMapper invoiceMapper;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final ProductRepository productRepository;

    public InvoicePersistenceService(
            SupplierService supplierService,
            ProductService productService,
            InvoiceMapper invoiceMapper,
            InvoiceRepository invoiceRepository,
            InvoiceLineRepository invoiceLineRepository,
            ProductRepository productRepository) {

        this.supplierService = supplierService;
        this.productService = productService;
        this.invoiceMapper = invoiceMapper;
        this.invoiceRepository = invoiceRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Invoice saveInvoice(AICallResponse response) {

        Supplier supplier = supplierService.findOrCreateSupplier(response);

        if (invoiceRepository.existsByInvoiceNumberAndSupplier(response.invoiceNumber(), supplier)) {
            throw new IllegalArgumentException("Invoice has already been registered");
        }

        Invoice invoice = invoiceMapper.mapToInvoice(response, supplier);
        invoice = invoiceRepository.save(invoice);

        for (var line : response.invoiceLines()) {

            Product product = productService.findOrCreateProduct(line.productNumber(), line.productName(), supplier);

            InvoiceLine invoiceLine =
                    invoiceMapper.mapToInvoiceLine(line, invoice, product);

            invoiceLineRepository.save(invoiceLine);
        }

        return invoice;
    }
}