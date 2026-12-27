# Logistics · Group 2

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.logistics` (interface in `com.agriplatform.logistics.api`) |
| Frontend folder | `frontend/src/modules/logistics/` |
| Web addresses | `/api/v1/logistics/...` |
| Owns these tables | `shipments`, `shipment_steps` |
| May use | Core, Orders |
| Used by | Integration |
| Events | hears `OrderCancelled` |

**Offers in `api/`**
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- A shipment can be booked only for a `CONFIRMED` order; one order has one shipment that is not cancelled
- On `PICKED_UP` it calls "mark shipped"; on `DELIVERED`, "mark delivered"
- A shipment between two countries passes `AT_CUSTOMS`; one inside a country skips it
- Hearing `OrderCancelled` cancels a `BOOKED` shipment
- Every status change adds a `shipment_steps` row

**Until the modules it uses are merged,** code against: Orders' `Orders` and `OrderSteps` (until merged: a stand-in that records the calls).

**Sample data it loads:** The story's shipment, Krasnodar to Noida.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see. You have no other interface to write.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
