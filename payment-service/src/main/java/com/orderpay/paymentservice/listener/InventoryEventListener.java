package com.orderpay.paymentservice.listener;

import com.orderpay.paymentservice.dto.PaymentRequest;
import com.orderpay.paymentservice.entity.Payment;
import com.orderpay.paymentservice.enums.PaymentMethod;
import com.orderpay.paymentservice.event.InventoryReservedEvent;
import com.orderpay.paymentservice.event.PaymentEventProducer;
import com.orderpay.paymentservice.event.PaymentFailedEvent;
import com.orderpay.paymentservice.event.PaymentSuccessEvent;
import com.orderpay.paymentservice.service.PaymentService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InventoryEventListener {

    private final PaymentService paymentService;
    private final PaymentEventProducer paymentEventProducer;

    public InventoryEventListener(
            PaymentService paymentService,
            PaymentEventProducer paymentEventProducer) {

        this.paymentService = paymentService;
        this.paymentEventProducer = paymentEventProducer;
    }

    @KafkaListener(
            topics = "inventory-events",
            groupId = "payment-group"
    )
    public void handleInventoryReserved(
            InventoryReservedEvent event) {

        System.out.println(
                "Received INVENTORY_RESERVED for order: "
                        + event.getOrderNumber()
        );

        PaymentRequest request = new PaymentRequest();

        request.setOrderNumber(event.getOrderNumber());
        request.setAmount(event.getAmount());
        request.setPaymentMethod(PaymentMethod.UPI);

        request.setIdempotencyKey(
                "KAFKA-" +
                        event.getOrderNumber() +
                        "-" +
                        UUID.randomUUID()
        );

        try {

            Payment payment =
                    paymentService.processPayment(request);

            PaymentSuccessEvent successEvent =
                    new PaymentSuccessEvent(
                            payment.getPaymentReference(),
                            payment.getOrderNumber(),
                            payment.getAmount(),
                            payment.getTransactionReference()
                    );

            paymentEventProducer.publishPaymentSuccess(
                    successEvent
            );

            System.out.println(
                    "PAYMENT_SUCCESS published for order: "
                            + event.getOrderNumber()
            );

        } catch (Exception exception) {

            PaymentFailedEvent failedEvent =
                    new PaymentFailedEvent(
                            null,
                            event.getOrderNumber(),
                            event.getAmount(),
                            exception.getMessage()
                    );

            paymentEventProducer.publishPaymentFailed(
                    failedEvent
            );

            System.out.println(
                    "PAYMENT_FAILED published for order: "
                            + event.getOrderNumber()
            );
        }
    }
}