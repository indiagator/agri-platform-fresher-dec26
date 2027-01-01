# How the Agri Platform fits together

*AI-written draft, 1 January 2027 (draft 7). The rules themselves are in `shared-data-model.md`, and the exact interfaces in `contracts.md`; this page is the
picture. Diagrams are Mermaid: GitHub draws them.*

The Agri Platform is one application with eight modules, built by eight groups, plus Integration, which joins them into one product. Each module
owns its tables and offers a small Java interface in its `api/` package. Nothing else of a module is visible to the others.

## Who may use whom

An arrow means "may call the interface of". The border test (`ModuleBordersTest`) fails the build on any arrow not drawn here, and
on any circle.

```mermaid
flowchart BT
  core["Core · G5<br/>people, companies, roles,<br/>notifications, activity"]
  catalogue["Catalogue · G7<br/>products, sellers"]
  manpower["Manpower · G3<br/>jobs, workers"]
  machinery["Machinery · G6<br/>machines, bookings"]
  orders["Orders · G4<br/>enquiry → quote → order"]
  documents["Documents · G1<br/>trade paperwork"]
  logistics["Logistics · G2<br/>shipments"]
  billing["Billing · G8<br/>invoices, payments"]
  integration["Integration<br/>home, menu, dashboard, search"]
  catalogue --> core
  manpower --> core
  machinery --> core
  orders --> core
  orders --> catalogue
  documents --> orders
  logistics --> orders
  billing --> orders
  documents --> core
  logistics --> core
  billing --> core
  billing --> logistics
  integration -.-> core & catalogue & manpower & machinery & orders & documents & logistics & billing
```

Three of the eight stand alone on Core: Catalogue (which Orders then uses), Manpower and Machinery. Five form the trade chain:
Catalogue → Orders → Documents, Logistics and Billing. Billing also depends on Logistics, only to hear `ShipmentCharged`.

## One order's life (the 11 January test)

The sample story from `shared-data-model.md` section 8, step by step. Solid arrows are calls through an `api/` interface or the web
address the screen uses; dashed arrows are events.

```mermaid
sequenceDiagram
  actor Buyer as Metro Fresh (buyer)
  actor Seller as Sunny Steppe Farm (seller)
  participant CAT as Catalogue
  participant ORD as Orders
  participant DOC as Documents
  participant LOG as Logistics
  participant BIL as Billing
  Buyer->>CAT: finds yellow peas, ₹25/KG
  Buyer->>ORD: enquiry, 500 KG
  ORD->>CAT: product by id (name, price, seller)
  Seller->>ORD: quote, 2,500 paise/KG
  Buyer->>ORD: accepts quote → order PLACED
  Seller->>ORD: confirm → CONFIRMED
  ORD-->>DOC: OrderConfirmed
  DOC->>DOC: creates the checklist (MISSING)
  Seller->>DOC: uploads packing list, certificates, declarations
  Seller->>LOG: books shipment, freight 50,000 paise
  LOG->>ORD: lockConfirmed (locks the order, must be CONFIRMED)
  LOG-->>BIL: ShipmentCharged (kept until the invoice is drafted)
  LOG->>ORD: mark shipped (on PICKED_UP) → SHIPPED
  LOG->>LOG: AT_CUSTOMS, then released
  LOG->>ORD: mark delivered (on DELIVERED) → DELIVERED
  Seller->>BIL: invoice from the order (lines snapshot + freight, 5% tax)
  Seller->>BIL: issues INV-000001, 1,365,000 paise
  Buyer->>BIL: pays 500,000 → PART_PAID
  Buyer->>BIL: pays the rest → PAID
  BIL-->>ORD: InvoicePaid
```

## Events

| Event | Declared in | Sent by | Heard by | Why it lives there |
|---|---|---|---|---|
| `OrderConfirmed(orderId)` | `orders.api` | Orders | Documents; Logistics (may book at once) | Documents already depends on Orders |
| `OrderCancelled(orderId)` | `orders.api` | Orders | Logistics, Billing | Both already depend on Orders |
| `InvoicePaid(orderId, invoiceId, paidOn)` | `orders.api` | Billing | Orders (shows "paid") | Billing depends on Orders. Declaring it in `billing.api` would make Orders depend on Billing: a circle |
| `ShipmentCharged(orderId, shipmentId, amountMinor, currency)` | `logistics.api` | Logistics | Billing (adds the freight line while the invoice is `DRAFT`) | Billing may depend on Logistics; Logistics never hears from Billing, except through a refused booking |

**The rule behind the last row:** an event is declared by the module lower in the picture, so the arrow only points down. Ask
Integration before adding an event; it goes on this page and in `shared-data-model.md` in the same pull request.

## Who changes what

| Record | Only changed by | Others ask through |
|---|---|---|
| An order's status | Orders | Logistics: "lock confirmed", "mark shipped", "mark delivered" |
| A document's status | Documents | nothing |
| A shipment's status | Logistics | nothing |
| An invoice and its payment status | Billing | Logistics sends `ShipmentCharged`; Orders hears `InvoicePaid` |

## What is not joined up (decided)

- **Machine bookings and jobs are not invoiced.** Billing invoices orders only; a booking or a job shows its price and is settled
  outside the app (Prateek, 23 December).
- **Paid does not close an order.** `DELIVERED` stays the last step; "paid" is shown beside it.
- **The platform admin only reads.** Core owns the flag; a module offers an audit view if it chooses (Billing first). It is not a company role.

## Integration

Integration has no tables. It owns the shared files (menu, build files, common styles), the home page, the dashboard and the search
box. Every module, Core too, offers a `SearchProvider` and a `SummaryProvider` from `shared`, each naming its module; Integration collects
them all (`GET /api/v1/integration/search?q=`, `GET /api/v1/integration/dashboard`), so adding a module needs no change to Integration's code.

## Each module's page

`docs/modules/`: one page per module, on one template. What is decided is filled in; each group completes the rest in its spec.
