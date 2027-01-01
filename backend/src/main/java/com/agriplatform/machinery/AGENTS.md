# Module `machinery` (machines and bookings) · Group 6

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `machines`, `machine_photos`, `machine_bookings`.
- **May use:** `shared`, `core.api` (see `package-info.java`).
- **Used by:** Integration.
- **Events:** none sent or heard.
- **Files:** machine photos through `FileStore` (`docs/contracts.md`, files).
- **Not invoiced:** a booking shows its price; it is settled outside the app.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/machinery`. **Doc page:** `docs/modules/machinery.md`.
