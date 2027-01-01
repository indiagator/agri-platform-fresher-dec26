# How we work in this repository

## Code goes here, everything else goes to the smithy

Code, tests and database files come here by pull request. Your intent, spec, plan, write-up, task status and questions go to the
smithy, through your own agent. See [docs/smithy.md](docs/smithy.md).

## Getting in

You are a collaborator on https://github.com/indiagator/agri-platform-fresher-dec26. Accept the invitation GitHub emails you, then clone:

```bash
git clone https://github.com/indiagator/agri-platform-fresher-dec26.git
```

`main` is protected. Nobody pushes to it directly: every change comes by pull request, and GitHub merges it only when both builds pass
(`backend` and `frontend`).

## Your branch

Work on your own branch, named `<github-username>/<short-topic>`, one topic at a time:

```bash
git switch main && git pull
git switch -c your-github-name/product-list
git push -u origin your-github-name/product-list
```

**Every morning,** bring in what the others merged:

```bash
git fetch && git merge origin/main
```

**At least every second day,** open a pull request to `main`, even if the feature is not finished. It only has to build and not
break anyone. After it is merged, delete the branch and start the next topic from a fresh `main`.

## A pull request needs

- both builds passing (GitHub checks this; the merge button stays grey until they do)
- an approval from the owner of each file it changes, as `.github/CODEOWNERS` lists them; GitHub asks them for you:
  - your group lead, for your module's folders (if the lead wrote the pull request, Integration approves)
  - the other group's lead, if you touched their module's folder
  - Integration, for a shared file, a contract, the docs, the build files or a database file (`docs/contracts.md` section 9)
- ask a groupmate to read it too: a second pair of eyes catches what the owner misses
- the smithy task it belongs to, in its description

Any member may merge once these are met.

## Building a module

1. Read `example`, in both the backend and the frontend. It is a whole module in miniature.
2. Read `docs/contracts.md`. Every module's `api` package is written there, with sample answers and a working page behind it. Your group
   reviews its own with its spec by **Sun 3 January, 23:59 IST**; the sample answers let everyone start at once.
3. Then build the real thing, one small pull request at a time.

**What your group decides on its own,** in its spec: tables only your module uses, your own error codes (starting with your module's name,
such as `LOGISTICS_SHIPMENT_NOT_BOOKED`), who may do what inside your pages. **What needs Integration's yes:** anything another module uses,
new events, new roles, and the shared files. Both lists are in `docs/contracts.md` section 9.

**Dates:** planning Sun 3 Jan, 23:59 IST · builds Fri 8 Jan · all modules together Mon 11 Jan · fixes, write-ups and demo Wed 13 Jan.

**Rules the build checks for you:** no reaching into another module's private code, nothing beyond the allowed list in your
module's `package-info.java`, no circles, tables that match the code, and the checks in `docs/contracts.md` section 8.

**Rules you check:** rules live in the service, not the controller; money is a whole number of paise; lists are paged.

## Inside your module

Start flat, as `example` is; split into sub-packages only past about fifteen files.

```
backend/src/main/java/com/agriplatform/<module>/
  package-info.java          the modules you may use (do not change without Integration)
  api/                       what other modules may use: interfaces, records, events. Nothing else is visible to them
  <Thing>.java               the table's entity
  <Thing>Repository.java     database access
  <Thing>Service.java        the rules; implements your api/ interface
  <Thing>Controller.java     web addresses only: check input, call one service method, return
backend/src/test/java/com/agriplatform/<module>/   your tests
frontend/src/modules/<module>/
  index.tsx                  your menu entry and first page (exports an AppModule)
  pages/                     one file per page
  components/                pieces used by your pages
  hooks.ts                   fetching and changing data; pages never call the server themselves
  types.ts                   the shapes your web addresses return
```

## Database files

Name them by date and time: `backend/src/main/resources/db/migration/V20270104_1430__create_products.sql`. Never edit one that is
already in `main`; add a new one. Create only your own module's tables.

## Never commit

Passwords, keys (your smithy key included) or real data. If a key slips in, revoke it on the smithy page at once and tell Prateek:
deleting the file does not remove it from the history.
