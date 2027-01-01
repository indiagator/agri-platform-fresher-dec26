# Orders · Group 4

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.orders` (interface in `com.agriplatform.orders.api`) |
| Frontend folder | `frontend/src/modules/orders/` |
| Web addresses | `/api/v1/orders/...` |
| Owns these tables | `enquiries`, `quotes`, `orders`, `order_lines` |
| May use | Core, Catalogue |
| Used by | Documents, Logistics, Billing |
| Events | sends `OrderConfirmed`, `OrderCancelled`; hears `InvoicePaid` |

**Offers in `api/`**
- `Orders`: an order by id, with its lines and `createdAt`
- `OrderSteps`: lock a confirmed order, mark shipped, mark delivered (for Logistics only; 404 for an unknown order)
- Event `OrderConfirmed(orderId)`, which Orders sends
- Event `OrderCancelled(orderId)`, which Orders sends
- Event `InvoicePaid(orderId, invoiceId, paidOn)`, declared here and sent by Billing (see `architecture.md`, Events)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Only Orders changes an order's status; the steps and who may trigger each are in `shared-data-model.md` section 5
- An order line keeps the product's name and price as they were (snapshot)
- Hearing `InvoicePaid` sets `paid_on` and shows "paid" on the order; it is not a new step
- Cancelling locks the order row first, as `lockConfirmed` does, so it waits for a booking in progress
- Save the order as `CONFIRMED` before sending `OrderConfirmed`

**Until the modules it uses are merged,** code against: Catalogue's `Products` (until it is merged: one sample product).

**Sample data it loads:** The story's enquiry, quote and order `ORD-000001` (1,250,000 paise), `ORD-000002` waiting at `CONFIRMED`, and an open enquiry (`contracts.md` section 7).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface** is written for you in `contracts.md` section 3.3, with sample answers behind it. Review it with your spec,
  by **Sun 3 Jan, 23:59 IST**, then replace the sample answers with the real thing.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see (`contracts.md` section 2).
- **Your own tables' extra fields**, beyond the shared ones, and **tables only your module uses** (they are yours: `contracts.md` section 9).
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, and as a pull request on `contracts.md`, not by changing their module.
- **Who in the group builds what.**
