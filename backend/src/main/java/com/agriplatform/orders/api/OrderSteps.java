package com.agriplatform.orders.api;

import java.util.UUID;

/** For Logistics only. */
public interface OrderSteps {

    /** 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. */
    void markShipped(UUID orderId);

    /** 409 ORDER_NOT_SHIPPED unless the order is SHIPPED. */
    void markDelivered(UUID orderId);
}
