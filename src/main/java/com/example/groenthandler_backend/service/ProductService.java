package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.mapper.InvoiceMapper;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InvoiceMapper invoiceMapper;

    public ProductService(ProductRepository productRepository, InvoiceMapper invoiceMapper) {
        this.productRepository = productRepository;
        this.invoiceMapper = invoiceMapper;
    }

    public Product findOrCreateProduct(AICallResponse.ExtractedInvoiceLine line, Supplier supplier) {

        Product product;

        String productNumber = line.productNumber();
        String name = line.productName().strip();

        if (productNumber != null && !productNumber.isBlank()) {

            productNumber = productNumber.strip();

            product = productRepository.findByProductNumberAndSupplier(productNumber, supplier);

        } else {

            productNumber = null;

            product = productRepository.findByNameIgnoreCaseAndSupplier(name, supplier);
        }

        if (product != null) {
            return product;
        }

        product = invoiceMapper.mapToProduct(line, supplier);

        product.setProductNumber(productNumber);
        product.setName(name);

        return productRepository.save(product);
    }
}
