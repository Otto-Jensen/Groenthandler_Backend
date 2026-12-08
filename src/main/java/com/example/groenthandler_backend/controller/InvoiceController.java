package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = {
        "http://localhost:63342",
        "http://127.0.0.1:63342"
})
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {

        try {
            return ResponseEntity.ok(service.upload(file));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(502)
                    .body(Map.of("message", "Fakturaen kunne ikke behandles. Prøv igen."));
        }
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> tooLarge() {
        return ResponseEntity.status(413)
                .body(Map.of("message", "Filen er for stor."));
    }
}