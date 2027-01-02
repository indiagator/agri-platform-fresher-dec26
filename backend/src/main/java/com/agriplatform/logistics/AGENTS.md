# Module `logistics` (shipments and tracking) · Group 2

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `shipments`, `shipment_steps`. Tables only Logistics uses (for example carriers, freight rates, complaints)
  are the group's own: list them in the spec.
- **May use:** `shared`, `core.api`, `orders.api` (see `package-info.java`).
- **Used by:** Billing (the `ShipmentCharged` event) and Integration, through `logistics.api`. Its interface is in
  `docs/contracts.md` under Logistics.
- **Events:** hears `OrderCancelled` (cancels a `BOOKED` shipment) and may hear `OrderConfirmed` to book automatically. Sends
  `ShipmentCharged`, with the full new amount, whenever a shipment's freight is set or changes, and 0 when a shipment with a charge
  is cancelled by hand; Billing updates the freight line in the same transaction.
- **Booking:** call Orders' lock on the confirmed order inside the booking transaction, so a cancel waits for the booking. Ask
  Orders to mark shipped (on `PICKED_UP`) and delivered (on `DELIVERED`); never change an order yourself.
- **Complaints:** handled by the seller company's `STAFF` or `OWNER`; there is no new role.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/logistics`. **Doc page:** `docs/modules/logistics.md`.
