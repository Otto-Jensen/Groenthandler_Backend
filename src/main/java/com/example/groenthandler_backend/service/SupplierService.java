package com.example.groenthandler_backend.service;

import com.example.groenthandler_backend.dto.AICallResponse;
import com.example.groenthandler_backend.mapper.InvoiceMapper;
import com.example.groenthandler_backend.model.Supplier;
import com.example.groenthandler_backend.repository.SupplierRepository;
import org.springframework.stereotype.Service;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final InvoiceMapper invoiceMapper;

    public SupplierService(SupplierRepository supplierRepository, InvoiceMapper invoiceMapper){
        this.supplierRepository = supplierRepository;
        this.invoiceMapper = invoiceMapper;
    }

    public Supplier findOrCreateSupplier(AICallResponse response) {

        Supplier supplier;

        String cvr = response.supplierCvr();
        String name = response.supplierName().strip();

        if (cvr != null && !cvr.isBlank()) {
            cvr = cvr.strip();
            supplier = supplierRepository.findByCvr(cvr);
        }
        else {

            cvr = null;
            supplier = supplierRepository.findByNameIgnoreCase(name);
        }

        if (supplier != null) {
            return supplier;
        }

        supplier = invoiceMapper.mapToSupplier(response);

        supplier.setCvr(cvr);
        supplier.setName(name);

        return supplierRepository.save(supplier);
    }
}
