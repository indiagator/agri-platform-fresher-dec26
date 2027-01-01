package com.agriplatform.orders.api;

import java.util.UUID;

/** For Logistics only. Every method answers 404 NOT_FOUND for an unknown order id. */
public interface OrderSteps {

    /**
     * Locks the order row until the caller's transaction ends (SELECT ... FOR UPDATE) and answers the order.
     * 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. Call it inside your own transaction, before you save a shipment.
     *
     * <p>The real one runs with {@code @Transactional(propagation = Propagation.MANDATORY)}, so calling it outside a transaction
     * fails at once, and reads the row with a pessimistic write lock: in its repository,
     * {@code @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Order> findLockedById(UUID id);}. A cancel locks the same row first,
     * so it waits until the booking is saved.
     */
    Orders.OrderView lockConfirmed(UUID orderId);

    /** 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. */
    void markShipped(UUID orderId);

    /** 409 ORDER_NOT_SHIPPED unless the order is SHIPPED. */
    void markDelivered(UUID orderId);
}
