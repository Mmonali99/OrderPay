package com.orderpay.orderservice.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceConfig {

    @Bean
    public CircuitBreaker orderCircuitBreaker() {

        CircuitBreakerConfig config =
                CircuitBreakerConfig.custom()
                        .failureRateThreshold(50)
                        .slowCallRateThreshold(50)
                        .slowCallDurationThreshold(
                                Duration.ofSeconds(3)
                        )
                        .waitDurationInOpenState(
                                Duration.ofSeconds(10)
                        )
                        .permittedNumberOfCallsInHalfOpenState(2)
                        .slidingWindowSize(10)
                        .minimumNumberOfCalls(5)
                        .build();

        return CircuitBreaker.of(
                "orderService",
                config
        );
    }

    @Bean
    public Retry orderRetry() {

        RetryConfig config =
                RetryConfig.custom()
                        .maxAttempts(3)
                        .waitDuration(
                                Duration.ofMillis(500)
                        )
                        .retryExceptions(
                                RuntimeException.class
                        )
                        .build();

        return Retry.of(
                "orderService",
                config
        );
    }
}