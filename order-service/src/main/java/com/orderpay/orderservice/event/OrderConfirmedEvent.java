package com.orderpay.orderservice.event;

public class OrderConfirmedEvent {

    private String orderNumber;

    public OrderConfirmedEvent() {
    }

    public OrderConfirmedEvent(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
}