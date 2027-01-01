package com.agriplatform.orders.api;

import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Orders {

    Optional<OrderView> find(UUID orderId);

    enum Status { PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    /** @param paidOn null until the invoice is fully paid; @param createdAt when the order was placed */
    record OrderView(UUID id, String orderNumber, UUID buyerCompanyId, UUID sellerCompanyId, long totalMinor,
                     CurrencyCode currency, Status status, LocalDate paidOn, Instant createdAt, List<Line> lines) {}

    record Line(UUID productId, String productName, BigDecimal quantity, Unit unit, long unitPriceMinor, long lineTotalMinor) {}
}
