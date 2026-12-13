package com.example.groenthandler_backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class InvoiceLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private String unit;
    private boolean isNewProduct;

    // skal være many to one, fordi selvom hver invoice line kun har et product, kan et produkt godt være ved mange forskellige invoice lines, fra mange forskellige suppliers.
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    public InvoiceLine(Integer id, Invoice invoice, Product product, String unit, BigDecimal unitPrice, BigDecimal quantity, boolean isNewProduct) {
        this.id = id;
        this.invoice = invoice;
        this.product = product;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.isNewProduct = isNewProduct;
    }

    public InvoiceLine() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public boolean isNewProduct() {
        return isNewProduct;
    }

    public void setNewProduct(boolean newProduct) {
        isNewProduct = newProduct;
    }
}