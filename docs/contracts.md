# Contracts between modules

*AI-written draft, 27 December 2026. **Open for comments until Wed 30 December; final once Prateek merges it into `main`**, together with draft 6 of
`shared-data-model.md`. That page says who owns what and the rules; this page gives the exact names and types.*

**Find your part:** everyone reads sections 1, 2 and 6. Then: Core section 3.1, Catalogue 3.2, Orders 3.3. If you upload files, section 4.

## 1. Column types

| What | PostgreSQL | Java | JSON |
|---|---|---|---|
| Id, and any `..._id` | `UUID` | `UUID` | text |
| Money, `..._minor` | `BIGINT` | `long` | whole number |
| Currency | `VARCHAR(3)` | `CurrencyCode` | `"INR"`, `"RUB"` |
| Quantity, weight | `NUMERIC(14,3)` | `BigDecimal` | number |
| Unit | `VARCHAR(10)` | `Unit` | `"KG"` |
| Tax percent | `NUMERIC(5,2)` | `BigDecimal` | number |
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
accepting a booking, the invoice before adding a payment, the quote before accepting it, the order before moving it a step.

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

Already there: `ApiException` (with `unauthorized()` for 401), `PageResponse`, `BaseRecord`, `SearchProvider`, `SummaryProvider`, and the three
above. Being added: `FileStore` (section 4).

## 3. The Java interfaces

Integration writes these three packages, with sample answers behind them, and merges them first. Groups 5, 7 and 4 review theirs, then
replace the sample class with the real one, one interface at a time. **Nobody else needs an `api/` interface:** Documents, Logistics,
Manpower, Machinery and Billing offer only `SearchProvider` and `SummaryProvider`.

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

    /** Empty for a worker, who belongs to no company. */
    List<Membership> companies();

    /** 400 COMPANY_REQUIRED when the request names no company; 403 when the person does not belong to it. */
    UUID companyId();

    /** 403 when the person's role in the chosen company is below this one. */
    void require(Role atLeast);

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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Orders {

    Optional<OrderView> find(UUID orderId);

    enum Status { PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    /** @param paidOn null until the invoice is fully paid */
    record OrderView(UUID id, String orderNumber, UUID buyerCompanyId, UUID sellerCompanyId, long totalMinor,
                     CurrencyCode currency, Status status, LocalDate paidOn, List<Line> lines) {}

    record Line(UUID productId, String productName, BigDecimal quantity, Unit unit, long unitPriceMinor, long lineTotalMinor) {}
}
```
```java
package com.agriplatform.orders.api;

import java.util.UUID;

/** For Logistics only. */
public interface OrderSteps {

    /** 409 ORDER_NOT_CONFIRMED unless the order is CONFIRMED. */
    void markShipped(UUID orderId);

    /** 409 ORDER_NOT_SHIPPED unless the order is SHIPPED. */
    void markDelivered(UUID orderId);
}
```
```java
package com.agriplatform.orders.api;

import java.util.UUID;

/** Sent by Orders. Documents creates its checklist. */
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

### 3.4 Events

- Send with Spring's `ApplicationEventPublisher`; hear with a plain `@EventListener`.
- **It all happens in one transaction.** If the listener fails, the step that caused it is undone too, and the person sees the error. So an
  order is never confirmed without its checklist. Do not use `@Async` or `@TransactionalEventListener`.
- Hearing the same event twice must do no harm: check whether the work is already done.

### 3.5 The sample answers, until the real ones are merged

| Interface | What it answers |
|---|---|
| `CurrentUser` | The owner of Metro Fresh Traders. With `X-Company-Id` set to another sample company, that company's owner, so you can play both sides |
| `Companies`, `Products`, `Orders` | The sample records in section 7 |
| `OrderSteps` | Checks the step and remembers it until the application restarts |
| `Notifications`, `ActivityLog` | Writes a line to the console |

Each sample class sits inside its module (for example `core/SampleCurrentUser.java`), not in `api/`. **Delete it in the same pull request that
adds the real one**, or the application finds two and does not start. With no `X-Company-Id`, `companyId()` answers `COMPANY_REQUIRED`, as the
real one will. The sample companies' states and pincodes and the products' category (`Pulses`) and grade (`A`) are invented to fill the records.

## 4. Files (Documents, Catalogue, Machinery)

One shared store, so three groups do not write three.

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

## 5. Sign-in

| Call | Send | Answer |
|---|---|---|
| `POST /api/v1/core/login` | `{ "email", "password" }` | `{ "token", "user": { "id", "fullName", "email" }, "companies": [ { "companyId", "companyName", "role" } ] }` |
| `GET /api/v1/core/me` | the token | the same, without `token` |

- A wrong email and a wrong password give the same answer: 401 `WRONG_SIGN_IN`.
- **Signing up:** `POST /api/v1/core/register` with `{ "fullName", "email", "password" }` answers like `login`, with no companies yet. An email already in use answers
  409 `EMAIL_TAKEN`.
- Every address needs a token except `login` and `register`. **Core checks it for everyone**, in one place in front of all controllers;
  no other module reads the token.
- What is inside the token is Group 5's choice. To everyone else it is just text.
- In the frontend, `shared/api.ts` adds the token and the chosen company to every call, and a 401 opens the sign-in page. **Pages never do this
  themselves.** The sign-in page is `/core/sign-in` (Group 5), opened with `?next=` the page to return to. After a good sign-in, call
  `session.signedIn(token, companyIds)`; a person with more than one company chooses with `session.chooseCompany(id)`. A 401 from `login` or
  `register` is a wrong password, not a lost sign-in, so it does not open the page.

## 6. Web addresses

Your own module's addresses are yours to design, within section 6 of `shared-data-model.md`. These are fixed now, because another group's screen uses them:

| Address | Built by | Used by |
|---|---|---|
| `GET /core/companies/{id}` | Core | everyone, to show a company's name |
| `GET /catalogue/products`, `GET /catalogue/products/{id}` | Catalogue | Orders, for a new enquiry |
| `POST /orders/enquiries` with `{ "productId", "quantity", "unit", "message" }` | Orders | Catalogue's "Ask for a price" button |
| `GET /orders/orders?status=CONFIRMED`, `GET /orders/orders/{id}` | Orders | Documents, Logistics, Billing |
| `GET /documents/trade-documents?orderId=` | Documents | the order page |
| `GET /logistics/shipments?orderId=` | Logistics | the order page |
| `GET /billing/invoices?orderId=` | Billing | the order page |

All start with `/api/v1`. The order page shows its papers, shipment and invoice by asking those addresses from the browser. The Orders **backend** never
calls those modules: that would make a circle.

**The steps in Orders:** `POST /orders/enquiries/{id}/quotes`, `/orders/quotes/{id}/accept` (answers the new order), `/orders/quotes/{id}/decline`,
`/orders/orders/{id}/confirm`, `/orders/orders/{id}/cancel`.

**Small rules**
- A filter has the field's name (`?status=`, `?country=`). Free text is `?q=`. Lists are newest first.
- `PUT` sends the whole record, not only what changed. A status never changes by `PUT`, only by its step.
- An empty field is sent as `null`, not left out.
- Pages in the app follow the addresses: `/orders/orders/{id}`, `/logistics/shipments/{id}`. Use these in notifications, search hits and summaries.

**Error codes other groups will meet**

| Code | Status | When |
|---|---|---|
| `VALIDATION_ERROR` | 400 | A field is missing or wrong |
| `COMPANY_REQUIRED` | 400 | The call needs `X-Company-Id` |
| `UNIT_MISMATCH` | 400 | The unit is not the product's unit |
| `UNAUTHORIZED` | 401 | No token, or it has run out |
| `FORBIDDEN` | 403 | The role is too low, or not your company |
| `NOT_FOUND` | 404 | No such record, or not yours |
| `EMAIL_TAKEN` | 409 | Signing up with an email that is in use |
| `PRODUCT_NOT_ACTIVE` | 409 | An enquiry on a hidden product |
| `QUOTE_EXPIRED` | 409 | Accepting after `valid_until` |
| `ORDER_NOT_CONFIRMED`, `ORDER_NOT_SHIPPED` | 409 | The order is not at the step needed |
| `INVOICE_ISSUED` | 409 | Cancelling an order that already has an issued invoice |
| `ALREADY_BOOKED` | 409 | The machine is taken on those days, or the order already has a shipment |
| `PAYMENT_TOO_LARGE` | 409 | More than is still due |

## 7. Sample records with fixed ids

Everyone loads the same ids, so that one group's records point to another's. **The pattern:** `0000000G-0000-4000-8000-00000000TTNN`, where `G` is the group,
`TT` the table and `NN` the record. Use it for your other sample rows too.

| Record | Id |
|---|---|
| **Users** (Core, table 01) | |
| Owner of Sunny Steppe Farm, `owner.farm@example.com` | `00000005-0000-4000-8000-000000000101` |
| Staff of Sunny Steppe Farm, `staff.farm@example.com` | `00000005-0000-4000-8000-000000000102` |
| Owner of Metro Fresh Traders, `owner.metro@example.com` | `00000005-0000-4000-8000-000000000103` |
| Staff of Metro Fresh Traders, `staff.metro@example.com` | `00000005-0000-4000-8000-000000000104` |
| Owner of Steppe Machines, `owner.machines@example.com` | `00000005-0000-4000-8000-000000000105` |
| Staff of Steppe Machines, `staff.machines@example.com` | `00000005-0000-4000-8000-000000000106` |
| Workers, `worker1@example.com` to `worker3@example.com` | `00000005-0000-4000-8000-000000000107` to `...0109` |
| **Companies** (Core, table 02) | |
| Sunny Steppe Farm | `00000005-0000-4000-8000-000000000201` |
| Metro Fresh Traders | `00000005-0000-4000-8000-000000000202` |
| Steppe Machines | `00000005-0000-4000-8000-000000000203` |
| **Products** (Catalogue, table 01) | |
| Yellow peas, 2,500 paise a KG, 20,000 KG available | `00000007-0000-4000-8000-000000000101` |
| Green lentils, 3,200 paise a KG, 8,000 KG available | `00000007-0000-4000-8000-000000000102` |
| **Orders** (Orders, table 03) | |
| `ORD-000001`: 500 KG of yellow peas, `DELIVERED` | `00000004-0000-4000-8000-000000000301` |
| `ORD-000002`: 1,000 KG of green lentils, `CONFIRMED` | `00000004-0000-4000-8000-000000000302` |

Every sample person signs in with the password `sample1234`. It is for invented people on your own computer only.

**The money, so that every group gets the same answer**

| | `ORD-000001` | `ORD-000002` |
|---|---|---|
| Order total | 1,250,000 paise | 3,200,000 paise |
| Tax, 5% | 62,500 | 160,000 |
| Invoice total | 1,312,500 | 3,360,000 |
| Paid so far | 500,000 | no invoice yet |
| Still due | 812,500 (`PART_PAID`) | |

`ORD-000002` waits at `CONFIRMED` so that Documents, Logistics and Billing have something to work on from the first day.

**How it loads:** each module has one class that adds its own rows when the application starts with `app.sample-data=true` (on for your computer, off in tests), and
skips a row that is already there. It does not send events. Never put sample rows in a Flyway file.

## 8. What the build checks

| Check | From |
|---|---|
| Module borders, and no circles | already on |
| Every web address starts with `/api/v1/<its own module>/` | with this page |
| A list is answered as `PageResponse`, never a bare list | with this page |
| Every table has `id`, `is_deleted`, `created_at`, `updated_at` | with this page |
| No foreign key to another module's table | with this page |
| Money is a `long`; no `float` or `double` anywhere | with this page |
| Every module except Core and Integration has a `SearchProvider` and a `SummaryProvider` | 8 January |

The application also shows its real web addresses on a page, `/swagger-ui.html`, made from the code. Look there before asking another group.

## 9. Changing a contract

1. Open a pull request on this page, or on `shared-data-model.md`, and change the Java in the same pull request.
2. **Adding** a field or a method needs the owning group and Integration.
3. **Renaming, removing or changing the meaning** also needs a yes from every group that uses it. Section 7 of `shared-data-model.md` lists them.
4. Say it in the smithy, on the "Shared data model and API rules" task.
