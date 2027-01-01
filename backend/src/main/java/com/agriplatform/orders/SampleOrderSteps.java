package com.agriplatform.orders;

import com.agriplatform.orders.api.OrderSteps;
import com.agriplatform.orders.api.Orders.OrderView;
import com.agriplatform.orders.api.Orders.Status;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.10): checks the step and remembers it until the application restarts.
 * {@code lockConfirmed} checks only; it locks nothing. Like the real one, it refuses to run outside a transaction.
 * <b>Group 4: delete this class, with {@link SampleOrders}, in the pull request that adds the real {@link OrderSteps}.</b>
 */
@Component
class SampleOrderSteps implements OrderSteps {

    private final SampleOrders orders;

    SampleOrderSteps(SampleOrders orders) { this.orders = orders; }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public OrderView lockConfirmed(UUID orderId) {
        OrderView order = orders.find(orderId).orElseThrow(() -> ApiException.notFound("Order"));
        if (order.status() != Status.CONFIRMED) throw ApiException.of(ErrorCode.ORDER_NOT_CONFIRMED, "The order is not confirmed");
        return order;
    }

    @Override
    public void markShipped(UUID orderId) {
        orders.find(orderId).orElseThrow(() -> ApiException.notFound("Order"));
        if (!orders.move(orderId, Status.CONFIRMED, Status.SHIPPED)) {
            throw ApiException.of(ErrorCode.ORDER_NOT_CONFIRMED, "The order is not confirmed");
        }
    }

    @Override
    public void markDelivered(UUID orderId) {
        orders.find(orderId).orElseThrow(() -> ApiException.notFound("Order"));
        if (!orders.move(orderId, Status.SHIPPED, Status.DELIVERED)) {
            throw ApiException.of(ErrorCode.ORDER_NOT_SHIPPED, "The order is not shipped");
        }
    }
}
