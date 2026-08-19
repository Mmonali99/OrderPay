package com.orderpay.paymentservice.service;

import com.orderpay.paymentservice.entity.Payment;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Service
public class RedisIdempotencyService {

    private static final String PREFIX =
            "payment:idempotency:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisIdempotencyService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper) {

        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Payment getPayment(String idempotencyKey) {

        try {
            String value = redisTemplate.opsForValue()
                    .get(PREFIX + idempotencyKey);

            if (value == null) {
                return null;
            }

            return objectMapper.readValue(
                    value,
                    Payment.class
            );

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to read payment from Redis",
                    exception
            );
        }
    }

    public void savePayment(
            String idempotencyKey,
            Payment payment) {

        try {
            String value =
                    objectMapper.writeValueAsString(payment);

            redisTemplate.opsForValue().set(
                    PREFIX + idempotencyKey,
                    value,
                    Duration.ofHours(24)
            );

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to save payment to Redis",
                    exception
            );
        }
    }
}