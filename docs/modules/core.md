# Core · Group 5

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.core` (interface in `com.agriplatform.core.api`) |
| Frontend folder | `frontend/src/modules/core/` |
| Web addresses | `/api/v1/core/...` |
| Owns these tables | `users`, `companies`, `company_members`, `notifications`, `activity_log` |
| May use | nothing (only `shared`) |
| Used by | everyone |
| Events | none |

**Offers in `api/`**
- `CurrentUser`: who is signed in, their companies and their role in each, and whether they are a platform admin
- `Companies`: a company by id (name, kinds, place)
- `Users`: a person's name by id
- `Notifications`: send one to a user or a company (title, body, link)
- `ActivityLog`: record who did what to which record
- `SearchProvider`, `SummaryProvider` for Integration (companies; unread notifications)

**Rules it keeps**
- Sign-in: `POST /api/v1/core/login` returns a token
- A call for a company sends `X-Company-Id`; Core checks the person belongs to it
- `VIEWER` reads, `STAFF` also creates and changes, `OWNER` also manages people and accepts or cancels
- Core checks the token for every module, in one place
- `password_hash` never leaves this module, not even in `api/`
- The platform admin (`users.platform_admin`) is yours: not a company role, read-only, set only by sample data or the database

**Until the modules it uses are merged,** code against: none (Core comes first; until it is merged, others stand in a fixed sample user and company).

**Sample data it loads:** The three sample companies, their owners and staff, three workers from India and one platform admin (`contracts.md` section 7).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface** is written for you in `contracts.md` section 3.1, with sample answers behind it. Review it with your spec,
  by **Sun 3 Jan, 23:59 IST**, then replace the sample answers with the real thing.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see (`contracts.md` section 2).
- **Your own tables' extra fields**, beyond the shared ones, and **tables only your module uses** (they are yours: `contracts.md` section 9).
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, and as a pull request on `contracts.md`, not by changing their module.
- **Who in the group builds what.**
