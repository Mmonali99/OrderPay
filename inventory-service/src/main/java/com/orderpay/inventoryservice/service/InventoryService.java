package com.orderpay.inventoryservice.service;

import com.orderpay.inventoryservice.dto.InventoryRequest;
import com.orderpay.inventoryservice.entity.Inventory;
import com.orderpay.inventoryservice.exception.InventoryNotFoundException;
import com.orderpay.inventoryservice.exception.OutOfStockException;
import com.orderpay.inventoryservice.repository.InventoryRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // CREATE
    public Inventory createInventory(InventoryRequest request) {

        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product id: "
                            + request.getProductId()
            );
        }

        Inventory inventory = new Inventory();

        inventory.setProductId(request.getProductId());
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setReservedQuantity(request.getReservedQuantity());

        return inventoryRepository.save(inventory);
    }

    // GET ALL
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // GET BY ID
    public Inventory getInventoryById(Long id) {

        return inventoryRepository.findById(id)
                .orElseThrow(() ->
                        new InventoryNotFoundException(id));
    }

    // GET BY PRODUCT
    public Inventory getInventoryByProductId(Long productId) {

        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() ->
                        new InventoryNotFoundException(productId));
    }

    // UPDATE INVENTORY
    public Inventory updateInventory(
            Long id,
            InventoryRequest request) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() ->
                        new InventoryNotFoundException(id));

        inventory.setProductId(request.getProductId());
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setReservedQuantity(request.getReservedQuantity());

        return inventoryRepository.save(inventory);
    }

    // RESERVE STOCK
    public Inventory reserveStock(
            Long productId,
            Integer quantity) {

        Inventory inventory = getInventoryByProductId(productId);

        if (inventory.getAvailableQuantity() < quantity) {
            throw new OutOfStockException(productId, quantity);
        }

        inventory.setAvailableQuantity(
                inventory.getAvailableQuantity() - quantity
        );

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() + quantity
        );

        try {
            return inventoryRepository.save(inventory);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new IllegalStateException(
                    "Inventory was modified by another request. Please retry."
            );
        }
    }

    // RELEASE STOCK
    public Inventory releaseStock(
            Long productId,
            Integer quantity) {

        Inventory inventory = getInventoryByProductId(productId);

        if (inventory.getReservedQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Cannot release more stock than currently reserved"
            );
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - quantity
        );

        inventory.setAvailableQuantity(
                inventory.getAvailableQuantity() + quantity
        );

        try {
            return inventoryRepository.save(inventory);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new IllegalStateException(
                    "Inventory was modified by another request. Please retry."
            );
        }
    }

    // DELETE
    public void deleteInventory(Long id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() ->
                        new InventoryNotFoundException(id));

        inventoryRepository.delete(inventory);
    }
}