# Module `manpower` (jobs and worker profiles) · Group 3

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `jobs`, `worker_profiles`.
- **May use:** `shared`, `core.api` (see `package-info.java`).
- **Used by:** Integration.
- **Events:** none sent or heard.
- **Not invoiced:** a job shows its pay; it is settled outside the app.
- **Also offers:** a `SearchProvider` and a `SummaryProvider` from `shared`, for Integration.
- **Frontend:** `frontend/src/modules/manpower`. **Doc page:** `docs/modules/manpower.md`.
