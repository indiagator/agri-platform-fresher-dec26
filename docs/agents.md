# Using your coding agent here

Use any coding agent you like. They all read the same rules, **`AGENTS.md`** at the root, and one `AGENTS.md` per module
(`backend/src/main/java/com/agriplatform/<module>/AGENTS.md`) and for `frontend/`. The other instruction files in this repository
only point to them, so there is one set of rules to keep.

Every tool connects to the smithy through the same server, **`bold-builder`** (`https://tech.miristan.com/api/hs/v1/mcp`). You sign
in with your Bold Builder account; there is no key or token in this repository, and you never put one here. More on the smithy in
[smithy.md](smithy.md).

## Claude Code

| | |
|---|---|
| Reads | `CLAUDE.md`, which imports `AGENTS.md`. Each module folder and `frontend/` has its own `CLAUDE.md` too, holding only `@AGENTS.md`: Claude Code reads it, and so that module's `AGENTS.md`, when it works on files in that folder |
| Smithy | Before you clone, connect it for your whole account: `claude mcp add --transport http --scope user bold-builder https://tech.miristan.com/api/hs/v1/mcp`, then `/mcp` and sign in ([smithy.md](smithy.md)). After cloning, the repository's `.mcp.json` names the same server: approve it if asked |
| First prompt | "Read AGENTS.md and the AGENTS.md of my module, then explain how my module fits the others." |

## OpenAI Codex (CLI, IDE extension or app)

| | |
|---|---|
| Reads | `AGENTS.md` at the root and every `AGENTS.md` on the way down to the folder you start it in. Start it in your module's folder to get both |
| Smithy | Add the lines below to **your own** `~/.codex/config.toml` (never a file in this repository), then run `codex mcp login bold-builder` (in the app or IDE extension, press **Authenticate**) |
| First prompt | "Call my_world, then list my smithy tasks and what each is waiting on." |

```toml
[mcp_servers.bold-builder]
url = "https://tech.miristan.com/api/hs/v1/mcp"
```

## GitHub Copilot in VS Code

| | |
|---|---|
| Reads | `.github/copilot-instructions.md` and `AGENTS.md`, plus `.github/instructions/backend.instructions.md` or `frontend.instructions.md` for files under `backend/` or `frontend/`. A module's `AGENTS.md` loads only if you turn on the setting **`chat.useNestedAgentsMdFiles`** (experimental, off by default; it needs `chat.useAgentsMdFile`, which is on by default). Without it, the instructions tell it to read the file anyway |
| Smithy | Before you clone, connect it for your whole account: **MCP: Add Server**, **HTTP**, the address above, name `bold-builder`, **Global** ([smithy.md](smithy.md)). Sign in in the browser window that opens. After cloning, `.vscode/mcp.json` names the same server |
| First prompt | In agent mode: "Read AGENTS.md and my module's AGENTS.md, then show me where a new web address for my module would go." |

## Cursor

| | |
|---|---|
| Reads | `.cursor/rules/agri-platform.mdc` (always on), which points to `AGENTS.md`. Cursor also reads `AGENTS.md` at the root and in sub-folders |
| Smithy | Before you clone, add `bold-builder` with the address above in the MCP settings for all projects (your own `~/.cursor/mcp.json`), turn it on and sign in ([smithy.md](smithy.md)). After cloning, `.cursor/mcp.json` names the same server |
| First prompt | "Call my_world, then: what is new for me in the smithy?" |

## Any other agent

Point it at `AGENTS.md`. If it speaks MCP and can sign in, give it the server address above. If it cannot sign in, make a key on
https://tech.miristan.com/connect and put it in **your own user settings**, never in a file in this repository.

## Three rules whatever the tool

1. **You decide.** Ask the agent to explain before it changes code, and read what it changed.
2. **Nothing goes to the smithy unread.** The agent shows you the exact text and waits for your yes; it goes out in your name.
3. **Run both checks** before a pull request: `./mvnw verify` in `backend`, `npm run build` in `frontend`.
