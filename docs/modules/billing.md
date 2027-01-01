# Billing (payments and invoices) · Group 8

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.billing` (interface in `com.agriplatform.billing.api`) |
| Frontend folder | `frontend/src/modules/billing/` |
| Web addresses | `/api/v1/billing/...` |
| Owns these tables | `invoices`, `invoice_lines`, `payments` |
| May use | Core, Orders, Logistics (to hear `ShipmentCharged`) |
| Used by | Integration; the platform admin's audit view |
| Events | sends `InvoicePaid`; hears `OrderCancelled`, `ShipmentCharged` |

**Offers in `api/`**
- `Invoices`: an invoice by id or by order (`contracts.md` 3.8)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Invoices only from a `CONFIRMED`, `SHIPPED` or `DELIVERED` order, never a `CANCELLED` one; orders only, never bookings or jobs
- One order has one invoice, numbered by `invoice_number`; an `ISSUED` invoice is never edited
- Hearing `OrderCancelled` removes a `DRAFT` invoice, and refuses with 409 `INVOICE_ALREADY_ISSUED` when it is issued
- Hearing `ShipmentCharged` adds one freight line to a `DRAFT` invoice, keeps the charge if there is no invoice yet, and refuses with 409
  `INVOICE_ALREADY_ISSUED` when it is issued
- Tax is 5% (a sample rate) of the subtotal, goods and freight, worked out once with `Amounts.percent` and stored on the invoice with `tax_percent`
- Refunds are your own table: a whole payment only; the buyer asks, the seller approves and records it
- A statement's balance = issued invoices − payments + refunds
- A platform admin reads every company's invoices through `GET /api/v1/billing/audit/...`, and writes nothing
- Payment status is worked out from payments less refunds; payments never add up to more than the total
- When it becomes `PAID`, send `InvoicePaid` (declared in `orders.api`)

**Until the modules it uses are merged,** code against: Orders' `Orders` and Core's `CurrentUser` (both with sample answers).

**Sample data it loads:** `INV-000001` for `ORD-000001`: peas and freight, 1,365,000 paise, part paid (`contracts.md` section 7).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see (`contracts.md` section 2).
- **Your `api/` interface** is written for you in `contracts.md`, with sample answers behind it. Review it with your spec, by **Sun 3 Jan, 23:59 IST**,
  then replace the sample answers with the real thing.
- **Your own tables' extra fields**, beyond the shared ones, and **tables only your module uses** (they are yours: `contracts.md` section 9).
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, and as a pull request on `contracts.md`, not by changing their module.
- **Who in the group builds what.**
