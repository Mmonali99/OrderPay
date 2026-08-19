package com.orderpay.paymentservice.event;

import java.math.BigDecimal;

public class PaymentSuccessEvent {

    private String paymentReference;
    private String orderNumber;
    private BigDecimal amount;
    private String transactionReference;

    public PaymentSuccessEvent() {
    }

    public PaymentSuccessEvent(
            String paymentReference,
            String orderNumber,
            BigDecimal amount,
            String transactionReference) {

        this.paymentReference = paymentReference;
        this.orderNumber = orderNumber;
        this.amount = amount;
        this.transactionReference = transactionReference;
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

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}