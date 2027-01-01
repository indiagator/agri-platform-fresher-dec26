# Catalogue · Group 7

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.catalogue` (interface in `com.agriplatform.catalogue.api`) |
| Frontend folder | `frontend/src/modules/catalogue/` |
| Web addresses | `/api/v1/catalogue/...` |
| Owns these tables | `products`, `product_photos`, `seller_profiles` |
| May use | Core |
| Used by | Orders, Integration |
| Events | none |

**Offers in `api/`**
- `Products`: a product by id, with seller company, name, unit, price, currency, status, quantity available
- `SearchProvider`, `SummaryProvider` for Integration

**Rules it keeps**
- Only a seller company's `OWNER` or `STAFF` changes its products
- Photos go through the shared `FileStore`
- A `HIDDEN` product is not offered, but old orders still show it by their snapshot

**Until the modules it uses are merged,** code against: Core's `CurrentUser` and `Companies`.

**Sample data it loads:** Sunny Steppe Farm's yellow peas, green lentils, chickpeas and a hidden buckwheat, and its seller profile (`contracts.md` section 7).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface** is written for you in `contracts.md` section 3.2, with sample answers behind it. Review it with your spec,
  by **Sun 3 Jan, 23:59 IST**, then replace the sample answers with the real thing.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see (`contracts.md` section 2).
- **Your own tables' extra fields**, beyond the shared ones, and **tables only your module uses** (they are yours: `contracts.md` section 9).
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, and as a pull request on `contracts.md`, not by changing their module.
- **Who in the group builds what.**
