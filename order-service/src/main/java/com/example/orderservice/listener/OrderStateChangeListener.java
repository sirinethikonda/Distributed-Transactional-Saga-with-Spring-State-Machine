package com.example.orderservice.listener;

import com.example.orderservice.enums.OrderEvent;
import com.example.orderservice.enums.OrderState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderStateChangeListener extends StateMachineListenerAdapter<OrderState, OrderEvent> {

    @Override
    public void stateContext(StateContext<OrderState, OrderEvent> stateContext) {
        if (stateContext.getStage() == StateContext.Stage.TRANSITION) {
            Transition<OrderState, OrderEvent> transition = stateContext.getTransition();
            if (transition != null && transition.getSource() != null && transition.getTarget() != null) {
                String orderId = "UNKNOWN";
                if (stateContext.getExtendedState() != null && stateContext.getExtendedState().getVariables() != null) {
                    Object orderIdObj = stateContext.getExtendedState().getVariables().get("ORDER_ID");
                    if (orderIdObj != null) {
                        orderId = orderIdObj.toString();
                    }
                }

                OrderEvent event = stateContext.getEvent();

                log.info("Saga for order {} transitioning from {} to {} on event {}.", 
                        orderId, 
                        transition.getSource().getId(), 
                        transition.getTarget().getId(), 
                        event);
            }
        }
    }
}
