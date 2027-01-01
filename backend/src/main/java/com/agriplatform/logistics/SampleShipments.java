package com.agriplatform.logistics;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.logistics.api.Shipments;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): ORD-000001's shipment, Krasnodar to Noida, with its six steps.
 * ORD-000002 has no shipment yet. The places, times and notes of the steps are invented.
 * <b>Group 2: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link Shipments}.</b>
 */
@Component
class SampleShipments implements Shipments {

    static final UUID SHIPMENT_1 = UUID.fromString("00000002-0000-4000-8000-000000000101");
    private static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");

    /** One step of a shipment, as the detail answers it. */
    record StepView(Status status, String place, Instant happenedAt, String note) {}

    /** What {@code GET /api/v1/logistics/shipments/{id}} answers: the shipment's fields, then {@code steps}. */
    record ShipmentDetail(@JsonUnwrapped ShipmentView shipment, List<StepView> steps) {}

    private static final List<ShipmentView> ALL = List.of(new ShipmentView(SHIPMENT_1, ORDER_1, Status.DELIVERED, "Krasnodar", "RU",
            "Noida", "IN", LocalDate.parse("2026-12-05"), LocalDate.parse("2026-12-20"), new BigDecimal("500.000"), 50_000, CurrencyCode.INR));

    private static final List<StepView> STEPS_1 = List.of(
            step(Status.BOOKED, "Krasnodar", "2026-12-03T06:00:00Z", "Booked"),
            step(Status.PICKED_UP, "Krasnodar", "2026-12-05T06:00:00Z", "Picked up at the farm"),
            step(Status.IN_TRANSIT, "Krasnodar", "2026-12-06T06:00:00Z", "On the way"),
            step(Status.AT_CUSTOMS, "Border post", "2026-12-12T06:00:00Z", "Held at customs"),
            step(Status.IN_TRANSIT, "Border post", "2026-12-14T06:00:00Z", "Released by customs"),
            step(Status.DELIVERED, "Noida", "2026-12-18T06:00:00Z", "Delivered to Metro Fresh Traders"));

    private final Orders orders;
    private final CurrentUser currentUser;

    SampleShipments(Orders orders, CurrentUser currentUser) {
        this.orders = orders;
        this.currentUser = currentUser;
    }

    private static StepView step(Status status, String place, String at, String note) {
        return new StepView(status, place, Instant.parse(at), note);
    }

    @Override
    public Optional<ShipmentView> find(UUID shipmentId) {
        return ALL.stream().filter(s -> s.id().equals(shipmentId)).findFirst();
    }

    @Override
    public Optional<ShipmentView> findByOrder(UUID orderId) {
        return ALL.stream().filter(s -> s.orderId().equals(orderId) && s.status() != Status.CANCELLED).findFirst();
    }

    // The web addresses: the chosen company sees the shipments of the orders it buys or sells in; someone else's answers 404.

    private boolean mine(ShipmentView s) {
        UUID company = currentUser.companyId();
        return orders.find(s.orderId()).filter(o -> company.equals(o.buyerCompanyId()) || company.equals(o.sellerCompanyId())).isPresent();
    }

    List<ShipmentView> myShipments(UUID orderId, Status status) {
        return ALL.stream().filter(this::mine)
                .filter(s -> orderId == null || s.orderId().equals(orderId))
                .filter(s -> status == null || s.status() == status)
                .toList();
    }

    PageResponse<ShipmentView> list(UUID orderId, Status status, int page, int size) {
        return PageResponse.fromList(myShipments(orderId, status), page, size);
    }

    ShipmentDetail get(UUID id) {
        ShipmentView s = find(id).filter(this::mine).orElseThrow(() -> ApiException.notFound("Shipment"));
        return new ShipmentDetail(s, s.id().equals(SHIPMENT_1) ? STEPS_1 : List.of());
    }

    /** "Shipment · ORD-000001", for search. */
    String title(ShipmentView s) {
        return "Shipment" + orders.find(s.orderId()).map(o -> " · " + o.orderNumber()).orElse("");
    }
}
