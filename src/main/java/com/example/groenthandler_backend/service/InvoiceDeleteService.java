package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class InvoiceDeleteService {
    private final InvoiceRepository invoices;
    private final InvoiceLineRepository lines;

    public InvoiceDeleteService(InvoiceRepository invoices, InvoiceLineRepository lines) {
        this.invoices = invoices;
        this.lines = lines;
    }

    @Transactional
    public void delete(Integer id) {
        var invoice = invoices.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Fakturaen findes ikke."));
        lines.deleteAll(lines.findByInvoice_Id(id));
        lines.flush();
        invoices.delete(invoice);
        invoices.flush();
    }
}
