# Frontend (React, Vite, TypeScript)

Read the root `AGENTS.md` first. This file adds only what is particular to the frontend.

- **One folder per module:** `src/modules/<module>/`. Work only in the member's module folder.
  - `index.tsx` exports the module's `AppModule` (menu label, address, first page; type in `src/shared/module.ts`)
  - `pages/` one file per page, `components/` pieces the pages use, `hooks.ts` fetching and changing data, `types.ts` the shapes
    the module's web addresses return
- **Components render. Hooks fetch and transform. Pages put components and hooks together.** No business rules in a component.
- **Every call to the backend goes through `api()` in `src/shared/api.ts`**, from a hook. Never call `fetch` or any other HTTP
  client from a page or component. `api.ts` adds the sign-in token and the chosen company, and handles errors and sign-in once.
- **Files** go through `upload()`, `download()` and `objectUrl()` in the same file (docs/contracts.md, section 4); a plain link
  or `<img src="/api/v1/...">` cannot carry the token.
- **Paths:** `api('/<module>/...')`; `api.ts` adds `/api/v1`. Lists come back as `Paged<T>`.
- **Money** arrives as whole paise; show it with `money()` from `src/shared/api.ts`. Times arrive in UTC; show them in IST.
- **Shared files are Integration's:** `src/shared/*`, `src/App.tsx`, `src/main.tsx`, `src/styles.css`, `package.json`,
  `package-lock.json`, `vite.config.ts`, `tsconfig.json`. **No new npm package** without an Integration pull request.
- **Sample data only**, from the fixed sample records in `docs/contracts.md`.
- **Run:** `npm ci`, then `npm run dev` (http://localhost:5180, with the backend on 8090). **Check:** `npm run build` (type check
  and build) must pass before a pull request.
