package com.orderpay.inventoryservice.event;

import java.math.BigDecimal;

public class InventoryReservedEvent {

    private String orderNumber;

    private BigDecimal amount;

    public InventoryReservedEvent() {
    }

    public InventoryReservedEvent(
            String orderNumber,
            BigDecimal amount) {

        this.orderNumber = orderNumber;
        this.amount = amount;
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