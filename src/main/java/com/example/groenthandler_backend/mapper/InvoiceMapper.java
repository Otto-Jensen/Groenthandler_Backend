package com.example.groenthandler_backend.mapper;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.Product;
import com.example.groenthandler_backend.model.Supplier;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    public Invoice mapToInvoice(AICallResponse response, Supplier supplier) {

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(response.invoiceNumber());
        invoice.setInvoiceDate(response.invoiceDate());
        invoice.setCurrency(response.currency());
        invoice.setSupplier(supplier);

        return invoice;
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
