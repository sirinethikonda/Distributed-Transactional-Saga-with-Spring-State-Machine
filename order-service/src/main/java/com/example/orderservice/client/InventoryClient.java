package com.example.orderservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${service.inventory.url}")
    private String inventoryServiceUrl;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean reserveInventory(String orderId, Long productId) {
        try {
            restTemplate.postForEntity(inventoryServiceUrl + "/inventory?orderId=" + orderId + "&productId=" + productId, null, Void.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
