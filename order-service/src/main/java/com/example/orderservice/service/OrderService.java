package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.enums.OrderEvent;
import com.example.orderservice.enums.OrderState;
import com.example.orderservice.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StateMachineFactory<OrderState, OrderEvent> stateMachineFactory;
    private final StateMachineRuntimePersister<OrderState, OrderEvent, String> stateMachineRuntimePersister;

    public OrderService(OrderRepository orderRepository,
                        StateMachineFactory<OrderState, OrderEvent> stateMachineFactory,
                        StateMachineRuntimePersister<OrderState, OrderEvent, String> stateMachineRuntimePersister) {
        this.orderRepository = orderRepository;
        this.stateMachineFactory = stateMachineFactory;
        this.stateMachineRuntimePersister = stateMachineRuntimePersister;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Review: Creating order with Customer ID: {}", request.getCustomerId());
        Order order = new Order(
             request.getId(),
             request.getCustomerId(),
             request.getProductId(),
             request.getQuantity(),
             request.getUnitPrice()
        );
        orderRepository.save(order);
        
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                startSaga(order);
            }
        });
        
        return new OrderResponse(order.getId(), order.getStatus(), order.getAmount(), "Order creation process initiated.");
    }
    
    private void startSaga(Order order) {
        StateMachine<OrderState, OrderEvent> sm = stateMachineFactory.getStateMachine(order.getId());
        sm.stop();
        
        sm.getExtendedState().getVariables().put("ORDER_ID", order.getId());
        sm.getExtendedState().getVariables().put("ORDER_ENTITY", order);
        sm.start();
        
        Message<OrderEvent> message = MessageBuilder.withPayload(OrderEvent.CREATE_ORDER)
                .setHeader("ORDER_ID", order.getId())
                .build();
                
        sm.sendEvent(message);
    }
    
    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        return new OrderResponse(order.getId(), order.getStatus(), order.getAmount(), "Order status retrieved.");
    }
}
