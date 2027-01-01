# Module `catalogue` (food trade catalogue) · Group 7

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `products`, `product_photos`, `seller_profiles`.
- **May use:** `shared`, `core.api` (see `package-info.java`).
- **Used by:** Orders (a product by id) and Integration, through `catalogue.api`. Its interface is in `docs/contracts.md` under
  Catalogue; keep the names and types exactly.
- **Events:** none sent or heard.
- **Files:** product photos through `FileStore` (`docs/contracts.md`, files).
- **Sample answers:** `Sample*` classes in this folder stand in until the real ones merge. Delete each in the same pull request
  that adds the real one.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/catalogue`. **Doc page:** `docs/modules/catalogue.md`.
