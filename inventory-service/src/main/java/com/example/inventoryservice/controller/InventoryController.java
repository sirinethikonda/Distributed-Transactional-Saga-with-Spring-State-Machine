package com.example.inventoryservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    @Value("${simulation.fail-order-id}")
    private String failingOrderId;

    @PostMapping
    public ResponseEntity<Void> reserveInventory(@RequestParam String orderId, @RequestParam Long productId) {
        log.info("Reserving inventory for Order ID: {} and Product ID: {}", orderId, productId);

        if (orderId != null && orderId.equals(failingOrderId)) {
            log.error("Simulated inventory failure for Order ID: {}", orderId);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        log.info("Inventory reserved successfully for Order ID: {}", orderId);
        return ResponseEntity.ok().build();
    }
}
