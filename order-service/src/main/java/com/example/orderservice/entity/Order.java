package com.example.orderservice.entity;

import com.example.orderservice.enums.OrderState;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.io.Serializable;

@Entity
@Table(name = "orders")
public class Order implements Serializable {

    @Id
    private String id;

    private Long customerId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private OrderState status;

    public Order() {}

    public Order(Long customerId, Long productId, Integer quantity, BigDecimal unitPrice) {
        this.id = java.util.UUID.randomUUID().toString();
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        this.status = OrderState.ORDER_CREATED;
    }

    public Order(String id, Long customerId, Long productId, Integer quantity, BigDecimal unitPrice) {
        this.id = id != null ? id : java.util.UUID.randomUUID().toString();
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        this.status = OrderState.ORDER_CREATED;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public OrderState getStatus() { return status; }
    public void setStatus(OrderState status) { this.status = status; }
}
