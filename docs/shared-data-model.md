# Shared data model and API rules (draft 7)

*AI-written draft, 1 January 2027. **Open for comments until Sun 3 January, 23:59 IST; final once Prateek merges it into `main`.** What each
group changes in its spec is in section 11.*

**The exact Java interfaces, column types, sample ids and error codes are in [`contracts.md`](contracts.md).**

**What changed in draft 7**
- Every module has a small `api` package, and every module, Core too, offers search and dashboard figures (section 7).
- **The group rule:** a table only your module uses is yours, written in your spec, not on this page (section 7, "What a group decides").
- Orders: `createdAt` on the order; Logistics locks the order while booking, so a cancel cannot slip in between (section 5).
- Freight goes on the invoice: Logistics sends `ShipmentCharged`, Billing adds a line while the invoice is `DRAFT` (section 5).
- Tax is 5% of the invoice subtotal, stored on the invoice (`tax_percent` moved from `invoice_lines` to `invoices`).
- A read-only platform admin, owned by Core (`users.platform_admin`). Billing offers the first audit view.
- Refunds are Billing's own table; a statement's balance is invoices − payments + refunds.
- `shipments` has `freight_minor` and `currency`. Branches are `<github-username>/<short-topic>`. New dates (section 7).

One product, the Agri Platform, built by eight groups. The whole product is in `product.md`. This page fixes only what the groups
share. The picture is in `architecture.md`, and each module's page in `docs/modules/`. Each group designs the inside of its own module in its spec.

## 1. Five ground rules

1. **One owner per table.** Only the owning module reads or writes its tables in code. Everyone else calls that module's Java
   interface (section 7). One database does not mean shared tables.
2. **Point, don't copy.** Store another module's record by its id, with no database foreign key to its table. The one exception is a snapshot (section 5).
3. **Sample data only.** No real people, companies, payments or documents, and nothing from any live app.
4. **No AI features in the product.**
5. **This page lives in the repository.** To change it, open a pull request on it, so every group sees it. Code follows only
   after it is merged.

## 2. Conventions for every table

| Thing | Rule |
|---|---|
| Id | `id`, a UUID created by the application |
| Names | Tables plural, `snake_case`; JSON fields `camelCase` |
| Time | `created_at`, `updated_at` in UTC; show Indian time on screen |
| Date only | `YYYY-MM-DD` |
| Money | Whole number of paise or kopecks in `..._minor`, plus `currency` (`INR` or `RUB`). Never a decimal or float. One record has one currency; nothing is converted |
| Quantity | Decimal with 3 places, plus `unit`: `KG`, `TONNE`, `LITRE`, `PIECE`, `BAG` |
| Status | Upper-case text from a fixed list, checked on the server |
| Delete | Never removed: set `is_deleted` to true and leave it out of lists |
| Place | `city`, `state` (or region), `country` (two letters: `IN`, `RU`), `pincode`. **Always store the country** |

## 3. Who owns what

These are the tables other modules rely on. **A module may have more tables of its own** (section 7): they are listed in its spec, not here.

| Group | Module | Shared tables |
|---|---|---|
| 5 | Platform core | `users`, `companies`, `company_members`, `notifications`, `activity_log` |
| 7 | Food trade catalogue | `products`, `product_photos`, `seller_profiles` |
| 4 | Orders | `enquiries`, `quotes`, `orders`, `order_lines` |
| 1 | Trade facilitation | `document_types`, `trade_documents` |
| 2 | Logistics | `shipments`, `shipment_steps` |
| 3 | Manpower | `jobs`, `worker_profiles` |
| 6 | Machinery | `machines`, `machine_photos`, `machine_bookings` |
| 8 | Payments and invoices | `invoices`, `invoice_lines`, `payments` |
| Integration | Home, menu, dashboard, search | none: reads through the other modules' APIs |

## 4. The shared records

Only the fields other modules may rely on. Section 2's `id`, times and `is_deleted` are on every table. A group may add fields;
it may not rename or remove these.

### Platform core (Group 5)
- **users**: `full_name`, `email` (unique), `password_hash` (never leaves this module), `phone`, `platform_admin` (yes or no, false unless set)
- **companies**: `name`, `kinds` (a list: `BUYER`, `SELLER`, `FARM`, `MACHINE_OWNER`; a company can be several), `city`, `state`, `country`, `pincode`
- **company_members**: `company_id`, `user_id`, `role` (`OWNER`, `STAFF`, `VIEWER`); one row per person per company
- **notifications**: `user_id`, `title`, `body`, `link`, `read_at`
- **activity_log**: `user_id`, `company_id`, `module`, `action`, `record_type`, `record_id`

### Food trade catalogue (Group 7)
- **products**: `company_id` (the seller), `name`, `category`, `grade`, `unit`, `quantity_available`, `price_minor`, `currency`,
  `status` (`ACTIVE`, `HIDDEN`)
- **product_photos**: `product_id`, `file_key`, `position`
- **seller_profiles**: `company_id` (unique), `about`, `regions_served`

### Orders (Group 4)
- **enquiries**: `product_id`, `buyer_company_id`, `seller_company_id`, `quantity`, `unit`, `message`, `status` (`OPEN`, `QUOTED`, `CLOSED`)
- **quotes**: `enquiry_id`, `unit_price_minor`, `currency`, `valid_until`, `terms`, `status` (`SENT`, `ACCEPTED`, `DECLINED`, `EXPIRED`)
- **orders**: `order_number` (unique), `quote_id`, `buyer_company_id`, `seller_company_id`, `total_minor`, `currency`, `status`, `paid_on` (empty until the invoice is fully paid); `created_at` is the moment it was placed
- **order_lines**: `order_id`, `product_id`, `product_name`, `quantity`, `unit`, `unit_price_minor`, `line_total_minor`

### Trade facilitation (Group 1)
- **document_types**: `code` (such as `PACKING_LIST`, `CERTIFICATE_OF_ORIGIN`, `PLANT_HEALTH_CERTIFICATE`, `EXPORT_DECLARATION`,
  `IMPORT_DECLARATION`), `name`, `applies_when` (`ALWAYS`, `CROSS_BORDER`)
- **trade_documents**: `order_id`, `document_type_id`, `file_name`, `file_key`, `status` (`MISSING`, `UPLOADED`, `ACCEPTED`, `REJECTED`), `reason`

### Logistics (Group 2)
- **shipments**: `order_id`, `pickup_` and `delivery_` place (`pickup_city`, `pickup_state`, `pickup_country`, `pickup_pincode`, and the same for `delivery_`), `pickup_on`, `deliver_by`, `weight_kg`, `freight_minor` (0 when there is no charge), `currency` (the order's), `status` (`BOOKED`, `PICKED_UP`, `IN_TRANSIT`, `AT_CUSTOMS`, `DELIVERED`, `CANCELLED`)
- **shipment_steps**: `shipment_id`, `status`, `place`, `happened_at`, `note`

### Manpower (Group 3)
- **jobs**: `company_id`, `title`, `skill`, `city`, `state`, `country`, `starts_on`, `ends_on`, `people_needed`, `pay_minor`, `currency`, `pay_per` (`DAY`, `MONTH`), `status` (`OPEN`, `CLOSED`)
- **worker_profiles**: `user_id` (unique), `skills` (list), `languages` (list), `city`, `state`, `country`, `available_from`, `available_to`

### Machinery (Group 6)
- **machines**: `company_id` (the owner), `name`, `type`, `condition`, `city`, `state`, `country`, `price_per_day_minor`, `currency`, `status` (`ACTIVE`, `HIDDEN`)
- **machine_photos**: `machine_id`, `file_key`, `position`
- **machine_bookings**: `machine_id`, `renter_company_id`, `starts_on`, `ends_on`, `total_minor`, `currency`, `status` (`REQUESTED`, `ACCEPTED`, `DECLINED`, `CANCELLED`)

### Payments and invoices (Group 8)
- **invoices**: `invoice_number` (unique), `order_id`, `seller_company_id`, `buyer_company_id`, `subtotal_minor`, `tax_percent`, `tax_minor`, `total_minor`, `currency`, `issued_on`, `due_on`, `status` (`DRAFT`, `ISSUED`), `payment_status` (`UNPAID`, `PART_PAID`, `PAID`)
- **invoice_lines**: `invoice_id`, `description`, `quantity`, `unit`, `unit_price_minor`, `line_total_minor`
- **payments**: `invoice_id`, `amount_minor`, `currency`, `paid_on`, `method` (`SAMPLE_BANK`, `SAMPLE_UPI`), `reference`

## 5. Rules that cross modules

**From enquiry to order.** An enquiry asks about one product, in that product's unit. Accepting a quote creates the order at `PLACED` with one
line, in the same step. A quote past its `valid_until` cannot be accepted.

**Order steps.** Only Orders changes an order's status.

| From | To | Who triggers it |
|---|---|---|
| (accepted quote) | `PLACED` | Buyer |
| `PLACED` | `CONFIRMED` | Seller |
| `CONFIRMED` | `SHIPPED` | Logistics, when the shipment is `PICKED_UP` |
| `SHIPPED` | `DELIVERED` | Logistics, when the shipment is `DELIVERED` |
| `PLACED`, `CONFIRMED` | `CANCELLED` | Buyer or seller |

- **Cancelling.** Orders locks the order, then sends `OrderCancelled`. Logistics cancels a `BOOKED` shipment, and Billing removes a `DRAFT`
  invoice. If the invoice is already `ISSUED`, Billing refuses (`INVOICE_ALREADY_ISSUED`) and the order is not cancelled.
- **Booking a shipment while someone cancels.** Logistics books inside one transaction that first calls `OrderSteps.lockConfirmed`: it locks the
  order row and checks it is `CONFIRMED`. A cancel waits for the booking, then finds the shipment and cancels it. No shipment is ever left
  `BOOKED` for a cancelled order.
- **Booking by itself.** Logistics may book the shipment when it hears `OrderConfirmed`, in the same transaction; a failed booking undoes the confirm.
- **Stock.** An order does not reduce `quantity_available`; the seller changes it. An enquiry may ask for more than is available.
- **Snapshots.** An order line keeps the product's name and price as they were when ordered, and an invoice line keeps the order
  line's. A later price change never alters an old order or invoice.
- **Shipments** can be booked only for a `CONFIRMED` order. One order has one shipment that is not cancelled.
- **Freight.** A shipment's freight is charged in the order's currency. Logistics sends `ShipmentCharged`; Billing adds one freight line to
  the order's `DRAFT` invoice, or keeps the charge until the invoice is drafted. Once the invoice is `ISSUED`, Billing refuses and the booking
  is undone.
- **Documents.** The checklist is created when the order is `CONFIRMED` (Orders announces it with an event, section 7). When buyer and
  seller are in different countries, it also holds the `CROSS_BORDER` documents.
- **Customs.** A shipment between two countries passes `AT_CUSTOMS`; one inside a country skips it. The order stays `SHIPPED` meanwhile.
- **Invoices** are created only from a `CONFIRMED`, `SHIPPED` or `DELIVERED` order, never a `CANCELLED` one, and only from orders: machine
  bookings and jobs are not invoiced. One order has one invoice. An `ISSUED` invoice is never edited. When an invoice becomes `PAID`,
  Billing sends `InvoicePaid`; Orders sets `paid_on` and shows "paid" on the order, which is not a new step.
- **Money sums.** The order total is without tax; the invoice adds freight and tax. Tax is **5%** (a sample rate) of the invoice subtotal,
  goods and freight together, worked out once, rounded to the nearest paisa or kopeck (half goes up), and stored on the invoice with its
  `tax_percent`. Use `Amounts` from `shared`, so that everyone rounds the same way.
- **Events** run in the same transaction as the step that sends them: both succeed, or neither does.
- **Payment status** is worked out from the payments less refunds, never typed in. Payments can never add up to more than the total.
- **Refunds** (Billing's own): a whole payment only. A company's statement balance = issued invoices − payments + refunds.
- **Bookings.** Two `ACCEPTED` bookings of one machine never overlap. The first and last day both count as booked.

## 6. API rules

- **Address:** `/api/v1/<module>/<records>`. Modules: `core`, `catalogue`, `orders`, `documents`, `logistics`, `manpower`,
  `machinery`, `billing`, `integration`.
- **Verbs:** `GET` read, `POST` create, `PUT` change, `DELETE` hide. A step such as confirming is a `POST`:
  `/api/v1/orders/orders/{id}/confirm`.
- **Answers:** 200 read or changed, 201 created, 204 nothing to return, 400 bad input, 401 not signed in, 403 not allowed,
  404 not found, 409 clashes with the current state.
- **Errors** always look like this:

```json
{ "error": "ORDER_NOT_CONFIRMED", "message": "Confirm the order before booking a shipment", "timestamp": "2026-12-28T10:00:00Z" }
```

- **Lists** are always paged: `?page=0&size=20`, at most 50.

```json
{ "items": [], "page": 0, "size": 20, "total": 0 }
```

- **Sign-in:** `POST /api/v1/core/login` returns a token. Every other call sends `Authorization: Bearer <token>`.
- **Who is asking:** the token gives the user. A call made for a company also sends `X-Company-Id`, and the server checks the
  person belongs to it. Never trust a user or company id in the body.
- **What a role may do:** `VIEWER` reads, `STAFF` also creates and changes, `OWNER` also manages people, and accepts, confirms
  or cancels: quotes, orders and bookings.
- **The platform admin** is not a company role. It only reads, through a module's `GET /api/v1/<module>/audit/...` addresses.
- **Someone else's record** answers 404, not 403, so nobody learns that it exists.

## 7. One codebase, eight modules

**Stack:** Java and Spring Boot for the backend, React for the frontend, one PostgreSQL database, one GitHub repository. The
backend is a *modulith*: one application, split into modules whose borders are checked by a test.

```
backend/src/main/java/com/agriplatform/
  shared/  core/  catalogue/  orders/  documents/  logistics/  manpower/  machinery/  billing/  integration/
frontend/src/modules/
  core/  catalogue/  orders/  documents/  logistics/  manpower/  machinery/  billing/  integration/
```

**Inside a backend module**
- `api/` holds the interface, records and events other modules may use. Everything else is private to the module.
- A Spring Modulith test fails the build when a module reaches into another module's private code, or when two modules depend on
  each other in a circle.
- The React app talks to the backend only through the web addresses in section 6. Modules talk to each other in Java, not over HTTP.

**Who may call whom**

Every module may also use `shared` (errors, paging, the common columns).

| Module | May use |
|---|---|
| Core | nothing else |
| Catalogue, Manpower, Machinery | Core |
| Orders | Core, Catalogue |
| Documents, Logistics | Core, Orders |
| Billing | Core, Orders, Logistics (to hear `ShipmentCharged`) |
| Integration | every module |

The starter project already holds this list, and its border test enforces it.

**What each module offers in `api/`** (exact Java: `contracts.md` section 3)

| Module | Interface | Used by |
|---|---|---|
| Core | `CurrentUser`: who is signed in, their companies and roles, and whether they are a platform admin; `Companies`, `Users`: a company or a person's name by id | everyone |
| Core | `Notifications`, `ActivityLog` | everyone |
| Catalogue | `Products`: a product by id | Orders |
| Orders | `Orders`: an order by id, with its lines | Documents, Logistics, Billing |
| Orders | `OrderSteps`: lock a confirmed order; mark it shipped; mark it delivered | Logistics |
| Orders | event `OrderConfirmed` with the order id | Documents (checklist), Logistics (may book) |
| Orders | event `OrderCancelled` with the order id | Logistics, Billing |
| Orders | event `InvoicePaid` (order id, invoice id, date), **declared by Orders, sent by Billing** so that no circle forms | Orders |
| Documents | `TradeDocuments`: an order's checklist | Integration |
| Logistics | `Shipments`: a shipment by id or by order | Integration |
| Logistics | event `ShipmentCharged` (order id, shipment id, amount, currency) | Billing |
| Manpower | `Jobs`: a job by id | Integration |
| Machinery | `Machines`: a machine or a booking by id | Integration |
| Billing | `Invoices`: an invoice by id or by order | Integration |

**Every module, Core too,** also implements two small interfaces from `shared`, which Integration collects for search
(`GET /api/v1/integration/search?q=`) and the dashboard: `SearchProvider` (names its module; hits with `type`, `id`, `title`,
`subtitle`, `link`) and `SummaryProvider` (names its module; up to 3 figures, each with a `label`, `value` and `link`).

**Until a module is ready,** the group using it works with sample answers behind the same interface. Integration writes every module's
`api` package with those sample answers, thin sample web addresses and a clickable page on the sample data, and merges them first. Each
group reviews its own with its spec, by **Sun 3 January, 23:59 IST**, then puts the real thing behind them. Nobody waits.

### What a group decides, and what needs Integration's yes

**On its own, in its own spec:** tables only its module reads or writes (they are **not** listed on this page; the spec is enough), its own
error codes starting with the module's name (such as `LOGISTICS_SHIPMENT_NOT_BOOKED`), who may do what inside its own pages with the
existing company roles, and using the shared pieces as they are (`FileStore`, `ApiException`, paging).

**Needs Integration's yes, by a pull request on this page or `contracts.md`:** anything another module reads or calls, a new event, a new
company or platform role, and the shared files (`pom.xml`, `package.json`, `backend/.../shared/*`, `frontend/src/shared/*`). Details in
`contracts.md` section 9.

### Working in one repository
- **`main` always builds and runs.** Nobody pushes to it directly: it is protected, and takes only a pull request whose backend and frontend
  builds both pass.
- **Every member is a collaborator** and works on their own branch, named `<github-username>/<short-topic>`, for example `your-github-name/product-list`.
- **Merge small and often.** Bring `main` into your branch every morning, and open a pull request at least every second day. A
  branch kept apart until 8 January will not join up by the 11th.
- **Ask for a review** from another member of your group. A change to another module's folder also needs that group's approval.
- **Stay in your own module's folders.** Shared files (menu, build files, common styles) are changed only by Integration.
- **Database changes** are Flyway files named by date and time, so two people never pick the same number:
  `V20270104_1430__create_products.sql`. A file is never edited once it is in `main`; add a new one.
- **Never commit** passwords, keys or real data.

### Dates
- **Sun 3 January, 23:59 IST:** intent, spec and plan in the smithy; your `api` package reviewed.
- **Fri 8 January:** your build task: the real thing behind your `api`, your pages, your search and dashboard figures.
- **Mon 11 January:** every module runs together: the sample story, end to end.
- **Wed 13 January:** fixes, write-ups and the final demo.

## 8. Sample data everyone loads

- **Companies:** Sunny Steppe Farm (`SELLER`, `FARM`; Krasnodar, `RU`), Metro Fresh Traders (`BUYER`; Noida, `IN`), Steppe Machines
  (`MACHINE_OWNER`; Krasnodar, `RU`). All invented
- **People:** one `OWNER` and one `STAFF` for each company, three workers from India, and one platform admin, all with `@example.com` addresses
- **One full story, `ORD-000001`:** Metro Fresh finds yellow peas in the catalogue, asks Sunny Steppe Farm for 500 KG, gets a quote of 2,500
  paise a KG and accepts. The order total is 1,250,000 paise (₹12,500). It is confirmed, and its checklist of five documents is filled and
  accepted. The shipment is booked with 50,000 paise of freight, picked up, held at customs and released, and delivered. The invoice holds
  the peas and the freight: 1,300,000 plus 5% tax, 1,365,000 paise. It is issued and part paid (500,000).
- **Waiting for work:** `ORD-000002` (green lentils) is `CONFIRMED`, with a checklist half started and no shipment or invoice yet, and an
  enquiry for chickpeas waits for a quote.
- **Beside it:** the farm posts a job for tractor drivers, and an Indian worker is deployed on it; the farm books a tractor from Steppe
  Machines.
- **The ids are fixed**, and so are the sums: `contracts.md` section 7.

This story is also the test on 11 January, when all modules run together.

## 9. Where the work goes

| What | Where |
|---|---|
| Code, tests, database files, this page | The GitHub repository, by pull request |
| Everything else: intent, spec, plan, write-up, demo link | The smithy, on the task it belongs to |
| Task status, comments, questions, group discussion | The smithy |

Members work with the smithy from their own editor, through its MCP server. The steps are in `docs/smithy.md`.

## 10. Decisions

**Decided (Prateek, 23 December 2026)**
- One shared modulith codebase, in Java Spring Boot and React.
- One GitHub repository, this one. Public, so that `main` can be protected: changes reach it only by a pull request with passing builds.
- Billing invoices orders only; machine bookings and jobs are settled outside the app.
- When an invoice is fully paid, Billing sends `InvoicePaid`, declared in `orders.api`.
- Java 21, Spring Boot 4, React 18 with Vite, PostgreSQL 16.
- Everything that is not code goes to the smithy through its MCP server.

**Decided (Prateek, 1 January 2027)**
- Every member is a collaborator, on their own branch, and reaches `main` by pull request.
- Every module starts from a working mockup: its `api` with sample answers, sample web addresses and a clickable page.
- The group rule in section 7: internal tables and prefixed error codes are the group's; anything shared needs Integration's yes.
- Orders: `createdAt` on the order; 404 for an unknown order in `OrderSteps`; `lockConfirmed` for Logistics' booking.
- Freight reaches the invoice through `ShipmentCharged`, only while the invoice is `DRAFT`.
- Logistics may book by itself on `OrderConfirmed`; complaints use the existing roles, with no new one.
- A read-only platform admin, owned by Core. Refunds, whole payments only, are Billing's own.
- Billing: `invoice_number`; 5% tax on the subtotal, stored per invoice; one invoice per order; never for a cancelled order.
- Planning closes Sun 3 January, 23:59 IST.

**Decided when Prateek merges this draft**
- **Who merges into `main`:** any member, once the builds pass. Prateek for shared files.
- **File storage** for photos and documents: one `FileStore` in `shared`, a local folder, with only the `file_key` in the database.
- **The interfaces, types, ids and error codes** in `contracts.md`, and that Integration writes the first version of every `api` package.

## 11. What to change in your spec for draft 7

Draft 5 brought the second country; draft 6 made the contracts exact; draft 7 gives every module an `api`, a mockup and fixed sample rows.

| Group | What to change in your spec |
|---|---|
| Everyone | Read `contracts.md` sections 6, 7 and 9: your web addresses, your sample rows, what is yours to decide. Your `SearchProvider` and `SummaryProvider` name your module. Move tables only you use into your spec |
| 1 Documents | Review `TradeDocuments` (3.4); the sample checklists of both orders |
| 2 Logistics | Review `Shipments` and `ShipmentCharged` (3.5); book inside `lockConfirmed`; `freight_minor` and `currency`; your own tables (carriers, rates, complaints, delivery groups) go in your spec |
| 3 Manpower | Review `Jobs` (3.6); deployments are your own table; use Core's `Users` for a worker's name |
| 4 Orders | `createdAt` on `OrderView`; `lockConfirmed`; cancel locks the order first; save `CONFIRMED` before sending `OrderConfirmed` |
| 5 Core | `platform_admin`, `platformAdmin()`, `requirePlatformAdmin()`, `Users`; the sample platform admin; your own search and summary |
| 6 Machinery | Review `Machines` (3.7); the sample tractor booking and a request to answer |
| 7 Catalogue | Two more sample products, one `HIDDEN`; the seller profile |
| 8 Billing | Review `Invoices` (3.8); `tax_percent` on the invoice; freight lines; `INVOICE_ALREADY_ISSUED`; refunds, statement and audit view in your spec |
