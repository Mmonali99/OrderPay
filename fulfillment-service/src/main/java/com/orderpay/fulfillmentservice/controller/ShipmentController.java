package com.orderpay.fulfillmentservice.controller;

import com.orderpay.fulfillmentservice.dto.ShipmentRequest;
import com.orderpay.fulfillmentservice.dto.ShipmentResponse;
import com.orderpay.fulfillmentservice.entity.Shipment;
import com.orderpay.fulfillmentservice.enums.ShipmentStatus;
import com.orderpay.fulfillmentservice.service.ShipmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    // CREATE SHIPMENT
    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(
            @Valid @RequestBody ShipmentRequest request) {

        Shipment savedShipment =
                shipmentService.createShipment(request);

        return new ResponseEntity<>(
                mapToResponse(savedShipment),
                HttpStatus.CREATED
        );
    }

    // GET ALL SHIPMENTS
    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getAllShipments() {

        List<ShipmentResponse> responses =
                shipmentService.getAllShipments()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET SHIPMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ShipmentResponse> getShipmentById(
            @PathVariable Long id) {

        Shipment shipment =
                shipmentService.getShipmentById(id);

        return ResponseEntity.ok(mapToResponse(shipment));
    }

    // GET SHIPMENT BY ORDER ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ShipmentResponse> getShipmentByOrderId(
            @PathVariable Long orderId) {

        Shipment shipment =
                shipmentService.getShipmentByOrderId(orderId);

        return ResponseEntity.ok(mapToResponse(shipment));
    }

    // GET SHIPMENT BY TRACKING NUMBER
    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ShipmentResponse> getShipmentByTrackingNumber(
            @PathVariable String trackingNumber) {

        Shipment shipment =
                shipmentService.getShipmentByTrackingNumber(
                        trackingNumber
                );

        return ResponseEntity.ok(mapToResponse(shipment));
    }

    // GET SHIPMENTS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ShipmentResponse>> getShipmentsByStatus(
            @PathVariable ShipmentStatus status) {

        List<ShipmentResponse> responses =
                shipmentService.getShipmentsByStatus(status)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // UPDATE SHIPMENT
    @PutMapping("/{id}")
    public ResponseEntity<ShipmentResponse> updateShipment(
            @PathVariable Long id,
            @Valid @RequestBody ShipmentRequest request) {

        Shipment updatedShipment =
                shipmentService.updateShipment(id, request);

        return ResponseEntity.ok(
                mapToResponse(updatedShipment)
        );
    }

    // DELETE SHIPMENT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShipment(
            @PathVariable Long id) {

        shipmentService.deleteShipment(id);

        return ResponseEntity.noContent().build();
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {

        ShipmentResponse response = new ShipmentResponse();

        response.setId(shipment.getId());
        response.setOrderId(shipment.getOrderId());
        response.setTrackingNumber(
                shipment.getTrackingNumber()
        );
        response.setCarrier(
                shipment.getCarrier()
        );
        response.setStatus(
                shipment.getStatus()
        );
        response.setShippedAt(
                shipment.getShippedAt()
        );
        response.setDeliveredAt(
                shipment.getDeliveredAt()
        );

        return response;
    }
}