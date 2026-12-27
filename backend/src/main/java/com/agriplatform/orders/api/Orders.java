package com.agriplatform.orders.api;

import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Orders {

    Optional<OrderView> find(UUID orderId);

    enum Status { PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    /** @param paidOn null until the invoice is fully paid */
    record OrderView(UUID id, String orderNumber, UUID buyerCompanyId, UUID sellerCompanyId, long totalMinor,
                     CurrencyCode currency, Status status, LocalDate paidOn, List<Line> lines) {}

    record Line(UUID productId, String productName, BigDecimal quantity, Unit unit, long unitPriceMinor, long lineTotalMinor) {}
}
