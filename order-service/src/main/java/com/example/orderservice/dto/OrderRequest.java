package com.example.orderservice.dto;

import java.math.BigDecimal;

public class OrderRequest {
    private String id; // Optional: Allow specifying ID for testing
    private Long customerId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // Getters and Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
