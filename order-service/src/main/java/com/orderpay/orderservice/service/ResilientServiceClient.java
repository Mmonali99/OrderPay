package com.orderpay.orderservice.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;

import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
public class ResilientServiceClient {

    private final CircuitBreaker orderCircuitBreaker;
    private final Retry orderRetry;

    public ResilientServiceClient(
            CircuitBreaker orderCircuitBreaker,
            Retry orderRetry) {

        this.orderCircuitBreaker = orderCircuitBreaker;
        this.orderRetry = orderRetry;
    }

    public String callExternalService() {

        Supplier<String> operation =
                () -> {

                    /*
                     * Placeholder for an actual
                     * Product/Inventory remote call.
                     *
                     * We will connect this to a real
                     * service call during integration.
                     */
                    return "External service call successful";
                };

        Supplier<String> retryableOperation =
                Retry.decorateSupplier(
                        orderRetry,
                        operation
                );

        Supplier<String> protectedOperation =
                CircuitBreaker.decorateSupplier(
                        orderCircuitBreaker,
                        retryableOperation
                );

        try {

            return protectedOperation.get();

        } catch (Exception exception) {

            return fallback(
                    exception
            );
        }
    }

    private String fallback(
            Exception exception) {

        return "Fallback response: dependent service unavailable";
    }
}