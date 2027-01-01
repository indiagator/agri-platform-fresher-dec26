package com.agriplatform.billing.api;

import com.agriplatform.shared.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Invoices {

    Optional<InvoiceView> find(UUID invoiceId);

    /** The order's invoice that is not deleted. */
    Optional<InvoiceView> findByOrder(UUID orderId);

    enum Status { DRAFT, ISSUED }

    enum PaymentStatus { UNPAID, PART_PAID, PAID }

    /** @param paidMinor payments less refunds; @param issuedOn null while DRAFT; @param dueOn null while DRAFT */
    record InvoiceView(UUID id, String invoiceNumber, UUID orderId, UUID sellerCompanyId, UUID buyerCompanyId, long subtotalMinor,
                       BigDecimal taxPercent, long taxMinor, long totalMinor, long paidMinor, CurrencyCode currency,
                       LocalDate issuedOn, LocalDate dueOn, Status status, PaymentStatus paymentStatus) {}
}
