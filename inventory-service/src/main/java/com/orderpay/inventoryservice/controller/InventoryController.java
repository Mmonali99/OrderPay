package com.orderpay.inventoryservice.controller;

import com.orderpay.inventoryservice.dto.InventoryRequest;
import com.orderpay.inventoryservice.dto.InventoryResponse;
import com.orderpay.inventoryservice.entity.Inventory;
import com.orderpay.inventoryservice.service.InventoryService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(
            @Valid @RequestBody InventoryRequest request) {

        Inventory savedInventory =
                inventoryService.createInventory(request);

        return new ResponseEntity<>(
                mapToResponse(savedInventory),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {

        List<InventoryResponse> responses =
                inventoryService.getAllInventory()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponse> getInventoryById(
            @PathVariable Long id) {

        Inventory inventory =
                inventoryService.getInventoryById(id);

        return ResponseEntity.ok(mapToResponse(inventory));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(
            @PathVariable Long productId) {

        Inventory inventory =
                inventoryService.getInventoryByProductId(productId);

        return ResponseEntity.ok(mapToResponse(inventory));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryResponse> updateInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {

        Inventory updatedInventory =
                inventoryService.updateInventory(id, request);

        return ResponseEntity.ok(mapToResponse(updatedInventory));
    }

    @PostMapping("/reserve/{productId}")
    public ResponseEntity<InventoryResponse> reserveStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        Inventory inventory =
                inventoryService.reserveStock(productId, quantity);

        return ResponseEntity.ok(mapToResponse(inventory));
    }

    @PostMapping("/release/{productId}")
    public ResponseEntity<InventoryResponse> releaseStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        Inventory inventory =
                inventoryService.releaseStock(productId, quantity);

        return ResponseEntity.ok(mapToResponse(inventory));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(
            @PathVariable Long id) {

        inventoryService.deleteInventory(id);

        return ResponseEntity.noContent().build();
    }

    private InventoryResponse mapToResponse(
            Inventory inventory) {

        InventoryResponse response = new InventoryResponse();

        response.setId(inventory.getId());
        response.setProductId(inventory.getProductId());
        response.setAvailableQuantity(
                inventory.getAvailableQuantity()
        );
        response.setReservedQuantity(
                inventory.getReservedQuantity()
        );
        response.setVersion(
                inventory.getVersion()
        );

        return response;
    }
}