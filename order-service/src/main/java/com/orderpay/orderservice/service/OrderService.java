package com.orderpay.orderservice.service;

import com.orderpay.orderservice.dto.OrderItemRequest;
import com.orderpay.orderservice.dto.OrderRequest;
import com.orderpay.orderservice.entity.Order;
import com.orderpay.orderservice.entity.OrderItem;
import com.orderpay.orderservice.enums.OrderStatus;
import com.orderpay.orderservice.event.OrderCreatedEvent;
import com.orderpay.orderservice.event.OrderEventProducer;
import com.orderpay.orderservice.event.OrderItemEvent;
import com.orderpay.orderservice.exception.InvalidOrderStateException;
import com.orderpay.orderservice.exception.OrderNotFoundException;
import com.orderpay.orderservice.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    public OrderService(
            OrderRepository orderRepository,
            OrderEventProducer orderEventProducer) {

        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    // =========================================================
    // CREATE ORDER
    // =========================================================

    @Transactional
    public Order createOrder(OrderRequest request) {

        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setCustomerId(request.getCustomerId());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            OrderItem item = new OrderItem();

            item.setProductId(itemRequest.getProductId());
            item.setQuantity(itemRequest.getQuantity());

            /*
             * Product price will later be obtained from Product Service.
             *
             * For now, keep the value as zero.
             */
            item.setUnitPrice(BigDecimal.ZERO);
            item.setTotalPrice(BigDecimal.ZERO);

            order.addOrderItem(item);

            totalAmount = totalAmount.add(item.getTotalPrice());
        }

        order.setTotalAmount(totalAmount);

        // Save order first
        Order savedOrder = orderRepository.save(order);

        /*
         * Convert order items into event objects.
         * Inventory Service needs productId and quantity.
         */
        List<OrderItemEvent> items = savedOrder.getOrderItems()
                .stream()
                .map(item -> new OrderItemEvent(
                        item.getProductId(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        // Create ORDER_CREATED event
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getOrderNumber(),
                savedOrder.getCustomerId(),
                savedOrder.getTotalAmount(),
                items
        );

        // Publish ORDER_CREATED to Kafka
        orderEventProducer.publishOrderCreated(event);

        return savedOrder;
    }

    // =========================================================
    // GET ALL ORDERS
    // =========================================================

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // =========================================================
    // GET ORDER BY ID
    // =========================================================

    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException(id));
    }

    // =========================================================
    // GET ORDER BY ORDER NUMBER
    // =========================================================

    public Order getOrderByOrderNumber(String orderNumber) {

        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found with order number: "
                                        + orderNumber
                        ));
    }

    // =========================================================
    // GET ORDERS BY CUSTOMER
    // =========================================================

    public List<Order> getOrdersByCustomer(Long customerId) {

        return orderRepository.findByCustomerId(customerId);
    }

    // =========================================================
    // GET ORDERS BY STATUS
    // =========================================================

    public List<Order> getOrdersByStatus(OrderStatus status) {

        return orderRepository.findByStatus(status);
    }

    // =========================================================
    // UPDATE ORDER STATUS
    // =========================================================

    @Transactional
    public Order updateOrderStatus(
            Long id,
            OrderStatus newStatus) {

        Order order = getOrderById(id);

        validateStatusTransition(
                order.getStatus(),
                newStatus
        );

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }

    // =========================================================
    // CANCEL ORDER
    // =========================================================

    @Transactional
    public Order cancelOrder(Long id) {

        Order order = getOrderById(id);

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException(
                    "Delivered order cannot be cancelled"
            );
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(
                    "Order is already cancelled"
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

    // =========================================================
    // DELETE ORDER
    // =========================================================

    public void deleteOrder(Long id) {

        Order order = getOrderById(id);

        orderRepository.delete(order);
    }

    // =========================================================
    // ORDER NUMBER GENERATION
    // =========================================================

    private String generateOrderNumber() {

        return "ORD-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }

    // =========================================================
    // STATUS TRANSITION VALIDATION
    // =========================================================

    private void validateStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        // Same status = no transition required
        if (currentStatus == newStatus) {
            return;
        }

        // -----------------------------------------------------
        // PENDING
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.PENDING) {

            if (newStatus == OrderStatus.INVENTORY_RESERVED ||
                    newStatus == OrderStatus.CONFIRMED ||
                    newStatus == OrderStatus.OUT_OF_STOCK ||
                    newStatus == OrderStatus.CANCELLED) {

                return;
            }
        }

        // -----------------------------------------------------
        // INVENTORY_RESERVED
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.INVENTORY_RESERVED) {

            if (newStatus == OrderStatus.PAYMENT_PENDING ||
                    newStatus == OrderStatus.PAYMENT_FAILED ||
                    newStatus == OrderStatus.CONFIRMED ||
                    newStatus == OrderStatus.CANCELLED) {

                return;
            }
        }

        // -----------------------------------------------------
        // PAYMENT_PENDING
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.PAYMENT_PENDING) {

            if (newStatus == OrderStatus.CONFIRMED ||
                    newStatus == OrderStatus.PAYMENT_FAILED ||
                    newStatus == OrderStatus.CANCELLED) {

                return;
            }
        }

        // -----------------------------------------------------
        // CONFIRMED
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.CONFIRMED) {

            if (newStatus == OrderStatus.PROCESSING ||
                    newStatus == OrderStatus.CANCELLED) {

                return;
            }
        }

        // -----------------------------------------------------
        // PROCESSING
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.PROCESSING) {

            if (newStatus == OrderStatus.SHIPPED) {
                return;
            }
        }

        // -----------------------------------------------------
        // SHIPPED
        // -----------------------------------------------------
        if (currentStatus == OrderStatus.SHIPPED) {

            if (newStatus == OrderStatus.DELIVERED) {
                return;
            }
        }

        // -----------------------------------------------------
        // INVALID TRANSITION
        // -----------------------------------------------------

        throw new InvalidOrderStateException(
                "Invalid order status transition from "
                        + currentStatus
                        + " to "
                        + newStatus
        );
    }
}