package com.orderpay.fulfillmentservice.repository;

import com.orderpay.fulfillmentservice.entity.Shipment;
import com.orderpay.fulfillmentservice.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByOrderId(Long orderId);

    List<Shipment> findByStatus(ShipmentStatus status);

    boolean existsByOrderId(Long orderId);

    boolean existsByTrackingNumber(String trackingNumber);
}