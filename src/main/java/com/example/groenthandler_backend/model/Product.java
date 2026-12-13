package com.example.groenthandler_backend.model;

import jakarta.persistence.*;
import org.springframework.stereotype.Component;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"product_number", "supplier_id"})})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    @Column(name = "product_number")
    private String productNumber;

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    public Product(Integer id, Supplier supplier, String productNumber, String name) {
        this.id = id;
        this.supplier = supplier;
        this.productNumber = productNumber;
        this.name = name;
    }

    public Product() {
    }


    public Integer getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public String getProductNumber() {
        return productNumber;
    }

    public void setProductNumber(String productNumber) {
        this.productNumber = productNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
