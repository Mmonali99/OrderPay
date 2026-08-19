package com.orderpay.inventoryservice.exception;

public class OutOfStockException extends RuntimeException {

    public OutOfStockException(Long productId, Integer requestedQuantity) {
        super(
                "Insufficient stock for product id: "
                        + productId
                        + ". Requested: "
                        + requestedQuantity
        );
    }
}