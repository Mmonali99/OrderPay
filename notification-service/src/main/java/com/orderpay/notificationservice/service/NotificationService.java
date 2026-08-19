package com.orderpay.notificationservice.service;

import com.orderpay.notificationservice.dto.NotificationRequest;
import com.orderpay.notificationservice.entity.Notification;
import com.orderpay.notificationservice.enums.NotificationStatus;
import com.orderpay.notificationservice.exception.NotificationNotFoundException;
import com.orderpay.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {

        this.notificationRepository = notificationRepository;
    }

    // CREATE NOTIFICATION
    public Notification createNotification(
            NotificationRequest request) {

        Notification notification = new Notification();

        notification.setUserId(request.getUserId());
        notification.setOrderNumber(request.getOrderNumber());
        notification.setType(request.getType());
        notification.setMessage(request.getMessage());

        // For now, notification is created as pending.
        notification.setStatus(NotificationStatus.PENDING);

        return notificationRepository.save(notification);
    }

    // GET ALL
    public List<Notification> getAllNotifications() {

        return notificationRepository.findAll();
    }

    // GET BY ID
    public Notification getNotificationById(Long id) {

        return notificationRepository.findById(id)
                .orElseThrow(() ->
                        new NotificationNotFoundException(id));
    }

    // GET BY USER
    public List<Notification> getNotificationsByUser(
            Long userId) {

        return notificationRepository.findByUserId(userId);
    }

    // GET BY ORDER
    public List<Notification> getNotificationsByOrder(
            String orderNumber) {

        return notificationRepository.findByOrderNumber(orderNumber);
    }

    // GET BY TYPE
    public List<Notification> getNotificationsByType(
            com.orderpay.notificationservice.enums.NotificationType type) {

        return notificationRepository.findByType(type);
    }

    // GET BY STATUS
    public List<Notification> getNotificationsByStatus(
            NotificationStatus status) {

        return notificationRepository.findByStatus(status);
    }

    // MARK AS SENT
    public Notification markAsSent(Long id) {

        Notification notification =
                getNotificationById(id);

        notification.setStatus(NotificationStatus.SENT);

        return notificationRepository.save(notification);
    }

    // MARK AS FAILED
    public Notification markAsFailed(Long id) {

        Notification notification =
                getNotificationById(id);

        notification.setStatus(NotificationStatus.FAILED);

        return notificationRepository.save(notification);
    }

    // DELETE
    public void deleteNotification(Long id) {

        Notification notification =
                getNotificationById(id);

        notificationRepository.delete(notification);
    }
}