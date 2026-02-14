package com.example.orderservice.config;

import com.example.orderservice.client.InventoryClient;
import com.example.orderservice.client.PaymentClient;
import com.example.orderservice.entity.Order;
import com.example.orderservice.enums.OrderEvent;
import com.example.orderservice.enums.OrderState;
import com.example.orderservice.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.StateContext;
import org.springframework.messaging.support.MessageBuilder;

@Slf4j
@Configuration
public class SagaActionsConfig {

    private final PaymentClient paymentClient;
    private final InventoryClient inventoryClient;
    private final OrderRepository orderRepository;

    public SagaActionsConfig(PaymentClient paymentClient, InventoryClient inventoryClient, OrderRepository orderRepository) {
        this.paymentClient = paymentClient;
        this.inventoryClient = inventoryClient;
        this.orderRepository = orderRepository;
    }

    @Bean
    public Action<OrderState, OrderEvent> processPaymentAction() {
        return context -> {
            String orderId = getOrderId(context);
            if (orderId == null) return;
            
            updateOrderStatus(orderId, OrderState.PAYMENT_PENDING);
            log.info("Processing payment for Order ID: {}", orderId);
            
            Order order = context.getExtendedState().get("ORDER_ENTITY", Order.class);
            if (order == null) {
                order = orderRepository.findById(orderId).orElse(null);
            }
            
            if (order == null) {
                log.error("Order not found for ID: {}", orderId);
                return; 
            }
            
            log.info("Fetched Order. Customer ID: {}", order.getCustomerId());
            System.out.println("DEBUG: Fetched Order. ID=" + orderId + ", CustomerID=" + order.getCustomerId());

            if (paymentClient.processPayment(orderId, order.getCustomerId())) {
                log.info("Payment successful for Order ID: {}", orderId);
                sendEvent(context, OrderEvent.PAYMENT_SUCCESS, orderId);
            } else {
                log.error("Payment failed for Order ID: {}", orderId);
                sendEvent(context, OrderEvent.PAYMENT_FAILED, orderId);
            }
        };
    }

    @Bean
    public Action<OrderState, OrderEvent> reserveInventoryAction() {
        return context -> {
             String orderId = getOrderId(context);
             if (orderId == null) return;

             updateOrderStatus(orderId, OrderState.PAYMENT_COMPLETED);
             log.info("Reserving inventory for Order ID: {}", orderId);
             
             Order order = orderRepository.findById(orderId).orElse(null);
             if (order == null) {
                 log.error("Order not found for ID: {}", orderId);
                 return; 
             }
             
             if (inventoryClient.reserveInventory(orderId, order.getProductId())) {
                 log.info("Inventory reserved for Order ID: {}", orderId);
                 sendEvent(context, OrderEvent.INVENTORY_SUCCESS, orderId);
             } else {
                 log.error("Inventory reservation failed for Order ID: {}", orderId);
                 sendEvent(context, OrderEvent.INVENTORY_FAILED, orderId);
             }
        };
    }

    @Bean
    public Action<OrderState, OrderEvent> compensatePaymentAction() {
        return context -> {
            String orderId = getOrderId(context);
            if (orderId == null) return;
            
            // Should initiate failure state
            updateOrderStatus(orderId, OrderState.ORDER_FAILED);
            log.warn("Compensating payment for Order ID: {}", orderId);
            paymentClient.cancelPayment(orderId);
        };
    }
    
    @Bean
    public Action<OrderState, OrderEvent> completeOrderAction() {
        return context -> {
             String orderId = getOrderId(context);
             if (orderId == null) return;
             
             // Check if we are handling INVENTORY_RESERVED entry
             // We can update to INVENTORY_RESERVED here, but we immediately send COMPLETE_ORDER
             updateOrderStatus(orderId, OrderState.INVENTORY_RESERVED);
             
             log.info("Order saga completed for Order ID: {}", orderId);
             sendEvent(context, OrderEvent.COMPLETE_ORDER, orderId);
        };
    }

    @Bean
    public Action<OrderState, OrderEvent> finalizeOrderAction() {
        return context -> {
             String orderId = getOrderId(context);
             updateOrderStatus(orderId, OrderState.ORDER_COMPLETED);
             log.info("Order ID: {} is now COMPLETED.", orderId);
        };
    }

    @Bean
    public Action<OrderState, OrderEvent> failOrderAction() {
        return context -> {
             String orderId = getOrderId(context);
             updateOrderStatus(orderId, OrderState.ORDER_FAILED);
             log.info("Order ID: {} marked as FAILED due to payment failure.", orderId);
        };
    }

    private String getOrderId(StateContext<OrderState, OrderEvent> context) {
         String orderId = (String) context.getExtendedState().getVariables().get("ORDER_ID");
         if (orderId == null) {
                orderId = (String) context.getMessageHeader("ORDER_ID");
                if (orderId != null) {
                    context.getExtendedState().getVariables().put("ORDER_ID", orderId);
                }
         }
         return orderId;
    }

    private void updateOrderStatus(String orderId, OrderState state) {
        if (orderId != null) {
             orderRepository.findById(orderId).ifPresent(order -> {
                 order.setStatus(state);
                 orderRepository.save(order);
             });
        }
    }

    private void sendEvent(StateContext<OrderState, OrderEvent> context, OrderEvent event, String orderId) {
        context.getStateMachine().sendEvent(
            MessageBuilder.withPayload(event)
                .setHeader("ORDER_ID", orderId)
                .build()
        );
    }
}
