package com.agriplatform.orders;

import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.Amounts;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sample answer (docs/contracts.md, sections 3.5 and 7): ORD-000001 (DELIVERED) and ORD-000002 (CONFIRMED), Metro Fresh Traders
 * buying from Sunny Steppe Farm. A step taken through {@link SampleOrderSteps} is remembered until the application restarts.
 * <b>Group 4: delete this class, and {@link SampleOrderSteps}, in the pull request that adds the real {@link Orders}.</b>
 */
@Component
class SampleOrders implements Orders {

    static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    static final UUID ORDER_2 = UUID.fromString("00000004-0000-4000-8000-000000000302");
    private static final UUID METRO_FRESH = UUID.fromString("00000005-0000-4000-8000-000000000202");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    private static final UUID YELLOW_PEAS = UUID.fromString("00000007-0000-4000-8000-000000000101");
    private static final UUID GREEN_LENTILS = UUID.fromString("00000007-0000-4000-8000-000000000102");

    private static final Map<UUID, OrderView> START = Map.of(
            ORDER_1, order(ORDER_1, "ORD-000001", Status.DELIVERED, line(YELLOW_PEAS, "Yellow peas", "500.000", 2_500)),
            ORDER_2, order(ORDER_2, "ORD-000002", Status.CONFIRMED, line(GREEN_LENTILS, "Green lentils", "1000.000", 3_200)));

    private final Map<UUID, Status> moved = new ConcurrentHashMap<>();

    private static Line line(UUID productId, String name, String quantity, long unitPriceMinor) {
        BigDecimal q = new BigDecimal(quantity);
        return new Line(productId, name, q, Unit.KG, unitPriceMinor, Amounts.times(unitPriceMinor, q));
    }

    /** paidOn stays null: ORD-000001's invoice is part paid, ORD-000002 has none yet. */
    private static OrderView order(UUID id, String number, Status status, Line line) {
        return new OrderView(id, number, METRO_FRESH, SUNNY_STEPPE, line.lineTotalMinor(), CurrencyCode.INR, status, null, List.of(line));
    }

    @Override
    public Optional<OrderView> find(UUID orderId) {
        OrderView o = orderId == null ? null : START.get(orderId);
        if (o == null) return Optional.empty();
        Status now = moved.getOrDefault(orderId, o.status());
        return Optional.of(new OrderView(o.id(), o.orderNumber(), o.buyerCompanyId(), o.sellerCompanyId(), o.totalMinor(), o.currency(),
                now, o.paidOn(), o.lines()));
    }

    /** Moves the order from one step to the next, atomically; false when it was not at {@code from}. */
    boolean move(UUID orderId, Status from, Status to) {
        Status start = START.get(orderId).status();
        return from.equals(moved.computeIfAbsent(orderId, id -> start)) && moved.replace(orderId, from, to);
    }
}
