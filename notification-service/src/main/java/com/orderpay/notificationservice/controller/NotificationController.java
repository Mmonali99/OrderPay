package com.orderpay.notificationservice.controller;

import com.orderpay.notificationservice.dto.NotificationRequest;
import com.orderpay.notificationservice.dto.NotificationResponse;
import com.orderpay.notificationservice.entity.Notification;
import com.orderpay.notificationservice.enums.NotificationStatus;
import com.orderpay.notificationservice.enums.NotificationType;
import com.orderpay.notificationservice.service.NotificationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // CREATE NOTIFICATION
    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @Valid @RequestBody NotificationRequest request) {

        Notification savedNotification =
                notificationService.createNotification(request);

        return new ResponseEntity<>(
                mapToResponse(savedNotification),
                HttpStatus.CREATED
        );
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {

        List<NotificationResponse> responses =
                notificationService.getAllNotifications()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(
            @PathVariable Long id) {

        Notification notification =
                notificationService.getNotificationById(id);

        return ResponseEntity.ok(mapToResponse(notification));
    }

    // GET BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUser(
            @PathVariable Long userId) {

        List<NotificationResponse> responses =
                notificationService.getNotificationsByUser(userId)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY ORDER
    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByOrder(
            @PathVariable String orderNumber) {

        List<NotificationResponse> responses =
                notificationService.getNotificationsByOrder(orderNumber)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY TYPE
    @GetMapping("/type/{type}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByType(
            @PathVariable NotificationType type) {

        List<NotificationResponse> responses =
                notificationService.getNotificationsByType(type)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByStatus(
            @PathVariable NotificationStatus status) {

        List<NotificationResponse> responses =
                notificationService.getNotificationsByStatus(status)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // MARK AS SENT
    @PatchMapping("/{id}/sent")
    public ResponseEntity<NotificationResponse> markAsSent(
            @PathVariable Long id) {

        Notification notification =
                notificationService.markAsSent(id);

        return ResponseEntity.ok(mapToResponse(notification));
    }

    // MARK AS FAILED
    @PatchMapping("/{id}/failed")
    public ResponseEntity<NotificationResponse> markAsFailed(
            @PathVariable Long id) {

        Notification notification =
                notificationService.markAsFailed(id);

        return ResponseEntity.ok(mapToResponse(notification));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long id) {

        notificationService.deleteNotification(id);

        return ResponseEntity.noContent().build();
    }

    private NotificationResponse mapToResponse(
            Notification notification) {

        NotificationResponse response =
                new NotificationResponse();

        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setOrderNumber(notification.getOrderNumber());
        response.setType(notification.getType());
        response.setMessage(notification.getMessage());
        response.setStatus(notification.getStatus());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }
}