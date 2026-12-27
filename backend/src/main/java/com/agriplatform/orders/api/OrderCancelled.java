package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Logistics cancels a BOOKED shipment; Billing removes a DRAFT invoice, or refuses if one is ISSUED. */
public record OrderCancelled(UUID orderId) {}
