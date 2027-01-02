package com.agriplatform.logistics.api;

import com.agriplatform.shared.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Shipments {

    Optional<ShipmentView> find(UUID shipmentId);

    /** The order's shipment that is not cancelled. */
    Optional<ShipmentView> findByOrder(UUID orderId);

    enum Status { BOOKED, PICKED_UP, IN_TRANSIT, AT_CUSTOMS, DELIVERED, CANCELLED }

    /**
     * @param pickupOn null until known, as after an automatic booking; @param deliverBy null until a carrier and a pick-up date are set
     * @param weightKg null until the seller enters it
     * @param freightMinor 0 when there is no charge; @param currency always the order's currency
     */
    record ShipmentView(UUID id, UUID orderId, Status status, String pickupCity, String pickupCountry, String deliveryCity,
                        String deliveryCountry, LocalDate pickupOn, LocalDate deliverBy, BigDecimal weightKg,
                        long freightMinor, CurrencyCode currency) {}
}
