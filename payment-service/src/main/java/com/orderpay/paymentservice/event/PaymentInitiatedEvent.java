package com.orderpay.paymentservice.event;

import java.math.BigDecimal;

public class PaymentInitiatedEvent {

    private String paymentReference;
    private String orderNumber;
    private BigDecimal amount;

    public PaymentInitiatedEvent() {
    }

    public PaymentInitiatedEvent(
            String paymentReference,
            String orderNumber,
            BigDecimal amount) {

        this.paymentReference = paymentReference;
        this.orderNumber = orderNumber;
        this.amount = amount;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}