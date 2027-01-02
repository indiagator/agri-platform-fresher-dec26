package com.agriplatform.logistics.api;

import com.agriplatform.shared.CurrencyCode;

import java.util.UUID;

/**
 * Sent by Logistics whenever a shipment's freight is set or changes (booked with a charge, carrier chosen or changed, price worked out
 * again), with the full new amount, in the order's currency. Billing hears it in the same transaction. An amount of 0 takes the
 * shipment's charge off again: send it when a shipment with a charge is cancelled by hand.
 */
public record ShipmentCharged(UUID orderId, UUID shipmentId, long amountMinor, CurrencyCode currency) {}
