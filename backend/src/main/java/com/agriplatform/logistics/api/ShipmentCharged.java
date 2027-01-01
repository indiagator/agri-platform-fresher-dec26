package com.agriplatform.logistics.api;

import com.agriplatform.shared.CurrencyCode;

import java.util.UUID;

/**
 * Sent by Logistics when a shipment with a freight charge is booked, in the order's currency. Billing hears it in the same
 * transaction. An amount of 0 takes the shipment's charge off again.
 */
public record ShipmentCharged(UUID orderId, UUID shipmentId, long amountMinor, CurrencyCode currency) {}
