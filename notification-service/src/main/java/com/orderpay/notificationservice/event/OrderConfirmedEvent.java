package com.orderpay.notificationservice.event;

public class OrderConfirmedEvent {

    private String orderNumber;

    public OrderConfirmedEvent() {
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
}