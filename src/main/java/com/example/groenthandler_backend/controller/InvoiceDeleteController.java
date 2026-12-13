package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.service.InvoiceDeleteService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = {"http://localhost:63342", "http://127.0.0.1:63342"})
public class InvoiceDeleteController {
    private final InvoiceDeleteService service;

    public InvoiceDeleteController(InvoiceDeleteService service) {
        this.service = service;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
