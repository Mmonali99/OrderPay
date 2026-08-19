package com.orderpay.paymentservice.gateway;

import com.orderpay.paymentservice.dto.PaymentRequest;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class MockPaymentGateway {

    public String processPayment(PaymentRequest request) {

        /*
         * Mock payment logic.
         *
         * For now, all valid payment requests succeed.
         * Later we can simulate failures for testing
         * the compensation flow.
         */

        return "TXN-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}