package com.example.orderservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PaymentClient {

    private final RestTemplate restTemplate;

    @Value("${service.payment.url}")
    private String paymentServiceUrl;

    public PaymentClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean processPayment(String orderId, Long customerId) {
        try {
            restTemplate.postForEntity(paymentServiceUrl + "/payments?orderId=" + orderId + "&customerId=" + customerId, null, Void.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void cancelPayment(String orderId) {
        try {
            restTemplate.postForEntity(paymentServiceUrl + "/payments/cancel?orderId=" + orderId, null, Void.class);
        } catch (Exception e) {
            // Log error
        }
    }
}
