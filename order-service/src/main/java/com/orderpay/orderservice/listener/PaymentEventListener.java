package com.orderpay.orderservice.listener;

import com.orderpay.orderservice.entity.Order;
import com.orderpay.orderservice.enums.OrderStatus;
import com.orderpay.orderservice.event.OrderConfirmedEvent;
import com.orderpay.orderservice.event.OrderStatusEventProducer;
import com.orderpay.orderservice.service.OrderService;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentEventListener {

    private final OrderService orderService;
    private final OrderStatusEventProducer orderStatusEventProducer;

    public PaymentEventListener(
            OrderService orderService,
            OrderStatusEventProducer orderStatusEventProducer) {

        this.orderService = orderService;
        this.orderStatusEventProducer = orderStatusEventProducer;
    }

    @KafkaListener(
            topics = "payment-events",
            groupId = "order-group"
    )
    public void handlePaymentEvent(
            ConsumerRecord<String, Object> record) {

        Object payload = record.value();

        System.out.println(
                "Received payment event: " + payload
        );

        if (!(payload instanceof Map<?, ?> event)) {

            System.out.println(
                    "Unexpected payment payload type: "
                            + payload.getClass().getName()
            );

            return;
        }

        Object orderNumberValue =
                event.get("orderNumber");

        if (orderNumberValue == null) {

            System.out.println(
                    "Payment event has no orderNumber"
            );

            return;
        }

        String orderNumber =
                orderNumberValue.toString();

        // =========================
        // PAYMENT SUCCESS
        // =========================

        if (event.containsKey("paymentReference")
                && event.containsKey("transactionReference")) {

            Order order =
                    orderService.getOrderByOrderNumber(
                            orderNumber
                    );

            orderService.updateOrderStatus(
                    order.getId(),
                    OrderStatus.CONFIRMED
            );

            orderStatusEventProducer.publishOrderConfirmed(
                    new OrderConfirmedEvent(
                            orderNumber
                    )
            );

            System.out.println(
                    "ORDER_CONFIRMED published for order: "
                            + orderNumber
            );

            return;
        }

        // =========================
        // PAYMENT FAILED
        // =========================

        if (event.containsKey("paymentReference")
                && event.containsKey("reason")) {

            Order order =
                    orderService.getOrderByOrderNumber(
                            orderNumber
                    );

            orderService.updateOrderStatus(
                    order.getId(),
                    OrderStatus.PAYMENT_FAILED
            );

            System.out.println(
                    "Payment failed for order: "
                            + orderNumber
            );
        }
    }
}