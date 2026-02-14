package com.example.paymentservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Value("${simulation.fail-order-id}")
    private String failingOrderId;

    @PostMapping
    public ResponseEntity<Void> processPayment(@RequestParam String orderId, @RequestParam Long customerId) {
        log.info("Processing payment for Order ID: {} and Customer ID: {}", orderId, customerId);

        if (orderId != null && orderId.equals(failingOrderId)) {
            log.error("Simulated payment failure for Order ID: {}", orderId);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        log.info("Payment successful for Order ID: {}", orderId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancelPayment(@RequestParam String orderId) {
        log.warn("Compensating transaction: Cancelling payment for Order ID: {}", orderId);
        // In a real system, we would refund here.
        return ResponseEntity.ok().build();
    }
}
