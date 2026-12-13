package com.example.groenthandler_backend.controller;
import com.example.groenthandler_backend.dto.InvoiceUpdateRequest;
import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.service.InvoiceUpdateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = {"http://localhost:63342", "http://127.0.0.1:63342"})

public class InvoiceUpdateController {
    private final InvoiceUpdateService service;

    public InvoiceUpdateController(InvoiceUpdateService service) { this.service = service; }

    @PutMapping("/{id}")
    public InvoiceResponse update(@PathVariable Integer id, @RequestBody InvoiceUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Integer id) {

        service.deleteInvoice(id);

        return ResponseEntity.noContent().build();
    }
}
