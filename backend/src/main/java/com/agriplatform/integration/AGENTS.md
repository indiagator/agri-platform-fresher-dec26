# Module `integration` (home, menu, dashboard, search) · Integration

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** none. It reads through the other modules' `api` packages.
- **May use:** every module's `api` (see `package-info.java`).
- **Used by:** nobody.
- **Events:** none sent or heard.
- **Owns:** the home page, menu, dashboard and search box, and the shared files (`shared`, `backend/pom.xml`,
  `frontend/package.json`, `frontend/src/shared/*`, the build workflow). It collects every module's `SearchProvider` and
  `SummaryProvider`, so adding a module needs no change here.
- **Changes here come from the Integration team.** A group member who needs one opens a pull request on `docs/contracts.md` or
  `docs/shared-data-model.md` and says so in the smithy.
- **Frontend:** `frontend/src/modules/integration`. **Doc page:** `docs/modules/integration.md`.
