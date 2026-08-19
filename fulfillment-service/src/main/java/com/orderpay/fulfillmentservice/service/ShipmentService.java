package com.orderpay.fulfillmentservice.service;

import com.orderpay.fulfillmentservice.dto.ShipmentRequest;
import com.orderpay.fulfillmentservice.entity.Shipment;
import com.orderpay.fulfillmentservice.enums.ShipmentStatus;
import com.orderpay.fulfillmentservice.exception.InvalidShipmentStateException;
import com.orderpay.fulfillmentservice.exception.ShipmentNotFoundException;
import com.orderpay.fulfillmentservice.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    // CREATE SHIPMENT
    public Shipment createShipment(ShipmentRequest request) {

        if (shipmentRepository.existsByOrderId(request.getOrderId())) {
            throw new IllegalArgumentException(
                    "Shipment already exists for order id: "
                            + request.getOrderId()
            );
        }

        Shipment shipment = new Shipment();

        shipment.setOrderId(request.getOrderId());
        shipment.setCarrier(request.getCarrier());
        shipment.setTrackingNumber(generateTrackingNumber());
        shipment.setStatus(request.getStatus());

        if (request.getStatus() == ShipmentStatus.SHIPPED) {
            shipment.setShippedAt(LocalDateTime.now());
        }

        if (request.getStatus() == ShipmentStatus.DELIVERED) {
            shipment.setShippedAt(LocalDateTime.now());
            shipment.setDeliveredAt(LocalDateTime.now());
        }

        return shipmentRepository.save(shipment);
    }

    // GET ALL
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    // GET BY ID
    public Shipment getShipmentById(Long id) {

        return shipmentRepository.findById(id)
                .orElseThrow(() ->
                        new ShipmentNotFoundException(id));
    }

    // GET BY ORDER
    public Shipment getShipmentByOrderId(Long orderId) {

        return shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Shipment not found for order id: "
                                        + orderId
                        ));
    }

    // GET BY TRACKING NUMBER
    public Shipment getShipmentByTrackingNumber(
            String trackingNumber) {

        return shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Shipment not found with tracking number: "
                                        + trackingNumber
                        ));
    }

    // GET BY STATUS
    public List<Shipment> getShipmentsByStatus(
            ShipmentStatus status) {

        return shipmentRepository.findByStatus(status);
    }

    // UPDATE SHIPMENT
    @Transactional
    public Shipment updateShipment(
            Long id,
            ShipmentRequest request) {

        Shipment shipment = getShipmentById(id);

        validateStateTransition(
                shipment.getStatus(),
                request.getStatus()
        );

        shipment.setCarrier(request.getCarrier());
        shipment.setStatus(request.getStatus());

        if (request.getStatus() == ShipmentStatus.SHIPPED
                && shipment.getShippedAt() == null) {

            shipment.setShippedAt(LocalDateTime.now());
        }

        if (request.getStatus() == ShipmentStatus.DELIVERED) {

            if (shipment.getShippedAt() == null) {
                shipment.setShippedAt(LocalDateTime.now());
            }

            shipment.setDeliveredAt(LocalDateTime.now());
        }

        return shipmentRepository.save(shipment);
    }

    // DELETE
    public void deleteShipment(Long id) {

        Shipment shipment = getShipmentById(id);

        shipmentRepository.delete(shipment);
    }

    // STATUS TRANSITION VALIDATION
    private void validateStateTransition(
            ShipmentStatus currentStatus,
            ShipmentStatus newStatus) {

        if (currentStatus == newStatus) {
            return;
        }

        if (currentStatus == ShipmentStatus.PROCESSING
                && newStatus == ShipmentStatus.SHIPPED) {
            return;
        }

        if (currentStatus == ShipmentStatus.SHIPPED
                && newStatus == ShipmentStatus.DELIVERED) {
            return;
        }

        throw new InvalidShipmentStateException(
                "Invalid shipment status transition from "
                        + currentStatus
                        + " to "
                        + newStatus
        );
    }

    private String generateTrackingNumber() {

        return "TRK-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }
}