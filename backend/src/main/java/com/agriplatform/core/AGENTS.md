# Module `core` (platform core) · Group 5

Read the root `AGENTS.md` first. This file adds only what is particular to this module.

- **Tables it owns:** `users`, `companies`, `company_members`, `notifications`, `activity_log`.
- **May use:** only `shared` (see `package-info.java`). Core depends on no other module.
- **Used by:** every module, through `core.api` (who is signed in, their companies and roles, a company by id, notifications,
  the activity log). Its interface is in `docs/contracts.md` under Core; keep the names and types exactly.
- **Events:** none sent or heard.
- **Also Core's:** sign-in (`/api/v1/core/login`, the sign-in page `/core/sign-in`) and the platform admin: a read-only flag on
  users, not a company role. Its shape is in `docs/contracts.md` under Core.
- **Sample answers:** `Sample*` classes in this folder stand in until the real ones merge. Delete each in the same pull request
  that adds the real one, or the application finds two and does not start.
- **Frontend:** `frontend/src/modules/core`. **Doc page:** `docs/modules/core.md`.
