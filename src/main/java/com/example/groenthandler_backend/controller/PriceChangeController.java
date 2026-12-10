package com.example.groenthandler_backend.controller;

import com.example.groenthandler_backend.dto.PriceChangeDTO;
import com.example.groenthandler_backend.service.PriceChangeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/price-changes")
@CrossOrigin(origins = "*") // Sikrer at din frontend kan kalde API'et uden CORS-fejl
public class PriceChangeController {

    private final PriceChangeService priceChangeService;

    public PriceChangeController(PriceChangeService priceChangeService) {
        this.priceChangeService = priceChangeService;
    }

    @GetMapping
    public ResponseEntity<List<PriceChangeDTO>> getPriceChanges() {
        return ResponseEntity.ok(priceChangeService.getAllPriceChanges());
    }
}