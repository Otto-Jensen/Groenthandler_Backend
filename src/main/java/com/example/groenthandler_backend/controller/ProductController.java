package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.dto.PriceHistoryResponse;
import com.example.groenthandler_backend.service.PriceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final PriceService priceService;

    public ProductController(PriceService priceHistoryService) {
        this.priceService = priceHistoryService;
    }

    @GetMapping("/{productId}/price-history")
    public ResponseEntity<PriceHistoryResponse> getPriceHistory(
            @PathVariable Integer productId,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(priceService.getPriceHistory(productId, period, from, to));
    }
}
