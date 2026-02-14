package com.example.orderservice.enums;

public enum OrderEvent {
    CREATE_ORDER,
    PAYMENT_SUCCESS,
    PAYMENT_FAILED,
    INVENTORY_SUCCESS,
    INVENTORY_FAILED,
    COMPENSATE_PAYMENT,
    COMPLETE_ORDER
}
