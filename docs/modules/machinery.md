# Machinery · Group 6

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.machinery` (interface in `com.agriplatform.machinery.api`) |
| Frontend folder | `frontend/src/modules/machinery/` |
| Web addresses | `/api/v1/machinery/...` |
| Owns these tables | `machines`, `machine_photos`, `machine_bookings` |
| May use | Core |
| Used by | Integration |
| Events | none |

**Offers in `api/`**
- `Machines`: a machine or a booking by id (`contracts.md` 3.7)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- Two `ACCEPTED` bookings of one machine never overlap; first and last day both count
- Photos go through the shared `FileStore`
- Bookings show their total and are not invoiced

**Until the modules it uses are merged,** code against: Core's `CurrentUser` and `Companies`.

**Sample data it loads:** Steppe Machines' tractor and combine harvester; Sunny Steppe Farm's accepted tractor booking and a booking request (`contracts.md` section 7).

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
