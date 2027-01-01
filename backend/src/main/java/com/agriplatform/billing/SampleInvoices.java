package com.agriplatform.billing;

import com.agriplatform.billing.api.Invoices;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.Amounts;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import com.agriplatform.shared.Unit;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.8, 3.10 and 7): INV-000001 for ORD-000001, the yellow peas and the freight, 5% tax,
 * ISSUED and part paid. ORD-000002 has no invoice yet. The sums are worked out with {@link Amounts}, as the real ones must be.
 * <b>Group 8: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link Invoices}.</b>
 */
@Component
class SampleInvoices implements Invoices {

    static final UUID INVOICE_1 = UUID.fromString("00000008-0000-4000-8000-000000000101");
    private static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    private static final UUID METRO_FRESH = UUID.fromString("00000005-0000-4000-8000-000000000202");
    static final BigDecimal TAX_PERCENT = new BigDecimal("5.00");

    enum Method { SAMPLE_BANK, SAMPLE_UPI }

    record LineView(String description, BigDecimal quantity, Unit unit, long unitPriceMinor, long lineTotalMinor) {}

    record PaymentView(UUID id, long amountMinor, CurrencyCode currency, LocalDate paidOn, Method method, String reference) {}

    /** What {@code GET /api/v1/billing/invoices/{id}} answers: the invoice's fields, then {@code lines} and {@code payments}. */
    record InvoiceDetail(@JsonUnwrapped InvoiceView invoice, List<LineView> lines, List<PaymentView> payments) {}

    /** What {@code GET /api/v1/billing/statement} answers: balance = issued invoices − payments + refunds. */
    record Statement(UUID companyId, CurrencyCode currency, long invoicedMinor, long paidMinor, long refundedMinor, long balanceMinor) {}

    private static final List<LineView> LINES_1 = List.of(
            line("Yellow peas", "500.000", Unit.KG, 2_500),
            line("Freight", "1", Unit.PIECE, 50_000));

    private static final List<PaymentView> PAYMENTS_1 = List.of(new PaymentView(UUID.fromString("00000008-0000-4000-8000-000000000301"),
            500_000, CurrencyCode.INR, LocalDate.parse("2026-12-22"), Method.SAMPLE_UPI, "SAMPLE-UPI-0001"));

    private static final List<InvoiceView> ALL = List.of(invoice1());

    private final Orders orders;
    private final CurrentUser currentUser;

    SampleInvoices(Orders orders, CurrentUser currentUser) {
        this.orders = orders;
        this.currentUser = currentUser;
    }

    private static LineView line(String description, String quantity, Unit unit, long unitPriceMinor) {
        BigDecimal q = new BigDecimal(quantity);
        return new LineView(description, q, unit, unitPriceMinor, Amounts.times(unitPriceMinor, q));
    }

    /** subtotal 1,300,000 + 5% tax 65,000 = 1,365,000; paid 500,000, so PART_PAID. */
    private static InvoiceView invoice1() {
        long subtotal = LINES_1.stream().mapToLong(LineView::lineTotalMinor).sum();
        long tax = Amounts.percent(subtotal, TAX_PERCENT);
        long paid = PAYMENTS_1.stream().mapToLong(PaymentView::amountMinor).sum();
        long total = subtotal + tax;
        PaymentStatus status = paid == 0 ? PaymentStatus.UNPAID : paid < total ? PaymentStatus.PART_PAID : PaymentStatus.PAID;
        return new InvoiceView(INVOICE_1, "INV-000001", ORDER_1, SUNNY_STEPPE, METRO_FRESH, subtotal, TAX_PERCENT, tax, total, paid,
                CurrencyCode.INR, LocalDate.parse("2026-12-20"), LocalDate.parse("2027-01-19"), Status.ISSUED, status);
    }

    @Override
    public Optional<InvoiceView> find(UUID invoiceId) {
        return ALL.stream().filter(i -> i.id().equals(invoiceId)).findFirst();
    }

    @Override
    public Optional<InvoiceView> findByOrder(UUID orderId) {
        return ALL.stream().filter(i -> i.orderId().equals(orderId)).findFirst();
    }

    // The web addresses: the chosen company sees the invoices it sends (seller) or gets (buyer); someone else's answers 404.

    private boolean mine(InvoiceView i) {
        UUID company = currentUser.companyId();
        return company.equals(i.sellerCompanyId()) || company.equals(i.buyerCompanyId());
    }

    private static List<InvoiceView> filter(List<InvoiceView> from, UUID orderId, PaymentStatus paymentStatus) {
        return from.stream()
                .filter(i -> orderId == null || i.orderId().equals(orderId))
                .filter(i -> paymentStatus == null || i.paymentStatus() == paymentStatus)
                .toList();
    }

    List<InvoiceView> myInvoices(UUID orderId, PaymentStatus paymentStatus) {
        return filter(ALL.stream().filter(this::mine).toList(), orderId, paymentStatus);
    }

    PageResponse<InvoiceView> list(UUID orderId, PaymentStatus paymentStatus, int page, int size) {
        return PageResponse.fromList(myInvoices(orderId, paymentStatus), page, size);
    }

    InvoiceDetail get(UUID id) {
        return find(id).filter(this::mine).map(SampleInvoices::detail).orElseThrow(() -> ApiException.notFound("Invoice"));
    }

    private static InvoiceDetail detail(InvoiceView i) {
        boolean first = i.id().equals(INVOICE_1);
        return new InvoiceDetail(i, first ? LINES_1 : List.of(), first ? PAYMENTS_1 : List.of());
    }

    /** The chosen company as buyer. No refunds in the sample, so Metro Fresh owes 1,365,000 − 500,000 + 0 = 865,000. */
    Statement statement() {
        UUID company = currentUser.companyId();
        List<InvoiceView> issued = ALL.stream().filter(i -> i.buyerCompanyId().equals(company) && i.status() == Status.ISSUED).toList();
        long invoiced = issued.stream().mapToLong(InvoiceView::totalMinor).sum();
        long paid = issued.stream().flatMap(i -> detail(i).payments().stream()).mapToLong(PaymentView::amountMinor).sum();
        long refunded = 0;
        return new Statement(company, CurrencyCode.INR, invoiced, paid, refunded, invoiced - paid + refunded);
    }

    // The audit addresses: a platform admin reads every company's invoices. Read-only, and no X-Company-Id needed.

    PageResponse<InvoiceView> auditList(UUID companyId, UUID orderId, PaymentStatus paymentStatus, int page, int size) {
        currentUser.requirePlatformAdmin();
        List<InvoiceView> of = ALL.stream()
                .filter(i -> companyId == null || companyId.equals(i.sellerCompanyId()) || companyId.equals(i.buyerCompanyId())).toList();
        return PageResponse.fromList(filter(of, orderId, paymentStatus), page, size);
    }

    InvoiceDetail auditGet(UUID id) {
        currentUser.requirePlatformAdmin();
        return find(id).map(SampleInvoices::detail).orElseThrow(() -> ApiException.notFound("Invoice"));
    }

    /** "ORD-000001 · PART_PAID", for search. */
    String subtitle(InvoiceView i) {
        return orders.find(i.orderId()).map(o -> o.orderNumber() + " · ").orElse("") + i.paymentStatus();
    }
}
