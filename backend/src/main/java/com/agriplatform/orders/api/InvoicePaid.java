package com.agriplatform.orders.api;

import java.time.LocalDate;
import java.util.UUID;

/** Sent by Billing, once, when an invoice becomes PAID. Orders sets paid_on. */
public record InvoicePaid(UUID orderId, UUID invoiceId, LocalDate paidOn) {}
