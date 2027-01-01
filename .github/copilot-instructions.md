# Copilot instructions

**Read `AGENTS.md` at the repository root first, and the nearest `AGENTS.md` in the folder you work in** (each module has one
under `backend/src/main/java/com/agriplatform/<module>/`, and `frontend/` has one). They are the rules for every coding agent
here. If this file and `AGENTS.md` ever disagree, `AGENTS.md` wins.

The hardest rules, in short:

1. The member is learning: explain what you will do and let them decide.
2. Stay in the member's module. Another module only through its `api` package, and only if `package-info.java` allows it; never
   widen that list to make a build pass.
3. Shared things need an Integration pull request on `docs/contracts.md` or `docs/shared-data-model.md`: anything another module
   reads or calls, new events, new roles, and shared files (`pom.xml`, `package.json`, `frontend/src/shared/*`, `shared/`).
4. Money is a whole number of paise (`long`); never `float` or `double`. Lists are paged. Errors through `ApiException`.
5. Rules live in services; controllers are thin. In the frontend, components render, hooks fetch, and every call goes through
   `frontend/src/shared/api.ts`.
6. Database files are `V<yyyymmdd>_<hhmm>__what.sql`, only your module's tables, never edited once in `main`.
7. Run `./mvnw verify` in `backend` and `npm run build` in `frontend` before saying something works. Never work on `main`.
8. Before anything is posted in the smithy (`bold-builder` MCP server), show the member the exact text and wait for their yes.
