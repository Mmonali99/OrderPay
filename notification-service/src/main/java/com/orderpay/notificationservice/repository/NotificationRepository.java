package com.orderpay.notificationservice.repository;

import com.orderpay.notificationservice.entity.Notification;
import com.orderpay.notificationservice.enums.NotificationStatus;
import com.orderpay.notificationservice.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);

    List<Notification> findByOrderNumber(String orderNumber);

    List<Notification> findByType(NotificationType type);

    List<Notification> findByStatus(NotificationStatus status);
}