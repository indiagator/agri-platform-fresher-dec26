# Module `documents` (trade facilitation) · Group 1

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `document_types`, `trade_documents`.
- **May use:** `shared`, `core.api`, `orders.api` (see `package-info.java`).
- **Used by:** Integration.
- **Events:** hears `OrderConfirmed` and creates the order's document checklist in the same transaction. Hearing it twice must
  not create a second checklist.
- **Files:** uploaded documents through `FileStore` (`docs/contracts.md`, files).
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/documents`. **Doc page:** `docs/modules/documents.md`.
