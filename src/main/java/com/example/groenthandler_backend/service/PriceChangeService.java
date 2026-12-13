package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.PriceChangeDTO;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import com.example.groenthandler_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriceChangeService {

    private final ProductRepository productRepository;
    private final InvoiceLineRepository invoiceLineRepository;

    public PriceChangeService(ProductRepository productRepository, InvoiceLineRepository invoiceLineRepository) {
        this.productRepository = productRepository;
        this.invoiceLineRepository = invoiceLineRepository;
    }

    public List<PriceChangeDTO> getAllPriceChanges() {
        List<Product> products = productRepository.findAll();
        List<PriceChangeDTO> priceChanges = new ArrayList<>();

        for (Product product : products) {
            List<InvoiceLine> latestLines = invoiceLineRepository
                    .findTop2ByProductOrderByInvoiceInvoiceDateDescIdDesc(product);

            // Hvis varen aldrig har været på en faktura, springer vi den over
            if (latestLines.isEmpty()) {
                continue;
            }

            InvoiceLine newestLine = latestLines.get(0);
            BigDecimal newPrice = newestLine.getUnitPrice();

            // Hvis varen kun er købt 1 gang endnu, findes der ingen gammel pris at sammenligne med
            if (latestLines.size() < 2) {
                priceChanges.add(new PriceChangeDTO(
                        product.getId(),
                        product.getName(),
                        product.getSupplier().getName(),
                        null,
                        newPrice,
                        BigDecimal.ZERO,
                        newestLine.getInvoice().getInvoiceDate(),
                        "NEW"
                ));
                continue;
            }

            // Vi har mindst 2 køb -> sammenlign nyeste pris med forrige pris
            InvoiceLine previousLine = latestLines.get(1);
            BigDecimal oldPrice = previousLine.getUnitPrice();
            BigDecimal difference = newPrice.subtract(oldPrice);

            String status;
            int comparison = newPrice.compareTo(oldPrice);

            if (comparison > 0) {
                status = "INCREASE";  // Task 6.3: Prisstigning
            } else if (comparison < 0) {
                status = "DECREASE";  // Task 6.4: Prisfald
            } else {
                status = "UNCHANGED"; // Task 6.5: Uændret pris
            }

            priceChanges.add(new PriceChangeDTO(
                    product.getId(),
                    product.getName(),
                    product.getSupplier().getName(),
                    oldPrice,
                    newPrice,
                    difference,
                    newestLine.getInvoice().getInvoiceDate(),
                    status
            ));
        }

        return priceChanges;
    }

    public PriceChangeDTO compareInvoiceLine(InvoiceLine currentLine) {

        Product product = currentLine.getProduct();

        InvoiceLine previousLine = invoiceLineRepository.findPreviousPurchase(product, currentLine.getInvoice().getInvoiceDate());

        BigDecimal newPrice = currentLine.getUnitPrice();
        BigDecimal oldPrice = null;
        BigDecimal difference = null;

        String status = "NEW";

        if (previousLine != null) {

            oldPrice = previousLine.getUnitPrice();
            difference = newPrice.subtract(oldPrice);

            int comparison = newPrice.compareTo(oldPrice);

            if (comparison > 0) {
                status = "INCREASE";
            } else if (comparison < 0) {
                status = "DECREASE";
            } else {
                status = "UNCHANGED";
            }
        }

        return new PriceChangeDTO(
                product.getId(),
                product.getName(),
                product.getSupplier().getName(),
                oldPrice,
                newPrice,
                difference,
                currentLine.getInvoice().getInvoiceDate(),
                status
        );
    }
}