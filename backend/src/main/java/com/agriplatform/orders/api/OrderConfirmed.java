package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Documents creates its checklist. */
public record OrderConfirmed(UUID orderId) {}
