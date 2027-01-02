# Contracts between modules (draft 7)

*AI-written draft, 1 January 2027. **Open for comments until Sun 3 January, 23:59 IST; final once Prateek merges it into `main`**, together with
draft 7 of `shared-data-model.md`. That page says who owns what and the rules; this page gives the exact names and types.*

**What changed in draft 7**
- Every module now has an `api` package (section 3): Documents 3.4, Logistics 3.5, Manpower 3.6, Machinery 3.7 and Billing 3.8 are new.
- Every module, Core too, offers `SearchProvider` and `SummaryProvider`, which now name their module (section 2). Search is
  `GET /api/v1/integration/search?q=` (section 6).
- Orders: `OrderView` has `createdAt`; `OrderSteps.lockConfirmed` closes the cancel race; an unknown order id answers 404 (3.3).
- Core: a platform admin, read-only, and a `Users` interface for a person's name (3.1).
- Logistics sends `ShipmentCharged`; Billing adds the freight to the invoice while it is `DRAFT` (3.5, 3.8).
- Billing: tax is 5% of the invoice subtotal, stored on the invoice; refunds are Billing's own table; the statement formula (3.8).
- `INVOICE_ISSUED` is now `INVOICE_ALREADY_ISSUED`; new code `CURRENCY_MISMATCH` (section 6).
- Web addresses and sample records for every module, so every screen shows something (sections 6 and 7).
- What a group decides on its own, and what needs Integration's yes (section 9).
- **Confirmed by Integration** (1 January 2027), as written in 3.8 and section 7: tax is 5% worked out once on the invoice subtotal, freight
  included; one freight line per order, replaced by a later `ShipmentCharged` (an amount of 0 removes it); payment status counts payments
  minus refunds, and `InvoicePaid` is not taken back after a refund; the sample machine rental and job pay are in RUB.
- Follow-up 1: `BAD_VALUE` and `BAD_BODY` are in the error list; `regionsServed` is a list of texts; `X-Sample-User` is sample mode only
  (3.10); the frontend's file helpers (section 4); the Swagger page (section 8).
- Follow-up 2, the Integration decisions D1–D7 of 1 January (in the smithy, on the "Shared data model and API rules" task):
  `ShipmentCharged` is sent whenever a shipment's freight is set or changes (3.5); step values `DELAYED` and `DELIVERY_FAILED`, and one
  address per step (3.5, section 6); Logistics sends the shipped and delivered notices, Orders does not (3.3, 3.5); no code in a
  notification (3.5); a refund can move an invoice back from `PAID` (3.8).

**Find your part:** everyone reads sections 1, 2, 6 and 9. Then your module's part of section 3. If you upload files, section 4.

## 1. Column types

| What | PostgreSQL | Java | JSON |
|---|---|---|---|
| Id, and any `..._id` | `UUID` | `UUID` | text |
| Money, `..._minor` | `BIGINT` | `long` | whole number |
| Currency | `VARCHAR(3)` | `CurrencyCode` | `"INR"`, `"RUB"` |
| Quantity, weight | `NUMERIC(14,3)` | `BigDecimal` | number |
| Unit | `VARCHAR(10)` | `Unit` | `"KG"` |
| Tax percent | `NUMERIC(5,2)` | `BigDecimal` | number |
| Count (`people_needed`, `position`) | `INTEGER` | `int` | whole number |
| Yes or no (`platform_admin`, `is_deleted`) | `BOOLEAN` | `boolean` | `true`, `false` |
| Moment, `..._at` | `TIMESTAMPTZ` | `Instant` | `"2026-12-28T10:00:00Z"` |
| Date, `..._on`, `available_from`, `available_to`, `valid_until`, `deliver_by` | `DATE` | `LocalDate` | `"2026-12-28"` |
| Status, role or other fixed list | `VARCHAR(20)` | an `enum`, saved as text | upper-case text |
| List of short texts (`kinds`, `skills`, `languages`) | `VARCHAR(40)[]` | a list | array |
| Name, title | `VARCHAR(200)` | `String` | text |
| `city`, `state` | `VARCHAR(80)` | `String` | text |
| `country` | `VARCHAR(2)` | `String` | `"IN"`, `"RU"` |
| `pincode` | `VARCHAR(10)` | `String` | text |
| Long text (`message`, `terms`, `about`, `note`, `reason`, `body`) | `VARCHAR(2000)` | `String` | text |
| `file_key` | `VARCHAR(120)` | `String` | never sent: send an address instead |

**Keys between tables**
- Inside your module, use a real foreign key (`REFERENCES`).
- To another module's table, store the id only, **with no foreign key**. Branches merge in any order, so the other table may not exist yet.
  Check that the record exists through that module's interface when you save.
- Put an index on every `..._id` column you search by.

**Two people at once.** When a rule depends on other rows, lock the parent row first, then check, then write: the machine before
accepting a booking, the invoice before adding a payment, the quote before accepting it, the order before moving it a step. Across two
modules, the owner offers the lock: Logistics locks the order through `OrderSteps.lockConfirmed` (3.3).

## 2. What `shared` gives every module

```java
package com.agriplatform.shared;

public enum Unit { KG, TONNE, LITRE, PIECE, BAG }
```
```java
package com.agriplatform.shared;

public enum CurrencyCode { INR, RUB }
```
```java
package com.agriplatform.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The only place money is rounded: to the nearest paisa or kopeck, half goes up. */
public final class Amounts {

    private Amounts() {}

    public static long times(long unitPriceMinor, BigDecimal quantity) {
        return BigDecimal.valueOf(unitPriceMinor).multiply(quantity).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public static long percent(long amountMinor, BigDecimal percent) {
        return BigDecimal.valueOf(amountMinor).multiply(percent).movePointLeft(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}
```

**For the home page, the dashboard and search.** Every module, Core included, has one Spring bean of each. Integration collects them all,
so a module joins search and the dashboard with no change to Integration's code.

```java
package com.agriplatform.shared;

import java.util.List;
import java.util.UUID;

public interface SearchProvider {

    /** The module's name, as in its web addresses: "core", "catalogue", "orders", ... */
    String module();

    /** Only what the signed-in person may open, best first, at most {@code limit} hits. Blank text answers nothing. */
    List<Hit> search(String text, int limit);

    /** @param link the page in the React app, for example /orders/orders/{id} */
    record Hit(String type, UUID id, String title, String subtitle, String link) {}
}
```
```java
package com.agriplatform.shared;

import java.util.List;

public interface SummaryProvider {

    /** The module's name, as in its web addresses. */
    String module();

    /** Up to three numbers that matter to the signed-in person and the chosen company. Empty when no company is chosen. */
    List<Figure> summary();

    /** @param value already formatted, for example "3" or "₹8,650.00" */
    record Figure(String label, String value, String link) {}
}
```

| Module | Hit `type` and `link` (fixed) | Figures (examples; the group chooses) |
|---|---|---|
| core | `COMPANY`, `/core/companies/{id}` | Unread notifications |
| catalogue | `PRODUCT`, `/catalogue/products/{id}` | Products on offer |
| orders | `ENQUIRY`, `/orders/enquiries/{id}`; `ORDER`, `/orders/orders/{id}` | Open enquiries, orders to confirm |
| documents | `TRADE_DOCUMENT`, `/documents/trade-documents/{id}` | Documents missing, documents to review |
| logistics | `SHIPMENT`, `/logistics/shipments/{id}` | Shipments on the way, at customs |
| manpower | `JOB`, `/manpower/jobs/{id}`; `WORKER`, `/manpower/workers/{id}` | Open jobs, matching workers |
| machinery | `MACHINE`, `/machinery/machines/{id}`; `BOOKING`, `/machinery/bookings/{id}` | Booking requests to answer |
| billing | `INVOICE`, `/billing/invoices/{id}` | Still due, invoices to issue |

Also in `shared`: `ApiException` (with `unauthorized()` for 401), `PageResponse`, `BaseRecord`, and `FileStore` (section 4).

## 3. The Java interfaces

Integration writes every module's `api` package, with sample answers behind it (3.10), and merges them first. Each group reviews its own
with its spec, by **Sun 3 January, 23:59 IST**, then replaces the sample class with the real one, one interface at a time.

**Keep your `api` small.** It holds only what another module, or the home page, search and dashboard, need. Everything else is private.

**Three rules for all of them**
- `find` answers empty when the record does not exist or is deleted. It does **not** check who is asking: the module that calls it decides what
  the signed-in person may see.
- Return records, never an entity.
- A broken rule throws `ApiException`, so the person sees the right message whichever module noticed it.

### 3.1 Core (`com.agriplatform.core.api`, Group 5)

```java
package com.agriplatform.core.api;

/** Lowest first, so that a role can be compared with the least one needed. */
public enum Role { VIEWER, STAFF, OWNER }
```
```java
package com.agriplatform.core.api;

import java.util.List;
import java.util.UUID;

/** The person making this request, and the company they are acting for (the X-Company-Id header). */
public interface CurrentUser {

    /** 401 when nobody is signed in. */
    UUID userId();

    String fullName();

    /** Empty for a worker or a platform admin, who belong to no company. */
    List<Membership> companies();

    /** 400 COMPANY_REQUIRED when the request names no company; 403 when the person does not belong to it. */
    UUID companyId();

    /** 403 when the person's role in the chosen company is below this one. */
    void require(Role atLeast);

    /** True for a platform admin (users.platform_admin). It is not a company role. */
    boolean platformAdmin();

    /** 403 FORBIDDEN unless the person is a platform admin. Use it only on read-only audit addresses. */
    void requirePlatformAdmin();

    record Membership(UUID companyId, String companyName, Role role) {}
}
```
```java
package com.agriplatform.core.api;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface Companies {

    Optional<CompanyView> find(UUID companyId);

    enum Kind { BUYER, SELLER, FARM, MACHINE_OWNER }

    record CompanyView(UUID id, String name, Set<Kind> kinds, String city, String state, String country, String pincode) {}
}
```
```java
package com.agriplatform.core.api;

import java.util.Optional;
import java.util.UUID;

/** A person's name, for example a worker's on a job. Email and password never leave Core. */
public interface Users {

    Optional<UserView> find(UUID userId);

    record UserView(UUID id, String fullName) {}
}
```
```java
package com.agriplatform.core.api;

import java.util.UUID;

public interface Notifications {

    /** @param link the page in the React app, for example /orders/orders/{id} */
    void toUser(UUID userId, String title, String body, String link);

    /** To every OWNER and STAFF of the company. */
    void toCompany(UUID companyId, String title, String body, String link);
}
```
```java
package com.agriplatform.core.api;

import java.util.UUID;

public interface ActivityLog {

    /** The person and company come from the request. Example: record("orders", "CONFIRMED", "ORDER", orderId). */
    void record(String module, String action, String recordType, UUID recordId);
}
```

**The platform admin** (Core owns it)
- A yes-or-no column on `users`: `platform_admin BOOLEAN NOT NULL DEFAULT false`. There is no web address to set it; only the sample data
  and the database do.
- It is **read-only**. A module that wants an audit view offers `GET` addresses under `/api/v1/<module>/audit/...`, which call
  `requirePlatformAdmin()` and need no `X-Company-Id`. Billing is the first. Nothing is ever written through an audit address.
- A platform admin belongs to no company, so every other call that needs a company answers as it would for anyone else.

### 3.2 Catalogue (`com.agriplatform.catalogue.api`, Group 7)

```java
package com.agriplatform.catalogue.api;

import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface Products {

    /** Also answers for a HIDDEN product: Orders refuses a new enquiry on one. */
    Optional<ProductView> find(UUID productId);

    enum Status { ACTIVE, HIDDEN }

    record ProductView(UUID id, UUID companyId, String name, String category, String grade, Unit unit,
                       BigDecimal quantityAvailable, long priceMinor, CurrencyCode currency, Status status) {}
}
```

### 3.3 Orders (`com.agriplatform.orders.api`, Group 4)

```java
package com.agriplatform.orders.api;

import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Orders {

    Optional<OrderView> find(UUID orderId);

    enum Status { PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    /** @param paidOn null until the invoice is fully paid; @param createdAt when the order was placed */
    record OrderView(UUID id, String orderNumber, UUID buyerCompanyId, UUID sellerCompanyId, long totalMinor,
                     CurrencyCode currency, Status status, LocalDate paidOn, Instant createdAt, List<Line> lines) {}

    record Line(UUID productId, String productName, BigDecimal quantity, Unit unit, long unitPriceMinor, long lineTotalMinor) {}
}
```
```java
package com.agriplatform.orders.api;

import java.util.UUID;

/** For Logistics only. Every method answers 404 NOT_FOUND for an unknown order id. */
public interface OrderSteps {

    /**
     * Locks the order row until the caller's transaction ends (SELECT ... FOR UPDATE) and answers the order.
     * 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. Call it inside your own transaction, before you save a shipment.
     */
    Orders.OrderView lockConfirmed(UUID orderId);

    /** 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. */
    void markShipped(UUID orderId);

    /** 409 ORDER_NOT_SHIPPED unless the order is SHIPPED. */
    void markDelivered(UUID orderId);
}
```

**How the lock closes the cancel race.** Logistics books a shipment in one transaction: `lockConfirmed`, then save the shipment. Orders'
cancel also locks the order row first. So a cancel that arrives during a booking waits until the booking is saved, and then `OrderCancelled`
finds the shipment and cancels it. The real `lockConfirmed` runs with `@Transactional(propagation = Propagation.MANDATORY)`, so calling it
outside a transaction fails at once.

**Confirming.** Orders saves the order as `CONFIRMED` (and flushes) **before** it sends `OrderConfirmed`, so a listener that calls
`lockConfirmed` in the same transaction sees `CONFIRMED`.

**Notices.** `markShipped` and `markDelivered` send no notification: Logistics tells both companies (3.5). Orders still sends its own
notices for enquiries, quotes, placing, confirming, cancelling and paid.

```java
package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Documents creates its checklist; Logistics may book the shipment at once. */
public record OrderConfirmed(UUID orderId) {}
```
```java
package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Logistics cancels a BOOKED shipment; Billing removes a DRAFT invoice, or refuses if one is ISSUED. */
public record OrderCancelled(UUID orderId) {}
```
```java
package com.agriplatform.orders.api;

import java.time.LocalDate;
import java.util.UUID;

/** Sent by Billing, once, when an invoice becomes PAID. Orders sets paid_on. */
public record InvoicePaid(UUID orderId, UUID invoiceId, LocalDate paidOn) {}
```

### 3.4 Documents (`com.agriplatform.documents.api`, Group 1)

```java
package com.agriplatform.documents.api;

import java.util.List;
import java.util.UUID;

public interface TradeDocuments {

    /** The order's checklist, in the order of document_types. Empty when the order has none yet. */
    List<DocumentView> checklist(UUID orderId);

    enum Status { MISSING, UPLOADED, ACCEPTED, REJECTED }

    /** @param fileName null while MISSING; @param reason set only when REJECTED */
    record DocumentView(UUID id, UUID orderId, String typeCode, String typeName, Status status, String fileName, String reason) {}
}
```

Documents sends no event. It hears `OrderConfirmed`.

### 3.5 Logistics (`com.agriplatform.logistics.api`, Group 2)

```java
package com.agriplatform.logistics.api;

import com.agriplatform.shared.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Shipments {

    Optional<ShipmentView> find(UUID shipmentId);

    /** The order's shipment that is not cancelled. */
    Optional<ShipmentView> findByOrder(UUID orderId);

    enum Status { BOOKED, PICKED_UP, IN_TRANSIT, AT_CUSTOMS, DELIVERED, CANCELLED }

    /**
     * @param pickupOn null until known, as after an automatic booking; @param deliverBy null until a carrier and a pick-up date are set
     * @param weightKg null until the seller enters it
     * @param freightMinor 0 when there is no charge; @param currency always the order's currency
     */
    record ShipmentView(UUID id, UUID orderId, Status status, String pickupCity, String pickupCountry, String deliveryCity,
                        String deliveryCountry, LocalDate pickupOn, LocalDate deliverBy, BigDecimal weightKg,
                        long freightMinor, CurrencyCode currency) {}
}
```
```java
package com.agriplatform.logistics.api;

import com.agriplatform.shared.CurrencyCode;

import java.util.UUID;

/**
 * Sent by Logistics whenever a shipment's freight is set or changes (booked with a charge, carrier chosen or changed, price worked out
 * again), with the full new amount, in the order's currency. Billing hears it in the same transaction. An amount of 0 takes the
 * shipment's charge off again: send it when a shipment with a charge is cancelled by hand.
 */
public record ShipmentCharged(UUID orderId, UUID shipmentId, long amountMinor, CurrencyCode currency) {}
```

- **Booking** happens in one transaction: `OrderSteps.lockConfirmed`, save the shipment, send `ShipmentCharged` if there is a charge. If Billing
  refuses (`INVOICE_ALREADY_ISSUED`, `CURRENCY_MISMATCH`), the whole booking is undone and the person sees Billing's message.
- **Booking by itself** when it hears `OrderConfirmed` is allowed. It runs in the confirm's transaction, so a failed booking undoes the confirm.
- **Dates not known yet.** `pickupOn` and `deliverBy` are `null` until they are known; the manual booking call may leave `deliverBy` empty.
  Once a carrier and a pick-up date are set, `deliverBy` is the pick-up date plus the rate's delivery days. A page must check for `null`
  before it formats either date.
- **Freight set later.** A booking without a carrier has no charge and sends nothing. When the freight is set or changes later, Logistics
  sends `ShipmentCharged` with the new amount in the same transaction; if Billing refuses (the invoice is `ISSUED`), the change is undone.
- **Steps.** A step's `status` is one of the shipment statuses, or `DELAYED` or `DELIVERY_FAILED`, which leave the shipment's status as it
  was. The shipment's own status list does not change. Other modules' pages show a step's `status` as text.
- **Notices.** Logistics tells both companies when the shipment is picked up (the order is `SHIPPED`) and delivered; Orders does not. When
  Logistics cancels a shipment because it heard `OrderCancelled`, it sends no notice: Orders has already told both companies.
- **No codes in notifications.** A one-time code (such as a delivery code) is never put in a notification. If one is used, the buyer
  shows it on the shipment page, it is made fresh and shown once, and only its hash is stored.
- **Complaints** are Logistics' own (tables, a photo through `FileStore`). The seller company's `STAFF` or `OWNER` handle them; there is no new role.
- Carriers, freight rates, complaints and delivery groups are Logistics' own tables, in its spec (section 9).

### 3.6 Manpower (`com.agriplatform.manpower.api`, Group 3)

```java
package com.agriplatform.manpower.api;

import com.agriplatform.shared.CurrencyCode;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Jobs {

    Optional<JobView> find(UUID jobId);

    enum PayPer { DAY, MONTH }

    enum Status { OPEN, CLOSED }

    record JobView(UUID id, UUID companyId, String title, String skill, String city, String state, String country,
                   LocalDate startsOn, LocalDate endsOn, int peopleNeeded, long payMinor, CurrencyCode currency, PayPer payPer,
                   Status status) {}
}
```

Manpower sends no event. How a worker is matched to a job and deployed on it is Manpower's own table, in its spec (sample in section 7).

### 3.7 Machinery (`com.agriplatform.machinery.api`, Group 6)

```java
package com.agriplatform.machinery.api;

import com.agriplatform.shared.CurrencyCode;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Machines {

    Optional<MachineView> find(UUID machineId);

    Optional<BookingView> findBooking(UUID bookingId);

    enum Status { ACTIVE, HIDDEN }

    enum BookingStatus { REQUESTED, ACCEPTED, DECLINED, CANCELLED }

    record MachineView(UUID id, UUID companyId, String name, String type, String condition, String city, String country,
                       long pricePerDayMinor, CurrencyCode currency, Status status) {}

    /** @param totalMinor the price per day times the days, the first and last day both counted */
    record BookingView(UUID id, UUID machineId, UUID renterCompanyId, LocalDate startsOn, LocalDate endsOn, long totalMinor,
                       CurrencyCode currency, BookingStatus status) {}
}
```

Machinery sends no event. Bookings are not invoiced.

### 3.8 Billing (`com.agriplatform.billing.api`, Group 8)

```java
package com.agriplatform.billing.api;

import com.agriplatform.shared.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Invoices {

    Optional<InvoiceView> find(UUID invoiceId);

    /** The order's invoice that is not deleted. */
    Optional<InvoiceView> findByOrder(UUID orderId);

    enum Status { DRAFT, ISSUED }

    enum PaymentStatus { UNPAID, PART_PAID, PAID }

    /** @param paidMinor payments less refunds; @param issuedOn null while DRAFT; @param dueOn null while DRAFT */
    record InvoiceView(UUID id, String invoiceNumber, UUID orderId, UUID sellerCompanyId, UUID buyerCompanyId, long subtotalMinor,
                       BigDecimal taxPercent, long taxMinor, long totalMinor, long paidMinor, CurrencyCode currency,
                       LocalDate issuedOn, LocalDate dueOn, Status status, PaymentStatus paymentStatus) {}
}
```

Billing sends `InvoicePaid` (declared in `orders.api`). It hears `OrderCancelled` and `ShipmentCharged`, so its `package-info.java` allows
`logistics::api`.

**Billing's rules**
- One invoice per order, numbered by `invoice_number` (unique). It is drafted only from a `CONFIRMED`, `SHIPPED` or `DELIVERED` order, never a
  `CANCELLED` one.
- **Tax:** `subtotal_minor` is the sum of the lines, goods and freight. `tax_minor = Amounts.percent(subtotal_minor, tax_percent)`, once, on the
  subtotal. `tax_percent` is stored on the invoice; the sample rate is `5.00`. `total_minor = subtotal_minor + tax_minor`.
- **Cancelling an order:** `OrderCancelled` deletes the order's `DRAFT` invoice (sets `is_deleted`) and drops any charge kept for it. An `ISSUED`
  invoice refuses with 409 `INVOICE_ALREADY_ISSUED`, and the order stays as it was.
- **Freight** (`ShipmentCharged`), heard in the same transaction:
  - a `DRAFT` invoice gets one freight line for the shipment (`description` "Freight", `quantity` 1, `unit` `PIECE`, the amount as unit price
    and line total). It replaces any earlier freight line of that order; an amount of 0 removes it;
  - no invoice yet: Billing keeps the charge and adds the line when the invoice is drafted;
  - an `ISSUED` invoice: 409 `INVOICE_ALREADY_ISSUED`, and the booking is undone;
  - a currency that is not the order's: 409 `CURRENCY_MISMATCH`;
  - hearing the same charge twice changes nothing.
- **Payments** never add up to more than the total (409 `PAYMENT_TOO_LARGE`). Payment status is worked out from payments less refunds.
  When it first becomes `PAID`, Billing sends `InvoicePaid`, once; a later refund does not take it back. So a refund can move the invoice
  back to `PART_PAID` or `UNPAID`, while the order keeps its `paid_on` and `InvoicePaid` is never sent again.
- **Refunds** are Billing's own table (section 9), full amount only. The buyer asks; the seller approves and records it. Each refund
  points to one invoice and one payment and returns that payment in full. There is no separate return-credit record.
- **A company's statement** (as buyer): balance = issued invoices − payments + refunds. For Metro Fresh Traders in the sample:
  1,365,000 − 500,000 + 0 = 865,000 paise still due.
- **Audit:** a platform admin reads every company's invoices and payments through `GET /billing/audit/...` (section 6), read-only.

### 3.9 Events

| Event | Declared in | Sent by | Heard by |
|---|---|---|---|
| `OrderConfirmed(orderId)` | `orders.api` | Orders | Documents (checklist); Logistics (may book at once) |
| `OrderCancelled(orderId)` | `orders.api` | Orders | Logistics, Billing |
| `InvoicePaid(orderId, invoiceId, paidOn)` | `orders.api` | Billing | Orders |
| `ShipmentCharged(orderId, shipmentId, amountMinor, currency)` | `logistics.api` | Logistics | Billing |

- Send with Spring's `ApplicationEventPublisher`; hear with a plain `@EventListener`.
- **It all happens in one transaction.** If the listener fails, the step that caused it is undone too, and the person sees the error. So an
  order is never confirmed without its checklist. Do not use `@Async` or `@TransactionalEventListener`.
- Hearing the same event twice must do no harm: check whether the work is already done.
- An event is declared by the module lower in the picture (`architecture.md`), so no circle forms.

### 3.10 The sample answers, until the real ones are merged

| Interface | What it answers |
|---|---|
| `CurrentUser` | The owner of Metro Fresh Traders. With `X-Company-Id` set to another sample company, that company's owner, so you can play both sides. With `X-Sample-User` set to a sample user's id (section 7), that person: a staff member, a worker or the platform admin |
| `Companies`, `Users`, `Products`, `Orders`, `TradeDocuments`, `Shipments`, `Jobs`, `Machines`, `Invoices` | The sample records in section 7 |
| `OrderSteps` | Checks the step and remembers it until the application restarts. `lockConfirmed` checks only; it locks nothing |
| `Notifications`, `ActivityLog` | Writes a line to the console |
| `SearchProvider`, `SummaryProvider` | Each module's sample records, matched by title |

Each sample class sits inside its module (for example `core/SampleCurrentUser.java`), not in `api/`. **Delete it in the same pull request that
adds the real one**, or the application finds two and does not start. With no `X-Company-Id`, `companyId()` answers `COMPANY_REQUIRED`, as the
real one will. `X-Sample-User` exists only in the sample class and goes with it: it is honoured only in sample mode, by the sample
`CurrentUser`, and never once real sign-in is merged. The sample companies' states and pincodes and the products'
category (`Pulses`) and grade (`A`) are invented to fill the records.

## 4. Files (Documents, Catalogue, Machinery, Logistics)

One shared store, so four groups do not write four.

```java
package com.agriplatform.shared;

import java.io.InputStream;

public interface FileStore {

    /** Checks the type and size, saves the file under a new name, and answers its key. */
    String save(String module, String contentType, long size, InputStream content);

    /** 404 when there is no such file. */
    StoredFile open(String fileKey);

    record StoredFile(String contentType, long size, InputStream content) {}
}
```

- PDF, PNG and JPEG only, at most 5 MB. Otherwise 400 with `FILE_TYPE` or `FILE_TOO_LARGE`.
- Files live in a local folder that is not in git. The key is made by the application; the person's own file name is only kept as text
  (`file_name`), never used as a path.
- **Send** as `multipart/form-data`, in a part called `file`. It is the one kind of request that is not JSON.
- **Read** through your own module's address, such as `GET /api/v1/documents/trade-documents/{id}/file`, after you have checked that the person may see it.
- **In the frontend**, `shared/api.ts` has the three file calls, with the token and the chosen company: `upload(path, file)` sends the
  `file` part and answers the JSON (it refuses over 5 MB or another type before sending); `download(path)` answers a `Blob`;
  `objectUrl(path)` answers an address for `<img src>` or a link, which the caller frees with `URL.revokeObjectURL`. A plain link or
  `<img src="/api/v1/...">` cannot carry the token, so never use one for a file.

## 5. Sign-in

| Call | Send | Answer |
|---|---|---|
| `POST /api/v1/core/login` | `{ "email", "password" }` | `{ "token", "user": { "id", "fullName", "email", "platformAdmin" }, "companies": [ { "companyId", "companyName", "role" } ] }` |
| `GET /api/v1/core/me` | the token | the same, without `token` |

- A wrong email and a wrong password give the same answer: 401 `WRONG_SIGN_IN`.
- **Signing up:** `POST /api/v1/core/register` with `{ "fullName", "email", "password" }` answers like `login`, with no companies yet and
  `platformAdmin` false. An email already in use answers 409 `EMAIL_TAKEN`.
- Every address needs a token except `login` and `register`. **Core checks it for everyone**, in one place in front of all controllers;
  no other module reads the token.
- What is inside the token is Group 5's choice. To everyone else it is just text.
- In the frontend, `shared/api.ts` adds the token and the chosen company to every call, and a 401 opens the sign-in page. **Pages never do this
  themselves.** The sign-in page is `/core/sign-in` (Group 5), opened with `?next=` the page to return to. After a good sign-in, call
  `session.signedIn(token, companyIds)`; a person with more than one company chooses with `session.chooseCompany(id)`. A 401 from `login` or
  `register` is a wrong password, not a lost sign-in, so it does not open the page.

## 6. Web addresses

All start with `/api/v1`. **The mockup answers every `GET` below from the sample records** (section 7), so each module's page shows
something from the first day. The steps (`POST`, `PUT`) are for the group to build. A module may add more addresses of its own.

A list answers `PageResponse` of the record named in the table, in JSON (`camelCase`). A detail answers one such record, plus what the
table adds. A module may add fields to its answers; it may not remove these.

| Address | Built by | Answers | Used by |
|---|---|---|---|
| `GET /core/me` | Core | section 5 | everyone |
| `GET /core/companies?q=`, `GET /core/companies/{id}` | Core | `CompanyView` | everyone, to show a company's name |
| `GET /core/notifications` | Core | `{ id, title, body, link, readAt, createdAt }` | the menu |
| `GET /catalogue/products?q=&category=&companyId=`, `GET /catalogue/products/{id}` | Catalogue | `ProductView` | Orders, for a new enquiry |
| `GET /catalogue/sellers/{companyId}` | Catalogue | `{ companyId, about, regionsServed }`; `regionsServed` is a list of texts (`List<String>` in Java, `string[]` in JSON) | the product page |
| `GET /orders/enquiries?status=`, `GET /orders/enquiries/{id}` | Orders | `{ id, productId, productName, buyerCompanyId, sellerCompanyId, quantity, unit, message, status, createdAt }` | Orders' own pages |
| `POST /orders/enquiries` with `{ "productId", "quantity", "unit", "message" }` | Orders | the enquiry | Catalogue's "Ask for a price" button |
| `GET /orders/orders?status=`, `GET /orders/orders/{id}` | Orders | `OrderView` | Documents, Logistics, Billing |
| `GET /documents/document-types` | Documents | `{ id, code, name, appliesWhen }` | Documents' own pages |
| `GET /documents/trade-documents?orderId=&status=`, `GET /documents/trade-documents/{id}` | Documents | `DocumentView` | the order page |
| `GET /logistics/shipments?orderId=&status=`, `GET /logistics/shipments/{id}` | Logistics | `ShipmentView`; the detail adds `steps: [ { status, place, happenedAt, note } ]` | the order page |
| `GET /manpower/jobs?q=&country=&status=`, `GET /manpower/jobs/{id}` | Manpower | `JobView` | the home page |
| `GET /manpower/workers?skill=&country=`, `GET /manpower/workers/{id}` | Manpower | `{ id, userId, fullName, skills, languages, city, state, country, availableFrom, availableTo }` | Manpower's own pages |
| `GET /machinery/machines?q=&country=`, `GET /machinery/machines/{id}` | Machinery | `MachineView` | the home page |
| `GET /machinery/bookings?machineId=&status=`, `GET /machinery/bookings/{id}` | Machinery | `BookingView` | Machinery's own pages |
| `GET /billing/invoices?orderId=&paymentStatus=`, `GET /billing/invoices/{id}` | Billing | `InvoiceView`; the detail adds `lines: [ { description, quantity, unit, unitPriceMinor, lineTotalMinor } ]` and `payments: [ { id, amountMinor, currency, paidOn, method, reference } ]` | the order page |
| `GET /billing/statement` | Billing | `{ companyId, currency, invoicedMinor, paidMinor, refundedMinor, balanceMinor }` for the chosen company | Billing's own pages |
| `GET /billing/audit/invoices?companyId=`, `GET /billing/audit/invoices/{id}` | Billing | as `/billing/invoices`, for every company; platform admin only | the platform admin |
| `GET /integration/search?q=` | Integration | `{ groups: [ { module, hits: [ Hit ] } ] }`: at least 2 characters (shorter answers no groups), the top 5 hits per module | the search box |
| `GET /integration/dashboard` | Integration | `{ groups: [ { module, figures: [ Figure ] } ] }` | the home page |

The order page shows its papers, shipment and invoice by asking those addresses from the browser. The Orders **backend** never calls those
modules: that would make a circle.

**Who sees what in a list:** the chosen company's records (as buyer, seller, owner or renter). A worker, with no company, sees open jobs,
machines and products, and their own profile. Someone else's record answers 404.

**The steps**
- Orders: `POST /orders/enquiries/{id}/quotes`, `/orders/quotes/{id}/accept` (answers the new order), `/orders/quotes/{id}/decline`,
  `/orders/orders/{id}/confirm`, `/orders/orders/{id}/cancel`.
- Documents: `POST /documents/trade-documents/{id}/file` (the file), `/documents/trade-documents/{id}/accept`, `/documents/trade-documents/{id}/reject`
  with `{ "reason" }`.
- Logistics: `POST /logistics/shipments` with `{ "orderId", "pickupOn", "deliverBy", "weightKg" }`; `POST /logistics/shipments/{id}/steps`
  with `{ "status", "place", "note" }`, or one address per step (such as `/logistics/shipments/{id}/pick-up`), as Logistics chooses: no
  other module calls them.
- Machinery: `POST /machinery/machines/{id}/bookings` with `{ "startsOn", "endsOn" }`; `/machinery/bookings/{id}/accept`, `/decline`, `/cancel`.
- Billing: `POST /billing/invoices` with `{ "orderId" }` (drafts it), `/billing/invoices/{id}/issue`, `/billing/invoices/{id}/payments` with
  `{ "amountMinor", "paidOn", "method", "reference" }`.

**Small rules**
- A filter has the field's name (`?status=`, `?country=`). Free text is `?q=`. Lists are newest first.
- `PUT` sends the whole record, not only what changed. A status never changes by `PUT`, only by its step.
- An empty field is sent as `null`, not left out.
- Pages in the app follow the addresses: `/orders/orders/{id}`, `/logistics/shipments/{id}`. Use these in notifications, search hits and summaries.

**Error codes other groups will meet**

| Code | Status | When |
|---|---|---|
| `VALIDATION_ERROR` | 400 | A field is missing or wrong |
| `BAD_VALUE` | 400 | A value in the address or a filter cannot be read, such as an id that is not a UUID or an unknown status |
| `BAD_BODY` | 400 | The request body cannot be read: not JSON, or a field of the wrong type |
| `COMPANY_REQUIRED` | 400 | The call needs `X-Company-Id` |
| `UNIT_MISMATCH` | 400 | The unit is not the product's unit |
| `FILE_TYPE`, `FILE_TOO_LARGE` | 400 | A file that is not PDF, PNG or JPEG, or is over 5 MB |
| `UNAUTHORIZED` | 401 | No token, or it has run out |
| `WRONG_SIGN_IN` | 401 | Wrong email or password |
| `FORBIDDEN` | 403 | The role is too low, not your company, or an audit address for someone who is not a platform admin |
| `NOT_FOUND` | 404 | No such record, or not yours; also an unknown order id in `OrderSteps` |
| `EMAIL_TAKEN` | 409 | Signing up with an email that is in use |
| `PRODUCT_NOT_ACTIVE` | 409 | An enquiry on a hidden product |
| `QUOTE_EXPIRED` | 409 | Accepting after `valid_until` |
| `ORDER_NOT_CONFIRMED`, `ORDER_NOT_SHIPPED` | 409 | The order is not at the step needed |
| `INVOICE_ALREADY_ISSUED` | 409 | Cancelling an order, or adding freight, once its invoice is issued |
| `CURRENCY_MISMATCH` | 409 | A freight charge in a currency that is not the order's |
| `ALREADY_BOOKED` | 409 | The machine is taken on those days, or the order already has a shipment |
| `PAYMENT_TOO_LARGE` | 409 | More than is still due |

These keep their names. **Any new code of your own starts with your module's name**, such as `LOGISTICS_SHIPMENT_NOT_BOOKED` (section 9).

## 7. Sample records with fixed ids

Everyone loads the same ids, so that one group's records point to another's. **The pattern:** `0000000G-0000-4000-8000-00000000TTNN`, where `G` is the group,
`TT` the table and `NN` the record. Use it for your other sample rows too, your own tables included.

| Record | Id |
|---|---|
| **Users** (Core, table 01) | |
| Owner of Sunny Steppe Farm, `owner.farm@example.com` | `00000005-0000-4000-8000-000000000101` |
| Staff of Sunny Steppe Farm, `staff.farm@example.com` | `00000005-0000-4000-8000-000000000102` |
| Owner of Metro Fresh Traders, `owner.metro@example.com` | `00000005-0000-4000-8000-000000000103` |
| Staff of Metro Fresh Traders, `staff.metro@example.com` | `00000005-0000-4000-8000-000000000104` |
| Owner of Steppe Machines, `owner.machines@example.com` | `00000005-0000-4000-8000-000000000105` |
| Staff of Steppe Machines, `staff.machines@example.com` | `00000005-0000-4000-8000-000000000106` |
| Workers, `worker1@example.com` to `worker3@example.com`, named "Sample Worker 1" to "Sample Worker 3" | `00000005-0000-4000-8000-000000000107` to `...0109` |
| Platform admin, `admin@example.com`, named "Platform Admin", `platform_admin` true, in no company | `00000005-0000-4000-8000-000000000110` |
| **Companies** (Core, table 02) | |
| Sunny Steppe Farm | `00000005-0000-4000-8000-000000000201` |
| Metro Fresh Traders | `00000005-0000-4000-8000-000000000202` |
| Steppe Machines | `00000005-0000-4000-8000-000000000203` |
| **Products** (Catalogue, table 01), all Sunny Steppe Farm's, in KG and INR | |
| Yellow peas, 2,500 paise a KG, 20,000 KG available, `ACTIVE` | `00000007-0000-4000-8000-000000000101` |
| Green lentils, 3,200 paise a KG, 8,000 KG available, `ACTIVE` | `00000007-0000-4000-8000-000000000102` |
| Chickpeas, 2,800 paise a KG, 5,000 KG available, `ACTIVE` | `00000007-0000-4000-8000-000000000103` |
| Buckwheat, 4,100 paise a KG, 1,000 KG available, `HIDDEN` | `00000007-0000-4000-8000-000000000104` |
| **Seller profile** (Catalogue, table 03): Sunny Steppe Farm, serving India | `00000007-0000-4000-8000-000000000301` |
| **Enquiries** (Orders, table 01), all from Metro Fresh to Sunny Steppe | |
| 500 KG of yellow peas, `CLOSED` (became `ORD-000001`) | `00000004-0000-4000-8000-000000000101` |
| 1,000 KG of green lentils, `CLOSED` (became `ORD-000002`) | `00000004-0000-4000-8000-000000000102` |
| 2,000 KG of chickpeas, `OPEN`, waiting for a quote | `00000004-0000-4000-8000-000000000103` |
| **Quotes** (Orders, table 02) | |
| 2,500 paise a KG, `ACCEPTED` (the yellow peas enquiry) | `00000004-0000-4000-8000-000000000201` |
| 3,200 paise a KG, `ACCEPTED` (the green lentils enquiry) | `00000004-0000-4000-8000-000000000202` |
| **Orders** (Orders, table 03) | |
| `ORD-000001`: 500 KG of yellow peas, `DELIVERED`, created `2026-12-01T06:30:00Z` | `00000004-0000-4000-8000-000000000301` |
| `ORD-000002`: 1,000 KG of green lentils, `CONFIRMED`, created `2026-12-28T05:30:00Z` | `00000004-0000-4000-8000-000000000302` |
| **Order lines** (Orders, table 04): `ORD-000001`'s; `ORD-000002`'s | `00000004-0000-4000-8000-000000000401`, `...0402` |
| **Document types** (Documents, table 01) | |
| `PACKING_LIST`, Packing list, `ALWAYS` | `00000001-0000-4000-8000-000000000101` |
| `CERTIFICATE_OF_ORIGIN`, Certificate of origin, `CROSS_BORDER` | `00000001-0000-4000-8000-000000000102` |
| `PLANT_HEALTH_CERTIFICATE`, Plant health certificate, `CROSS_BORDER` | `00000001-0000-4000-8000-000000000103` |
| `EXPORT_DECLARATION`, Export declaration, `CROSS_BORDER` | `00000001-0000-4000-8000-000000000104` |
| `IMPORT_DECLARATION`, Import declaration, `CROSS_BORDER` | `00000001-0000-4000-8000-000000000105` |
| **Trade documents** (Documents, table 02), one per type, in the order above | |
| `ORD-000001`'s five, all `ACCEPTED` | `00000001-0000-4000-8000-000000000201` to `...0205` |
| `ORD-000002`'s five: the packing list `UPLOADED`, the other four `MISSING` | `00000001-0000-4000-8000-000000000206` to `...0210` |
| **Shipment** (Logistics, table 01): `ORD-000001`, Krasnodar (RU, 350000) to Noida (IN, 201301), pick up `2026-12-05`, deliver by `2026-12-20`, 500 KG, freight 50,000 paise INR, `DELIVERED` | `00000002-0000-4000-8000-000000000101` |
| **Its steps** (Logistics, table 02): `BOOKED` 3 Dec, `PICKED_UP` 5 Dec, `IN_TRANSIT` 6 Dec, `AT_CUSTOMS` 12 Dec, `IN_TRANSIT` 14 Dec, `DELIVERED` 18 Dec 2026 | `00000002-0000-4000-8000-000000000201` to `...0206` |
| **Jobs** (Manpower, table 01), Sunny Steppe Farm's, in Krasnodar, Krasnodar Krai, RU, `OPEN`, in RUB | |
| Tractor driver, skill "Tractor driving", 2 people, 1 Mar to 31 Aug 2027, 4,000,000 kopecks a `MONTH` | `00000003-0000-4000-8000-000000000101` |
| Harvest helper, skill "Harvesting", 5 people, 1 Jul to 30 Sep 2027, 150,000 kopecks a `DAY` | `00000003-0000-4000-8000-000000000102` |
| **Worker profiles** (Manpower, table 02), all in India | |
| Sample Worker 1 (user `...0107`): Tractor driving, Harvesting; Hindi, English; Ludhiana, Punjab; free 15 Feb to 31 Dec 2027 | `00000003-0000-4000-8000-000000000201` |
| Sample Worker 2 (user `...0108`): Harvesting; Hindi; Lucknow, Uttar Pradesh; free 1 Jun to 31 Oct 2027 | `00000003-0000-4000-8000-000000000202` |
| Sample Worker 3 (user `...0109`): Irrigation, Harvesting; Hindi, Russian; Noida, Uttar Pradesh; free 1 Apr to 30 Sep 2027 | `00000003-0000-4000-8000-000000000203` |
| **Deployment** (Manpower's own table 03, named in its spec): Sample Worker 1 on the tractor driver job, 1 Mar to 31 Aug 2027 | `00000003-0000-4000-8000-000000000301` |
| **Machines** (Machinery, table 01), Steppe Machines', in Krasnodar, RU, `ACTIVE`, in RUB | |
| Tractor, 80 hp, type "Tractor", condition "Good", 900,000 kopecks a day | `00000006-0000-4000-8000-000000000101` |
| Combine harvester, type "Combine", condition "Good", 2,500,000 kopecks a day | `00000006-0000-4000-8000-000000000102` |
| **Machine bookings** (Machinery, table 03), renter Sunny Steppe Farm | |
| The tractor, 1 to 5 Mar 2027 (5 days), 4,500,000 kopecks, `ACCEPTED` | `00000006-0000-4000-8000-000000000301` |
| The combine harvester, 15 to 20 Jul 2027 (6 days), 15,000,000 kopecks, `REQUESTED` | `00000006-0000-4000-8000-000000000302` |
| **Invoice** (Billing, table 01): `INV-000001` for `ORD-000001`, tax 5.00%, `ISSUED` 20 Dec 2026, due 19 Jan 2027, `PART_PAID` | `00000008-0000-4000-8000-000000000101` |
| **Its lines** (Billing, table 02): yellow peas, 500 KG at 2,500; Freight, 1 `PIECE` at 50,000 | `00000008-0000-4000-8000-000000000201`, `...0202` |
| **Payment** (Billing, table 03): 500,000 paise on 22 Dec 2026, `SAMPLE_UPI`, reference `SAMPLE-UPI-0001` | `00000008-0000-4000-8000-000000000301` |

Every sample person signs in with the password `sample1234`. It is for invented people on your own computer only.

**The money, so that every group gets the same answer**

| | `ORD-000001` | `ORD-000002` |
|---|---|---|
| Order total (no tax) | 1,250,000 paise | 3,200,000 paise |
| Freight, from the shipment | 50,000 | no shipment yet |
| Invoice subtotal | 1,300,000 | no invoice yet; with no freight it would be 3,200,000 |
| Tax, 5% of the subtotal | 65,000 | (160,000) |
| Invoice total | 1,365,000 | (3,360,000) |
| Paid so far | 500,000 | |
| Still due | 865,000 (`PART_PAID`) | |

The machine booking (4,500,000 kopecks) and the jobs' pay are shown, never invoiced.

**`ORD-000001` is the whole story** (catalogue, quote, confirm, checklist, shipment with freight, customs, invoice, part payment): use it
for examples and for the 11 January test. `ORD-000002` waits at `CONFIRMED`, with no shipment and no invoice, so that Documents, Logistics
and Billing have something to work on from the first day. The sample loader sends no events, so nothing books it by itself.

**How it loads:** each module has one class that adds its own rows when the application starts with `app.sample-data=true` (on for your computer, off in tests), and
skips a row that is already there. It does not send events. Never put sample rows in a Flyway file. How the sample documents' files appear is
Group 1's choice; one small PDF saved through `FileStore` at start is enough.

## 8. What the build checks

| Check | From |
|---|---|
| Module borders, and no circles | already on |
| Every web address starts with `/api/v1/<its own module>/` | with this page |
| A list is answered as `PageResponse`, never a bare list | with this page |
| Every table has `id`, `is_deleted`, `created_at`, `updated_at` | with this page |
| No foreign key to another module's table | with this page |
| Money is a `long`; no `float` or `double` anywhere | with this page |
| Every module except Integration has a `SearchProvider` and a `SummaryProvider` | sample ones now; real ones by Fri 8 January |

The application also shows its real web addresses on a page, http://localhost:8090/swagger-ui.html (springdoc), made from the code;
the same as JSON at http://localhost:8090/v3/api-docs. Look there before asking another group.

## 9. Changing a contract

### What your group decides on its own

Write it in your own spec. Nobody else needs to agree.
- **Tables only your module reads or writes.** They are listed in your spec, not in `shared-data-model.md`. Examples: Logistics' carriers,
  freight rates, complaints and delivery groups; Billing's refunds; Manpower's deployments.
- **Your own error codes**, starting with your module's name: `LOGISTICS_SHIPMENT_NOT_BOOKED`, `BILLING_REFUND_NOT_ALLOWED`.
- **Who may do what inside your own pages**, using the company roles that exist (`VIEWER`, `STAFF`, `OWNER`).
- **Using the shared pieces as they are:** `FileStore`, `ApiException`, `PageResponse`, `Amounts`.
- More web addresses of your own, and more fields in your own answers.

### What needs Integration's yes

- Anything another module reads or calls: a field in your `api` records, a method, a web address another group's page uses.
- A new event.
- A new company role or platform role.
- The shared files: `pom.xml`, `package.json`, `backend/.../shared/*`, `frontend/src/shared/*`, the build workflow.

### How

1. Open a pull request on this page, or on `shared-data-model.md`, and change the Java in the same pull request.
2. **Adding** a field or a method needs the owning group and Integration.
3. **Renaming, removing or changing the meaning** also needs a yes from every group that uses it. Section 7 of `shared-data-model.md` lists them.
4. Say it in the smithy, on the "Shared data model and API rules" task.
