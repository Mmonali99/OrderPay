package com.orderpay.notificationservice.listener;

import com.orderpay.notificationservice.dto.NotificationRequest;
import com.orderpay.notificationservice.enums.NotificationType;
import com.orderpay.notificationservice.service.NotificationService;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationEventListener {

    private final NotificationService notificationService;

    public NotificationEventListener(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // =========================================================
    // PAYMENT EVENTS
    // =========================================================

    @KafkaListener(
            topics = "payment-events",
            groupId = "notification-group"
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

        // PAYMENT SUCCESS
        if (event.containsKey("paymentReference")
                && event.containsKey("transactionReference")) {

            NotificationRequest request =
                    new NotificationRequest();

            request.setUserId(0L);
            request.setOrderNumber(orderNumber);
            request.setType(
                    NotificationType.PAYMENT_CONFIRMATION
            );
            request.setMessage(
                    "Payment successful for order "
                            + orderNumber
            );

            notificationService.createNotification(request);

            System.out.println(
                    "Payment success notification created for order: "
                            + orderNumber
            );

            return;
        }

        // PAYMENT FAILED
        if (event.containsKey("paymentReference")
                && event.containsKey("reason")) {

            NotificationRequest request =
                    new NotificationRequest();

            request.setUserId(0L);
            request.setOrderNumber(orderNumber);
            request.setType(
                    NotificationType.PAYMENT_FAILURE
            );
            request.setMessage(
                    "Payment failed for order "
                            + orderNumber
            );

            notificationService.createNotification(request);

            System.out.println(
                    "Payment failure notification created for order: "
                            + orderNumber
            );
        }
    }

    // =========================================================
    // ORDER CONFIRMED
    // =========================================================

    @KafkaListener(
            topics = "order-confirmed-events",
            groupId = "notification-order-group"
    )
    public void handleOrderConfirmed(
            ConsumerRecord<String, Object> record) {

        Object payload = record.value();

        System.out.println(
                "Received ORDER_CONFIRMED event: " + payload
        );

        if (!(payload instanceof Map<?, ?> event)) {

            System.out.println(
                    "Unexpected ORDER_CONFIRMED payload type: "
                            + payload.getClass().getName()
            );

            return;
        }

        Object orderNumberValue =
                event.get("orderNumber");

        if (orderNumberValue == null) {

            System.out.println(
                    "ORDER_CONFIRMED event has no orderNumber"
            );

            return;
        }

        String orderNumber =
                orderNumberValue.toString();

        NotificationRequest request =
                new NotificationRequest();

        request.setUserId(0L);
        request.setOrderNumber(orderNumber);
        request.setType(
                NotificationType.ORDER_CONFIRMATION
        );
        request.setMessage(
                "Order confirmed: "
                        + orderNumber
        );

        notificationService.createNotification(request);

        System.out.println(
                "Order confirmation notification created for order: "
                        + orderNumber
        );
    }
}