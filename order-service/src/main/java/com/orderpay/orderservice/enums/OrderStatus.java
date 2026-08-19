package com.orderpay.orderservice.enums;

public enum OrderStatus {

    PENDING,
    INVENTORY_RESERVED,
    PAYMENT_PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    PAYMENT_FAILED,
    OUT_OF_STOCK,
    REFUND_PENDING,
    REFUNDED
}