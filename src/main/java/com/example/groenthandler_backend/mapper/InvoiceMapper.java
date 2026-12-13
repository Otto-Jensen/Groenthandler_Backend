package com.example.groenthandler_backend.mapper;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {


    public Supplier mapToSupplier(AICallResponse response) {

        Supplier supplier = new Supplier();

        supplier.setName(response.supplierName());
        supplier.setCvr(response.supplierCvr());

        return supplier;
    }

    public Invoice mapToInvoice(AICallResponse response, Supplier supplier) {

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(response.invoiceNumber());
        invoice.setInvoiceDate(response.invoiceDate());
        invoice.setCurrency(response.currency());
        invoice.setSupplier(supplier);

        return invoice;
    }

    public Product mapToProduct(AICallResponse.ExtractedInvoiceLine line, Supplier supplier) {

        Product product = new Product();

        product.setProductNumber(line.productNumber());
        product.setName(line.productName());
        product.setSupplier(supplier);

        return product;
    }

    public InvoiceLine mapToInvoiceLine(
            AICallResponse.ExtractedInvoiceLine line,
            Invoice invoice,
            Product product) {

        InvoiceLine invoiceLine = new InvoiceLine();

        invoiceLine.setQuantity(line.quantity());
        invoiceLine.setUnitPrice(line.unitPrice());
        invoiceLine.setUnit(line.unit());

        invoiceLine.setInvoice(invoice);
        invoiceLine.setProduct(product);

        return invoiceLine;
    }


}
