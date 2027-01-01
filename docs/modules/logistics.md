# Logistics · Group 2

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.logistics` (interface in `com.agriplatform.logistics.api`) |
| Frontend folder | `frontend/src/modules/logistics/` |
| Web addresses | `/api/v1/logistics/...` |
| Owns these tables | `shipments`, `shipment_steps` |
| May use | Core, Orders |
| Used by | Billing (`ShipmentCharged`), Integration |
| Events | sends `ShipmentCharged`; hears `OrderCancelled`, and may hear `OrderConfirmed` to book at once |

**Offers in `api/`**
- `Shipments`: a shipment by id or by order (`contracts.md` 3.5)
- Event `ShipmentCharged`
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- A shipment can be booked only for a `CONFIRMED` order; one order has one shipment that is not cancelled
- Book inside one transaction that first calls `OrderSteps.lockConfirmed`, so a cancel cannot slip in between
- Freight is charged in the order's currency; send `ShipmentCharged`. If Billing refuses, the booking is undone
- Complaints: the seller company's `STAFF` or `OWNER` handle them; there is no new role
- On `PICKED_UP` it calls "mark shipped"; on `DELIVERED`, "mark delivered"
- A shipment between two countries passes `AT_CUSTOMS`; one inside a country skips it
- Hearing `OrderCancelled` cancels a `BOOKED` shipment
- Every status change adds a `shipment_steps` row

**Until the modules it uses are merged,** code against: Orders' `Orders` and `OrderSteps` (with sample answers that check and remember the steps).

**Sample data it loads:** `ORD-000001`'s shipment, Krasnodar to Noida, with 50,000 paise of freight and its six steps (`contracts.md` section 7).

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
