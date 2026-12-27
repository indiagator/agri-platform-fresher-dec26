# Core · Group 5

*AI-written draft, 23 December 2026. **Decided** parts come from `shared-data-model.md`; **your group writes** parts are yours.*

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
- `CurrentUser`: who is signed in, their companies and their role in each
- `Companies`: a company by id (name, kinds, place)
- `Notifications`: send one to a user or a company (title, body, link)
- `ActivityLog`: record who did what to which record

**Rules it keeps**
- Sign-in: `POST /api/v1/core/login` returns a token
- A call for a company sends `X-Company-Id`; Core checks the person belongs to it
- `VIEWER` reads, `STAFF` also creates and changes, `OWNER` also manages people and accepts or cancels
- Core checks the token for every module, in one place
- `password_hash` never leaves this module, not even in `api/`

**Until the modules it uses are merged,** code against: none (Core comes first; until it is merged, others stand in a fixed sample user and company).

**Sample data it loads:** The three sample companies, their owners and staff, and three workers from India.

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **The `api/` interface** is written for you in `contracts.md` section 3.1, with sample answers behind it. Review it by **Tue 29 Dec**, then
  replace the sample answers with the real thing.
- **Your own tables' extra fields**, beyond the shared ones.
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, not by changing their module.
- **Who in the group builds what.**
