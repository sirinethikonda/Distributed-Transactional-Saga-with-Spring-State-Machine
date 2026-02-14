package com.example.orderservice.dto;

import com.example.orderservice.enums.OrderState;
import java.math.BigDecimal;

public class OrderResponse {
    private String orderId;
    private OrderState status;
    private BigDecimal amount;
    private String message;

    public OrderResponse(String orderId, OrderState status, BigDecimal amount, String message) {
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.message = message;
    }

    // Getters
    public String getOrderId() { return orderId; }
    public OrderState getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getMessage() { return message; }
}
