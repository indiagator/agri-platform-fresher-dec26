# Manpower · Group 3

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.manpower` (interface in `com.agriplatform.manpower.api`) |
| Frontend folder | `frontend/src/modules/manpower/` |
| Web addresses | `/api/v1/manpower/...` |
| Owns these tables | `jobs`, `worker_profiles` |
| May use | Core |
| Used by | Integration |
| Events | none |

**Offers in `api/`**
- `Jobs`: a job by id (`contracts.md` 3.6)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Jobs show their pay and are not invoiced
- A worker's name comes from Core's `Users`; deployments are your own table

**Until the modules it uses are merged,** code against: Core's `CurrentUser`, `Companies` and `Users`.

**Sample data it loads:** Sunny Steppe Farm's two jobs, the three Indian workers' profiles, and one deployment on the tractor driver job (`contracts.md` section 7).

## Your group writes

- **Screens:** each page, who sees it, what it does.
- **Web addresses:** each one, its request and answer.
- **Your `SearchProvider` and `SummaryProvider`:** what a person can find, and the numbers they see (`contracts.md` section 2).
- **Your `api/` interface** is written for you in `contracts.md`, with sample answers behind it. Review it with your spec, by **Sun 3 Jan, 23:59 IST**,
  then replace the sample answers with the real thing.
- **Your own tables' extra fields**, beyond the shared ones, and **tables only your module uses** (they are yours: `contracts.md` section 9).
- **What you need from other groups** that is not decided above: raise it as a comment on the "Shared data model and API rules"
  task in the smithy, and as a pull request on `contracts.md`, not by changing their module.
- **Who in the group builds what.**
