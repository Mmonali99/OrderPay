package com.orderpay.orderservice.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusEventProducer {

    private static final String TOPIC = "order-confirmed-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderStatusEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderConfirmed(
            OrderConfirmedEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.getOrderNumber(),
                event
        );
    }
}