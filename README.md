# AssetDemo — Asset Management demo stand

This is the live stand from the **"AI Coding with Engineering Guardrails"** Jmix workshop (26.08.2026).
📺 Recording: https://www.youtube.com/watch?v=0ctyyendjXU · 🗺 Step-by-step walkthrough: [docs/WORKSHOP.md](docs/WORKSHOP.md)

| Tag | Meaning |
|---|---|
| `live-base` | the state the broadcast started from |
| `as-aired-20260826` | everything built during the hour, as aired |

A demo application on **Jmix** built for a broadcast: equipment tracking for a coffee-shop
chain — sites, machines with components (espresso machines, grinders, refrigerators,
compressors), service requests and work orders. The
application also includes an **AI Tools** chat, connected to the `z-ai/glm-5.2` model
via OpenRouter.

The broadcast is **in English, for an international audience**: all demo data, the UI,
and the sources in this branch are EN-only.

The stand is used as the basis for a workshop. Agenda: see `05 Workshops and Lessons/2026-08
YouTube Workshop/august-workshop-agenda_RU.adoc` in the trainings repository
(`jmix-flowui-trainings`).

## Quick start

1. Make sure an OpenRouter key is present in the environment (it never goes into the repository):

   ```bash
   export OPENROUTER_API_KEY=<your OpenRouter key>   # any OpenAI-compatible provider works
   ```

2. Start the application:

   ```bash
   ./gradlew bootRun
   ```

3. Open <http://localhost:8080>.

The AI Tools chat needs internet access (OpenRouter). Ollama is no longer required.

## Users

| Login | Password | Role | What they see |
|---|---|---|---|
| `admin` | `admin` | Administrator | All 5 Asset Management items + the Dynamic Model menu + AI Tools chat |
| `miller` | `1` | Engineer, North Site | Equipment / Requests / Orders (no Sites/Types); for now sees **all** requests — a row-level role scoped by site is not implemented (see below) |
| `brown` | `1` | Engineer, South Site | Same as `miller`, tied to a different site |
| `davis` | `1` | Manager | The full domain menu + AI Tools chat |

## Demo data

Data is created by an idempotent initializer on first start (on an empty DB):

- 3 sites;
- 12 pieces of equipment `EQ-1001`…`EQ-1012`, each with 2 components;
- 20 service requests `SR-1001`…`SR-1020`, covering all 4 statuses; 6 of them are
  overdue and not closed; descriptions contain markdown markup;
- 10 work orders `WO-1001`…`WO-1010`, covering all 5 stages.

## Deliberately not implemented (live blocks)

These items are left as "build it live" tasks for the workshop — not bugs:

- `markdownEditor` for the request description (currently a plain `textArea`);
- `detailLinkRenderer` / `detailButtonRenderer` in the grids;
- a preconfigured "overdue requests" filter;
- a row-level role scoped by site (engineers currently see all requests/orders, not
  just their own site's — this is the expected starting-state behavior);
- a dynamic entity (Dynamic Model);
- a kanban board;
- equipment component assembly/disassembly logic.

## AI Tools: provider and current state

**Current setup: OpenRouter, model `z-ai/glm-5.2`** (configuration keys —
`spring.ai.openai.*`, see `application.properties`).

Measured on 2026-07-28 (a real chat question going through the tool chain "inspect
entities → JPQL → answer"): **~30–37 seconds**, correct answer (verified against the
data). Cost is a fraction of a cent per question; the remaining key balance (~$2) is
enough for hundreds of questions.

Things worth knowing:

- the OpenRouter account allow-list only includes the **z-ai** provider — OpenAI/Anthropic
  models will return 404 `No allowed providers` until the account settings are extended;
- the chat needs **internet access on the stand**; the key comes only from the
- the 30–37 second wait is a pause during the broadcast: plan filler content for it
  (talk through what's happening under the hood: metamodel inspection, JPQL generation
  and validation).

Local Ollama on this hardware was evaluated and rejected: CPU-only (0/37 layers on GPU),
measured 2026-07-24/28 — `qwen3:8b` took 5m45s per LLM turn and the chat answer never
arrived within 10+ minutes; `qwen3:1.7b` answered in ~2.5 minutes but did not call the
JPQL tool and missed the question. Local Ollama is viable again only with a GPU host.

## Resetting / recreating the database

The database is embedded HSQL, stored under `.jmix/`. To bring the stand back to a
clean starting state (schema recreated + demo data regenerated):

```bash
rm -rf .jmix
./gradlew bootRun
```

A full clean rebuild (used before the broadcast or when a build issue is suspected):

```bash
rm -rf .jmix build
./gradlew clean build
./gradlew bootRun
```
