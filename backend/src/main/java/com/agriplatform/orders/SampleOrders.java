package com.agriplatform.orders;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.Amounts;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import com.agriplatform.shared.Unit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): three enquiries, ORD-000001 (DELIVERED) and ORD-000002 (CONFIRMED),
 * Metro Fresh Traders buying from Sunny Steppe Farm. A step taken through {@link SampleOrderSteps} is remembered until the
 * application restarts.
 * <b>Group 4: delete this class, and the other {@code Sample*} classes here, in the pull request that adds the real {@link Orders}.</b>
 */
@Component
class SampleOrders implements Orders {

    static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    static final UUID ORDER_2 = UUID.fromString("00000004-0000-4000-8000-000000000302");
    private static final UUID METRO_FRESH = UUID.fromString("00000005-0000-4000-8000-000000000202");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    private static final UUID YELLOW_PEAS = UUID.fromString("00000007-0000-4000-8000-000000000101");
    private static final UUID GREEN_LENTILS = UUID.fromString("00000007-0000-4000-8000-000000000102");
    private static final UUID CHICKPEAS = UUID.fromString("00000007-0000-4000-8000-000000000103");

    enum EnquiryStatus { OPEN, QUOTED, CLOSED }

    /** What {@code GET /api/v1/orders/enquiries} answers for each one. Private to Orders: it is not in {@code api}. */
    record EnquiryView(UUID id, UUID productId, String productName, UUID buyerCompanyId, UUID sellerCompanyId, BigDecimal quantity,
                       Unit unit, String message, EnquiryStatus status, Instant createdAt) {}

    /** Newest first. The messages and times are invented. */
    private static final List<EnquiryView> ENQUIRIES = List.of(
            enquiry(3, CHICKPEAS, "Chickpeas", "2000.000", "2,000 KG of chickpeas, delivered to Noida in March.",
                    EnquiryStatus.OPEN, "2026-12-30T09:00:00Z"),
            enquiry(2, GREEN_LENTILS, "Green lentils", "1000.000", "1,000 KG of green lentils, delivered to Noida.",
                    EnquiryStatus.CLOSED, "2026-12-24T05:30:00Z"),
            enquiry(1, YELLOW_PEAS, "Yellow peas", "500.000", "500 KG of yellow peas, delivered to Noida.",
                    EnquiryStatus.CLOSED, "2026-11-28T06:30:00Z"));

    private static final Map<UUID, OrderView> START = Map.of(
            ORDER_1, order(ORDER_1, "ORD-000001", Status.DELIVERED, "2026-12-01T06:30:00Z", line(YELLOW_PEAS, "Yellow peas", "500.000", 2_500)),
            ORDER_2, order(ORDER_2, "ORD-000002", Status.CONFIRMED, "2026-12-28T05:30:00Z", line(GREEN_LENTILS, "Green lentils", "1000.000", 3_200)));

    private final Map<UUID, Status> moved = new ConcurrentHashMap<>();
    private final CurrentUser currentUser;

    SampleOrders(CurrentUser currentUser) { this.currentUser = currentUser; }

    private static EnquiryView enquiry(int n, UUID productId, String name, String quantity, String message, EnquiryStatus status, String at) {
        return new EnquiryView(UUID.fromString("00000004-0000-4000-8000-0000000001%02d".formatted(n)), productId, name, METRO_FRESH,
                SUNNY_STEPPE, new BigDecimal(quantity), Unit.KG, message, status, Instant.parse(at));
    }

    private static Line line(UUID productId, String name, String quantity, long unitPriceMinor) {
        BigDecimal q = new BigDecimal(quantity);
        return new Line(productId, name, q, Unit.KG, unitPriceMinor, Amounts.times(unitPriceMinor, q));
    }

    /** paidOn stays null: ORD-000001's invoice is part paid, ORD-000002 has none yet. */
    private static OrderView order(UUID id, String number, Status status, String createdAt, Line line) {
        return new OrderView(id, number, METRO_FRESH, SUNNY_STEPPE, line.lineTotalMinor(), CurrencyCode.INR, status, null,
                Instant.parse(createdAt), List.of(line));
    }

    @Override
    public Optional<OrderView> find(UUID orderId) {
        OrderView o = orderId == null ? null : START.get(orderId);
        if (o == null) return Optional.empty();
        Status now = moved.getOrDefault(orderId, o.status());
        return Optional.of(new OrderView(o.id(), o.orderNumber(), o.buyerCompanyId(), o.sellerCompanyId(), o.totalMinor(), o.currency(),
                now, o.paidOn(), o.createdAt(), o.lines()));
    }

    /** Moves the order from one step to the next, atomically; false when it was not at {@code from}. */
    boolean move(UUID orderId, Status from, Status to) {
        Status start = START.get(orderId).status();
        return from.equals(moved.computeIfAbsent(orderId, id -> start)) && moved.replace(orderId, from, to);
    }

    // The web addresses: the chosen company sees the records it buys or sells in; someone else's answers 404.

    private boolean mine(UUID buyer, UUID seller) {
        UUID company = currentUser.companyId();
        return company.equals(buyer) || company.equals(seller);
    }

    List<OrderView> myOrders(Status status) {
        return START.keySet().stream().map(this::find).flatMap(Optional::stream)
                .filter(o -> mine(o.buyerCompanyId(), o.sellerCompanyId()))
                .filter(o -> status == null || o.status() == status)
                .sorted(Comparator.comparing(OrderView::createdAt).reversed())
                .toList();
    }

    PageResponse<OrderView> listOrders(Status status, int page, int size) {
        return PageResponse.fromList(myOrders(status), page, size);
    }

    OrderView getOrder(UUID id) {
        return find(id).filter(o -> mine(o.buyerCompanyId(), o.sellerCompanyId())).orElseThrow(() -> ApiException.notFound("Order"));
    }

    List<EnquiryView> myEnquiries(EnquiryStatus status) {
        return ENQUIRIES.stream().filter(e -> mine(e.buyerCompanyId(), e.sellerCompanyId()))
                .filter(e -> status == null || e.status() == status).toList();
    }

    PageResponse<EnquiryView> listEnquiries(EnquiryStatus status, int page, int size) {
        return PageResponse.fromList(myEnquiries(status), page, size);
    }

    EnquiryView getEnquiry(UUID id) {
        return ENQUIRIES.stream().filter(e -> e.id().equals(id) && mine(e.buyerCompanyId(), e.sellerCompanyId())).findFirst()
                .orElseThrow(() -> ApiException.notFound("Enquiry"));
    }
}
