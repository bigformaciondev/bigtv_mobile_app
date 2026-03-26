---
name: engram-memory
description: >
  Bootstraps Engram persistent memory for a new session: starts an Engram session,
  saves the user prompt(s), and provides a repeatable pattern to capture key learnings.
  Use when the user says "/engram-memory", "engram memory", "memoria engram", or asks to persist session context to Engram.
license: Apache-2.0
metadata:
  author: gentleman-programming
  version: "1.0"
---

# /engram-memory

## When to Use

- At the beginning of a new chat/session when the user wants session context saved to Engram.
- When the user asks for a “command” to initialize Engram memory for the session (e.g. "/engram-memory").

## Critical Patterns

- **Reality check**: this does NOT create a real editor slash-command. It defines a repeatable workflow the agent must execute when invoked.
- **Don’t save secrets**: never store API keys, credentials, or anything from `AppConfig` / JNI secrets.
- **Project name**: use `OXOO-ANDROID` as the Engram `project`.
- **Session ID**: generate a unique `session_id` for this workspace session (recommended format: `OXOO-ANDROID-YYYYMMDD-HHMMSS`).
- **Save prompts**: record the user's intent using `mem_save_prompt` at least once per session (and again if the goal changes materially).
- **Save decisions/bugs**: use `mem_save` for high-signal items (architecture decisions, bugfix root cause, conventions). Prefer a stable `topic_key` for anything you might update later.
- **Capture learnings**: when wrapping up a task or ending the session, produce a learnings block and call `mem_capture_passive`.

## Execution Checklist (Agent Workflow)

### 1) Start Engram session (once)

Call `mem_session_start` with:
- `project`: `OXOO-ANDROID`
- `id`: `<session_id>`
- `directory`: absolute workspace path if available

### 2) Save the user’s current request (once, then as-needed)

Call `mem_save_prompt` with:
- `project`: `OXOO-ANDROID`
- `session_id`: `<session_id>`
- `content`: the user’s current request (verbatim)

### 3) During the session: save important items

When something is durable or reusable, call `mem_save` with:
- `title`: short + searchable
- `type`: `decision` | `architecture` | `bugfix` | `pattern` | `config` | `discovery`
- `topic_key`: stable identifier for upserts (recommended for durable notes), e.g.:
  - `architecture/search`
  - `bugfix/continue-watching`
  - `pattern/adapter-click-listener`
- `project`: `OXOO-ANDROID`
- `session_id`: `<session_id>`
- `content`: MUST use the structured format:

```markdown
**What**: ...
**Why**: ...
**Where**: ...
**Learned**: ...
```

### 4) End of a task/session: capture learnings + close

Prepare a short block like this in the assistant response (or internal working notes) and pass it to `mem_capture_passive`:

```markdown
## Key Learnings:
- ...
- ...
```

Then call:
- `mem_capture_passive` with `project`, `session_id`, `source` (e.g. `session-end`)
- `mem_session_end` with `id` = `<session_id>` and a short `summary`

## Commands (for humans)

When the user asks for the command, instruct them to say one of:
- “/engram-memory”
- “inicia memoria engram”
- “guarda el contexto de esta sesión en engram”

Then execute the workflow above.
