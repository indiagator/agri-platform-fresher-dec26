# Integration

*AI-written draft, updated 1 January 2027 for draft 7.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.integration` (no `api/`: nobody uses Integration) |
| Frontend folder | `frontend/src/modules/integration/`, plus the shared files: `App.tsx`, `shared/`, `styles.css` |
| Owns these tables | none |
| May use | every module |
| Owns these files | the menu, build files (`pom.xml`, `package.json`, the workflow), common styles |

**Does**
- The home page, the menu, the dashboard (every module's `SummaryProvider`, `GET /api/v1/integration/dashboard`) and search (every module's
  `SearchProvider`, `GET /api/v1/integration/search?q=`: at least 2 characters, the top 5 per module).
- Keeps `main` building, reviews changes to shared files, and runs the 11 January test: the sample story end to end.
- Writes the first version of every module's `api` package with sample answers, a working mockup of each module, the shared helpers and the
  build checks (`contracts.md`).
- Decides new events, new roles, new arrows in `architecture.md` and changes to shared files, with the groups concerned (`contracts.md` section 9).

**People:** whoever is on an Integration task in the smithy, and Prateek.
