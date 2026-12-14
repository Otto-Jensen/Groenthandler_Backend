package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.InvoiceResponse;
import com.example.groenthandler_backend.model.Invoice;
import com.example.groenthandler_backend.model.InvoiceLine;
import com.example.groenthandler_backend.model.PriceComparison;
import com.example.groenthandler_backend.repository.InvoiceRepository;
import com.example.groenthandler_backend.repository.InvoiceLineRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InvoiceQueryService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final PriceChangeService priceChangeService;

    public InvoiceQueryService(
            InvoiceRepository invoiceRepository,
            InvoiceLineRepository invoiceLineRepository,
            PriceChangeService priceChangeService){

        this.invoiceRepository = invoiceRepository;
        this.invoiceLineRepository = invoiceLineRepository;
        this.priceChangeService = priceChangeService;
    }

    // Henter alle fakturaer med nyeste fakturadato først
    public List<InvoiceResponse> getAllInvoices() {

        return invoiceRepository.findAll(
                        Sort.by(Sort.Direction.DESC, "invoiceDate", "id"))
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Henter en bestemt faktura
    public InvoiceResponse getInvoiceById(Integer id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fakturaen blev ikke fundet."
                ));

        return mapToResponse(invoice);
    }

    // Omdanner Invoice til DTO
    private InvoiceResponse mapToResponse(Invoice invoice) {

        List<InvoiceResponse.InvoiceLineResponse> lines =
                invoiceLineRepository.findByInvoice_Id(invoice.getId())
                        .stream()
                        .map(this::mapInvoiceLine)
                        .toList();

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getSupplier().getName(),
                invoice.getInvoiceDate(),
                lines
        );
    }

    // Omdanner en varelinje til DTO
    private InvoiceResponse.InvoiceLineResponse mapInvoiceLine(InvoiceLine line) {

        PriceComparison comparison =
                priceChangeService.compareInvoiceLine(line);

        return new InvoiceResponse.InvoiceLineResponse(
                line.getId(),
                line.getProduct().getId(),
                line.getProduct().getProductNumber(),
                line.getProduct().getName(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getUnit(),
                comparison.previousPrice(),
                comparison.difference(),
                comparison.status(),
                comparison.percentage()
        );
    }
}
