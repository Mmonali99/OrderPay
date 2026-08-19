package com.orderpay.inventoryservice.listener;

import com.orderpay.inventoryservice.entity.Inventory;
import com.orderpay.inventoryservice.event.InventoryEventProducer;
import com.orderpay.inventoryservice.event.InventoryReservedEvent;
import com.orderpay.inventoryservice.event.OrderCreatedEvent;
import com.orderpay.inventoryservice.event.OrderItemEvent;
import com.orderpay.inventoryservice.service.InventoryService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final InventoryService inventoryService;
    private final InventoryEventProducer inventoryEventProducer;

    public OrderEventListener(
            InventoryService inventoryService,
            InventoryEventProducer inventoryEventProducer) {

        this.inventoryService = inventoryService;
        this.inventoryEventProducer = inventoryEventProducer;
    }

    @KafkaListener(
            topics = "order-events",
            groupId = "inventory-group"
    )
    public void handleOrderCreated(OrderCreatedEvent event) {

        System.out.println(
                "Received ORDER_CREATED: "
                        + event.getOrderNumber()
        );

        for (OrderItemEvent item : event.getItems()) {

            Inventory inventory =
                    inventoryService.reserveStock(
                            item.getProductId(),
                            item.getQuantity()
                    );

            System.out.println(
                    "Reserved product "
                            + item.getProductId()
                            + ", quantity "
                            + item.getQuantity()
            );
        }

        InventoryReservedEvent reservedEvent =
                new InventoryReservedEvent(
                        event.getOrderNumber(),
                        event.getTotalAmount()
                );

        inventoryEventProducer.publishInventoryReserved(
                reservedEvent
        );

        System.out.println(
                "INVENTORY_RESERVED published for order: "
                        + event.getOrderNumber()
        );
    }
}