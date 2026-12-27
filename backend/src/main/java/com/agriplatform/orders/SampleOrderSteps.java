package com.agriplatform.orders;

import com.agriplatform.orders.api.OrderSteps;
import com.agriplatform.orders.api.Orders.Status;
import com.agriplatform.shared.ApiException;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.5): checks the step and remembers it until the application restarts.
 * <b>Group 4: delete this class, with {@link SampleOrders}, in the pull request that adds the real {@link OrderSteps}.</b>
 */
@Component
class SampleOrderSteps implements OrderSteps {

    private final SampleOrders orders;

    SampleOrderSteps(SampleOrders orders) { this.orders = orders; }

    @Override
    public void markShipped(UUID orderId) {
        orders.find(orderId).orElseThrow(() -> ApiException.notFound("Order"));
        if (!orders.move(orderId, Status.CONFIRMED, Status.SHIPPED)) {
            throw ApiException.conflict("ORDER_NOT_CONFIRMED", "The order is not confirmed");
        }
    }

    @Override
    public void markDelivered(UUID orderId) {
        orders.find(orderId).orElseThrow(() -> ApiException.notFound("Order"));
        if (!orders.move(orderId, Status.SHIPPED, Status.DELIVERED)) {
            throw ApiException.conflict("ORDER_NOT_SHIPPED", "The order is not shipped");
        }
    }
}
