package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.SupplierOverviewResponse;
import com.example.groenthandler_backend.dto.SupplierOverviewResponse.ProductResponse;
import com.example.groenthandler_backend.dto.SupplierOverviewResponse.InvoiceResponse;
import com.example.groenthandler_backend.repository.SupplierRepository;
import com.example.groenthandler_backend.repository.ProductRepository;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupplierOverviewService {

    private final SupplierRepository suppliers;
    private final ProductRepository products;
    private final InvoiceRepository invoices;

    public SupplierOverviewService(SupplierRepository suppliers,
                                   ProductRepository products,
                                   InvoiceRepository invoices) {
        this.suppliers = suppliers;
        this.products = products;
        this.invoices = invoices;
    }

    public List<SupplierOverviewResponse> getSuppliers() {
        return suppliers.findAll(Sort.by("name", "id")).stream()
                .map(supplier -> new SupplierOverviewResponse(
                        supplier.getId(), supplier.getName(), supplier.getCvr()))
                .toList();
    }

    public List<ProductResponse> getProducts(Integer supplierId) {
        requireSupplier(supplierId);
        return products.findBySupplier_Id(supplierId).stream()
                .map(product -> new ProductResponse(
                        product.getId(), product.getProductNumber(), product.getName()))
                .toList();
    }

    public List<InvoiceResponse> getInvoices(Integer supplierId) {
        requireSupplier(supplierId);
        return invoices.findBySupplier_IdOrderByInvoiceDateDesc(supplierId).stream()
                .map(invoice -> new InvoiceResponse(
                        invoice.getId(), invoice.getInvoiceNumber(), invoice.getInvoiceDate()))
                .toList();
    }

    private void requireSupplier(Integer supplierId) {
        if (!suppliers.existsById(supplierId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Leverandøren findes ikke.");
        }
    }
}
