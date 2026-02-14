package com.example.orderservice.config;

import com.example.orderservice.enums.OrderEvent;
import com.example.orderservice.enums.OrderState;
import com.example.orderservice.listener.OrderStateChangeListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.data.jpa.JpaPersistingStateMachineInterceptor;
import org.springframework.statemachine.data.jpa.JpaStateMachineRepository;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.context.annotation.Lazy;


import java.util.EnumSet;

@Slf4j
@Configuration
@EnableStateMachineFactory
public class StateMachineConfig extends StateMachineConfigurerAdapter<OrderState, OrderEvent> {

    private final JpaStateMachineRepository jpaStateMachineRepository;
    private final Action<OrderState, OrderEvent> processPaymentAction;
    private final Action<OrderState, OrderEvent> reserveInventoryAction;
    private final Action<OrderState, OrderEvent> compensatePaymentAction;
    private final Action<OrderState, OrderEvent> completeOrderAction;
    private final Action<OrderState, OrderEvent> finalizeOrderAction;
    private final Action<OrderState, OrderEvent> failOrderAction;
    private final OrderStateChangeListener orderStateChangeListener;

    public StateMachineConfig(
            JpaStateMachineRepository jpaStateMachineRepository,
            @Lazy Action<OrderState, OrderEvent> processPaymentAction,
            @Lazy Action<OrderState, OrderEvent> reserveInventoryAction,
            @Lazy Action<OrderState, OrderEvent> compensatePaymentAction,
            @Lazy Action<OrderState, OrderEvent> completeOrderAction,
            @Lazy Action<OrderState, OrderEvent> finalizeOrderAction,
            @Lazy Action<OrderState, OrderEvent> failOrderAction,
            OrderStateChangeListener orderStateChangeListener) {
        this.jpaStateMachineRepository = jpaStateMachineRepository;
        this.processPaymentAction = processPaymentAction;
        this.reserveInventoryAction = reserveInventoryAction;
        this.compensatePaymentAction = compensatePaymentAction;
        this.completeOrderAction = completeOrderAction;
        this.finalizeOrderAction = finalizeOrderAction;
        this.failOrderAction = failOrderAction;
        this.orderStateChangeListener = orderStateChangeListener;
    }

    @Bean
    public StateMachineRuntimePersister<OrderState, OrderEvent, String> stateMachineRuntimePersister() {
        return new JpaPersistingStateMachineInterceptor<>(jpaStateMachineRepository);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<OrderState, OrderEvent> config)
            throws Exception {
        config
            .withConfiguration()
            .autoStartup(false)
            .listener(orderStateChangeListener)
            .and()
            .withPersistence()
            .runtimePersister(stateMachineRuntimePersister());
    }

    @Override
    public void configure(StateMachineStateConfigurer<OrderState, OrderEvent> states)
            throws Exception {
        states
            .withStates()
            .initial(OrderState.ORDER_CREATED)
            .state(OrderState.PAYMENT_PENDING, processPaymentAction)
            .state(OrderState.PAYMENT_COMPLETED, reserveInventoryAction)
            .state(OrderState.INVENTORY_RESERVED, completeOrderAction)
            .states(EnumSet.allOf(OrderState.class))
            .end(OrderState.ORDER_COMPLETED)
            .end(OrderState.ORDER_FAILED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<OrderState, OrderEvent> transitions)
            throws Exception {
        transitions
            .withExternal()
                .source(OrderState.ORDER_CREATED).target(OrderState.PAYMENT_PENDING)
                .event(OrderEvent.CREATE_ORDER)
                .and()
            .withExternal()
                .source(OrderState.PAYMENT_PENDING).target(OrderState.PAYMENT_COMPLETED)
                .event(OrderEvent.PAYMENT_SUCCESS)
                .and()
            .withExternal()
                .source(OrderState.PAYMENT_PENDING).target(OrderState.ORDER_FAILED)
                .event(OrderEvent.PAYMENT_FAILED)
                .action(failOrderAction)
                .and()
            .withExternal()
                .source(OrderState.PAYMENT_COMPLETED).target(OrderState.INVENTORY_RESERVED)
                .event(OrderEvent.INVENTORY_SUCCESS)
                .and()
            .withExternal()
                .source(OrderState.PAYMENT_COMPLETED).target(OrderState.ORDER_FAILED)
                .event(OrderEvent.INVENTORY_FAILED)
                .action(compensatePaymentAction)
                .and()
            .withExternal()
                .source(OrderState.INVENTORY_RESERVED).target(OrderState.ORDER_COMPLETED)
                .event(OrderEvent.COMPLETE_ORDER)
                .action(finalizeOrderAction);
    }
}
