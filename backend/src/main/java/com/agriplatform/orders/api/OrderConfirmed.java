package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Documents creates its checklist; Logistics may book the shipment at once. */
public record OrderConfirmed(UUID orderId) {}
