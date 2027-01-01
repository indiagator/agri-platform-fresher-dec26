# Module `orders` (enquiries, quotes, orders) · Group 4

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `enquiries`, `quotes`, `orders`, `order_lines`.
- **May use:** `shared`, `core.api`, `catalogue.api` (see `package-info.java`).
- **Used by:** Documents, Logistics, Billing and Integration, through `orders.api`: an order by id with its lines, and the steps
  other modules may ask for (mark shipped, mark delivered, lock a confirmed order). Its interface is in `docs/contracts.md` under
  Orders; keep the names, types and error codes exactly.
- **Events:** sends `OrderConfirmed` (heard by Documents, and by Logistics for automatic booking) and `OrderCancelled` (heard by
  Logistics and Billing). Declares `InvoicePaid`, which Billing sends and Orders hears (to show "paid"). A listener's failure
  undoes the step that sent the event.
- **Only Orders changes an order's status.** Other modules ask through `orders.api`.
- **Sample answers:** `Sample*` classes in this folder stand in until the real ones merge. Delete each in the same pull request
  that adds the real one.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/orders`. **Doc page:** `docs/modules/orders.md`.
