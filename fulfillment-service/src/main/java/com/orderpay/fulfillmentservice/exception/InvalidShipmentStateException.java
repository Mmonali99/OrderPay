package com.orderpay.fulfillmentservice.exception;

public class InvalidShipmentStateException extends RuntimeException {

    public InvalidShipmentStateException(String message) {
        super(message);
    }
}