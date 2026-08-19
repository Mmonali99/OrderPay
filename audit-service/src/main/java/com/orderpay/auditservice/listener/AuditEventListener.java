package com.orderpay.auditservice.listener;

import com.orderpay.auditservice.dto.AuditLogRequest;
import com.orderpay.auditservice.service.AuditLogService;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AuditEventListener {

    private final AuditLogService auditLogService;

    public AuditEventListener(
            AuditLogService auditLogService) {

        this.auditLogService = auditLogService;
    }

    // =========================================================
    // PAYMENT SUCCESS
    // =========================================================

    @KafkaListener(
            topics = "payment-events",
            groupId = "audit-group"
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

            AuditLogRequest request =
                    new AuditLogRequest();

            request.setOrderId(0L);
            request.setOldStatus("PAYMENT_PENDING");
            request.setNewStatus("PAYMENT_SUCCESS");
            request.setAction("PAYMENT_SUCCESS");
            request.setPerformedBy(0L);

            auditLogService.createAuditLog(request);

            System.out.println(
                    "Audit saved for payment success: "
                            + orderNumber
            );
        }
    }

    // =========================================================
    // ORDER CONFIRMED
    // =========================================================

    @KafkaListener(
            topics = "order-confirmed-events",
            groupId = "audit-order-group"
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

        AuditLogRequest request =
                new AuditLogRequest();

        request.setOrderId(0L);
        request.setOldStatus("PAYMENT_PENDING");
        request.setNewStatus("CONFIRMED");
        request.setAction("ORDER_CONFIRMED");
        request.setPerformedBy(0L);

        auditLogService.createAuditLog(request);

        System.out.println(
                "Audit saved for order confirmation: "
                        + orderNumber
        );
    }
}