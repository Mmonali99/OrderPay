package com.orderpay.paymentservice.event;

import java.math.BigDecimal;

public class PaymentFailedEvent {

    private String paymentReference;
    private String orderNumber;
    private BigDecimal amount;
    private String reason;

    public PaymentFailedEvent() {
    }

    public PaymentFailedEvent(
            String paymentReference,
            String orderNumber,
            BigDecimal amount,
            String reason) {

        this.paymentReference = paymentReference;
        this.orderNumber = orderNumber;
        this.amount = amount;
        this.reason = reason;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}