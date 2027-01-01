# Connect your agent to the smithy

The smithy is where your tasks live. You can work with it without leaving your editor: your own agent (Claude Code, Codex, Cursor,
VS Code or any other MCP client) reads your tasks and sends your work.

## Set it up once

One connection for your whole account: it reaches this smithy and every other you are in. You sign in; there is no key to copy.

1. Sign in at https://tech.miristan.com, then open https://tech.miristan.com/connect.
2. Pick your agent (more on each coding agent in [agents.md](agents.md)):

| Your agent | What to do |
|---|---|
| **Claude Code** | Nothing to paste. This repository's `.mcp.json` names the `bold-builder` server. Start `claude` in this folder, approve the server, type `/mcp` and sign in with your Bold Builder account. |
| **Codex** | Add the lines below to your own `~/.codex/config.toml`, then run `codex mcp login bold-builder` and sign in. |
| **GitHub Copilot in VS Code** | Nothing to paste. `.vscode/mcp.json` names the server. Open this folder, start `bold-builder` and sign in when the browser opens. |
| **Cursor** | Nothing to paste. `.cursor/mcp.json` names the server. Open this folder, turn on `bold-builder` in the MCP settings and sign in. |
| **Claude or ChatGPT in the browser** | Press **Connect Claude** or **Connect ChatGPT** on https://tech.miristan.com/connect. |
| **A tool that can't sign in** | Make a key on https://tech.miristan.com/connect, under "For tools that can't sign in". It shows the settings to paste. Paste them into your own user settings, never into a file in this repository. |

```toml
[mcp_servers.bold-builder]
url = "https://tech.miristan.com/api/hs/v1/mcp"
```

Then ask: **"Call my_world, then: what are my smithy tasks?"**

**Moving from the old smithy key?** Old keys keep working in this smithy until their date. On
https://tech.miristan.com/connect press **Replace** beside it. The tool names are different now: your agent should call `my_world`
first. Remove the old `smithy` server and the `SMITHY_KEY` variable once the new connection works.

## Work with it every day

| You want to | Ask your agent something like |
|---|---|
| Catch up | "What's new for me in the smithy?" then "Mark those read." |
| See your work | "What are my smithy tasks, and what is each one waiting on?" |
| Start | "Move my shipment booking task to in progress." |
| Send a pull request or a link | "Submit this pull request on my shipment booking task, with a two-line note." |
| Send a document | "Upload docs/spec.md as a file on our spec task." (up to 25 MB) |
| Ask a question on a task | "Comment on the shared data model task: can an order have two shipments?" |
| Talk to your group | "Start a thread in my group: I have pushed the interface, please review." |
| See your feedback | "Show the feedback and score on my tasks." |

Everyone in the smithy can read comments on tasks. Your group's discussion is only for your group.

## Your GitHub username

We invite you to this repository by your GitHub username. Give it once: on the smithy page (the card at the top), in Your Account,
or by asking your agent "Check my GitHub username *your-name*, then save it." Your agent shows you the account it found first; say
yes only if it is yours.

## What we tell you, and when

Everything shows in the bell on the website, and your agent sees the same list ("What's new for me?"). Reading it in either place
marks it read in both.

| What happens | Email |
|---|---|
| A task is assigned to you, evaluated, or due tomorrow | Straight away (due tomorrow: at 07:55) |
| A comment on your task, a reply in your thread, a new thread in your group, a task you were waiting on is submitted | In one summary at 08:00, only on days with something new |

You can stop this smithy's emails from the link at the bottom of any of them, or with **Email me about this smithy** under
**My tasks**. The bell carries on either way.

## What goes where

| Task | Submit in the smithy |
|---|---|
| Intent, spec and plan | The document, as a file, once your group agrees it |
| Your build task | The link to your merged pull request, and a short note on what works |
| Fixes and short write-up | The one-page write-up, as a file |

Submitting moves the task to **Submitted**, so send it when it is ready to be looked at.

## Good to know

- Your agent can do only what you can do on the smithy page.
- Everything it writes there is marked **via agent**, and it goes out in your name. Read it before you let it send.
- To stop an app, disconnect it on https://tech.miristan.com/connect. If a key leaks, revoke it there and make a new one.
