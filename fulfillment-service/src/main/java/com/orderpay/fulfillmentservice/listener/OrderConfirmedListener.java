package com.orderpay.fulfillmentservice.listener;

import com.orderpay.fulfillmentservice.service.ShipmentService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderConfirmedListener {

    private final ShipmentService shipmentService;

    public OrderConfirmedListener(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @KafkaListener(
            topics = "order-confirmed-events",
            groupId = "fulfillment-group"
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

        Object orderNumberValue = event.get("orderNumber");

        if (orderNumberValue == null) {

            System.out.println(
                    "ORDER_CONFIRMED event has no orderNumber"
            );

            return;
        }

        String orderNumber = orderNumberValue.toString();

        System.out.println(
                "Received ORDER_CONFIRMED for order: "
                        + orderNumber
        );

        // Shipment creation will be connected here.
    }
}