# Documents (trade facilitation) · Group 1

*AI-written draft, updated 1 January 2027 for draft 7. **Decided** parts come from `shared-data-model.md` and `contracts.md`; **your group writes** parts are yours.*

## Decided

| | |
|---|---|
| Backend package | `com.agriplatform.documents` (interface in `com.agriplatform.documents.api`) |
| Frontend folder | `frontend/src/modules/documents/` |
| Web addresses | `/api/v1/documents/...` |
| Owns these tables | `document_types`, `trade_documents` |
| May use | Core, Orders |
| Used by | Integration |
| Events | hears `OrderConfirmed` |

**Offers in `api/`**
- `TradeDocuments`: an order's checklist (`contracts.md` 3.4)
- `SearchProvider`, `SummaryProvider`

**Rules it keeps**
- The checklist is created when Orders sends `OrderConfirmed`; when buyer and seller are in different countries, it also holds the
  `CROSS_BORDER` documents
- Statuses `MISSING`, `UPLOADED`, `ACCEPTED`, `REJECTED`; a rejection carries a reason
- Files: the shared `FileStore`, only the `file_key` in the database

**Until the modules it uses are merged,** code against: Orders' `Orders` and the `OrderConfirmed` event (until merged: one sample confirmed order).

**Sample data it loads:** The five document types, `ORD-000001`'s checklist (all accepted) and `ORD-000002`'s (packing list uploaded, the rest missing): `contracts.md` section 7.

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
