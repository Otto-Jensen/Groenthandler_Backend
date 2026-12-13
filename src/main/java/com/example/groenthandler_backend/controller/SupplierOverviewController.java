package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.dto.SupplierOverviewResponse;
import com.example.groenthandler_backend.dto.SupplierOverviewResponse.ProductResponse;
import com.example.groenthandler_backend.dto.SupplierOverviewResponse.InvoiceResponse;
import com.example.groenthandler_backend.service.SupplierOverviewService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = {"http://localhost:63342", "http://127.0.0.1:63342"})
public class SupplierOverviewController {

    private final SupplierOverviewService service;

    public SupplierOverviewController(SupplierOverviewService service) {
        this.service = service;
    }

    @GetMapping
    public List<SupplierOverviewResponse> getSuppliers() {
        return service.getSuppliers();
    }

    @GetMapping("/{id}/products")
    public List<ProductResponse> getProducts(@PathVariable Integer id) {
        return service.getProducts(id);
    }

    @GetMapping("/{id}/invoices")
    public List<InvoiceResponse> getInvoices(@PathVariable Integer id) {
        return service.getInvoices(id);
    }
}
