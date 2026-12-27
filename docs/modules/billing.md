# Billing (payments and invoices) · Group 8

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.billing` (interface in `com.agriplatform.billing.api`) |
| Frontend folder | `frontend/src/modules/billing/` |
| Web addresses | `/api/v1/billing/...` |
| Owns these tables | `invoices`, `invoice_lines`, `payments` |
| May use | Core, Orders |
| Used by | Integration |
| Events | sends `InvoicePaid`; hears `OrderCancelled` |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Invoices only from a `CONFIRMED` or later order; orders only, never bookings or jobs (decided)
- One order has one invoice; an `ISSUED` invoice is never edited
- Hearing `OrderCancelled` removes a `DRAFT` invoice, and refuses with 409 `INVOICE_ISSUED` when it is issued
- Tax per line, rounded to the paisa (half up), then added; the sample rate is 5%
- Payment status is worked out from the payments; payments never add up to more than the total
- When it becomes `PAID`, send `InvoicePaid` (declared in `orders.api`)

**Until the modules it uses are merged,** code against: Orders' `Orders` (until merged: the story's order as a sample).

**Sample data it loads:** The story's invoice, part paid.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see. You have no other interface to write.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
