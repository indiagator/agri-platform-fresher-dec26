# Module `billing` (payments and invoices) · Group 8

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `invoices`, `invoice_lines`, `payments`. Refunds are Billing's own table: list it in the spec.
- **May use:** `shared`, `core.api`, `orders.api`, and `logistics.api` for the `ShipmentCharged` event type (see
  `package-info.java`; if `logistics` is not in the list yet, Integration adds it, not you).
- **Used by:** Integration.
- **Events:** sends `InvoicePaid` (declared in `orders.api`, so no circle forms). Hears `OrderCancelled` (deletes the order's
  `DRAFT` invoice; refuses once it is `ISSUED`) and `ShipmentCharged` (adds a freight line to the `DRAFT` invoice; refuses with
  `INVOICE_ALREADY_ISSUED` once it is issued, which undoes the booking).
- **Rules:** one invoice per order, only for `CONFIRMED`, `SHIPPED` or `DELIVERED` orders; 5% tax on the invoice subtotal, stored
  per invoice; column `invoice_number`. Exact shapes in `docs/contracts.md` under Billing.
- **Platform admin:** may read every company's invoices and payments in an audit view, and write nothing through it. The check
  comes from `core.api`.
- **Sample payments only** (`SAMPLE_BANK`, `SAMPLE_UPI`). No real payment service.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/billing`. **Doc page:** `docs/modules/billing.md`.
