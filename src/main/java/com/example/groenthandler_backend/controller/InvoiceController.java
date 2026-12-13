package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.service.InvoiceService;
import com.example.groenthandler_backend.service.InvoiceQueryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = {
        "http://localhost:63342",
        "http://127.0.0.1:63342"
})
public class InvoiceController {

    private final InvoiceService service;

    // US7
    private final InvoiceQueryService invoiceQueryService;

    // OPDATERET CONSTRUCTOR
    public InvoiceController(
            InvoiceService service,
            InvoiceQueryService invoiceQueryService) {

        this.service = service;
        this.invoiceQueryService = invoiceQueryService;
    }

    // US1 - Upload af faktura
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {

        try {
            return ResponseEntity.ok(service.upload(file));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", "Fakturaen kunne ikke gemmes: konflikt med eksisterende data."));
        } catch (Exception e) {
            return ResponseEntity.status(502)
                    .body(Map.of("message", "Fakturaen kunne ikke behandles. Prøv igen."));
        }
    }

    //  Henter alle gemte fakturaer
    @GetMapping
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceQueryService.getAllInvoices();
    }

    // Henter en bestemt faktura
    @GetMapping("/{id}")
    public InvoiceResponse getInvoiceById(@PathVariable Integer id) {
        return invoiceQueryService.getInvoiceById(id);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> tooLarge() {
        return ResponseEntity.status(413)
                .body(Map.of("message", "Filen er for stor."));
    }
}