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

    public Supplier findOrCreateSupplier(String cvr, String name) {

        name = name.strip();

        if(cvr==null || cvr.isBlank()){
            cvr = null;
        }else{
            cvr=cvr.strip();
        }

        Supplier supplier;

        if(cvr==null){
            supplier = supplierRepository.findByNameIgnoreCase(name);
        }else{
            supplier = supplierRepository.findByCvr(cvr);
        }

        if (supplier != null) {
            return supplier;
        }

        return supplierRepository.save(new Supplier(null, cvr, name)
        );
    }

}
