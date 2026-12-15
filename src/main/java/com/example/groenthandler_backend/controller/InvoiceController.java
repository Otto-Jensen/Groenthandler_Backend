package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.dto.InvoiceUpdateRequest;
import com.example.groenthandler_backend.service.InvoiceImportService;
import com.example.groenthandler_backend.service.InvoiceService;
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

    private final InvoiceService invoiceService;
    private final InvoiceImportService invoiceImportService;

    public InvoiceController(
            InvoiceService invoiceService,
            InvoiceImportService invoiceImportService) {

        this.invoiceService = invoiceService;
        this.invoiceImportService = invoiceImportService;
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {

        try {
            return ResponseEntity.ok(invoiceImportService.upload(file));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.status(502).body(Map.of("message", "Fakturaen kunne ikke behandles. Prøv igen."));
        }
    }

    @GetMapping
    public List<InvoiceResponse.InvoiceSummary> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    @GetMapping("/{id}")
    public InvoiceResponse getInvoiceById(@PathVariable Integer id) {

        return invoiceService.getInvoiceById(id);
    }

    @PutMapping("/{id}")
    public InvoiceResponse update(@PathVariable Integer id, @RequestBody InvoiceUpdateRequest request) {

        return invoiceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Integer id) {

        invoiceService.deleteInvoice(id);

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> tooLarge() {

        return ResponseEntity.status(413).body(Map.of("message", "Filen er for stor."));
    }
}