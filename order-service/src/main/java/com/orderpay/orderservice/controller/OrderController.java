package com.orderpay.orderservice.controller;

import com.orderpay.orderservice.dto.OrderResponse;
import com.orderpay.orderservice.dto.OrderRequest;
import com.orderpay.orderservice.entity.Order;
import com.orderpay.orderservice.enums.OrderStatus;
import com.orderpay.orderservice.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CREATE ORDER
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request) {

        Order savedOrder = orderService.createOrder(request);

        return new ResponseEntity<>(
                mapToResponse(savedOrder),
                HttpStatus.CREATED
        );
    }

    // GET ALL ORDERS
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {

        List<OrderResponse> responses =
                orderService.getAllOrders()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET ORDER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id) {

        Order order = orderService.getOrderById(id);

        return ResponseEntity.ok(mapToResponse(order));
    }

    // GET ORDER BY ORDER NUMBER
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByOrderNumber(
            @PathVariable String orderNumber) {

        Order order =
                orderService.getOrderByOrderNumber(orderNumber);

        return ResponseEntity.ok(mapToResponse(order));
    }

    // GET ORDERS BY CUSTOMER
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(
            @PathVariable Long customerId) {

        List<OrderResponse> responses =
                orderService.getOrdersByCustomer(customerId)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET ORDERS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(
            @PathVariable OrderStatus status) {

        List<OrderResponse> responses =
                orderService.getOrdersByStatus(status)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // UPDATE ORDER STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        Order updatedOrder =
                orderService.updateOrderStatus(id, status);

        return ResponseEntity.ok(mapToResponse(updatedOrder));
    }

    // CANCEL ORDER
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long id) {

        Order cancelledOrder =
                orderService.cancelOrder(id);

        return ResponseEntity.ok(mapToResponse(cancelledOrder));
    }

    // DELETE ORDER
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) {

        orderService.deleteOrder(id);

        return ResponseEntity.noContent().build();
    }

    // ENTITY → RESPONSE DTO
    private OrderResponse mapToResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setCustomerId(order.getCustomerId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        List<com.orderpay.orderservice.dto.OrderItemResponse> itemResponses =
                order.getOrderItems()
                        .stream()
                        .map(item -> {
                            com.orderpay.orderservice.dto.OrderItemResponse itemResponse =
                                    new com.orderpay.orderservice.dto.OrderItemResponse();

                            itemResponse.setId(item.getId());
                            itemResponse.setProductId(item.getProductId());
                            itemResponse.setQuantity(item.getQuantity());
                            itemResponse.setUnitPrice(item.getUnitPrice());
                            itemResponse.setTotalPrice(item.getTotalPrice());

                            return itemResponse;
                        })
                        .collect(Collectors.toList());

        response.setItems(itemResponses);

        return response;
    }
}