# Jmix 3.0 in Action — Workshop Walkthrough

This repository is the live stand from the **"Jmix 3.0 in Action: New Features, AI Agents, and
Dynamic Data Model"** workshop (August 26, 2026).

📺 **Recording:** https://www.youtube.com/watch?v=0ctyyendjXU

Everything below happened live on air, in this order. Two git tags let you replay it:

| Ref | What it is |
|---|---|
| tag `live-base` | The starting point — exactly what we began the broadcast with |
| tag `as-aired-20260826` | The final state — everything built during the hour |

To follow along yourself: `git checkout -b my-run live-base` and walk the steps below.

## 0. The application

An equipment-tracking app for a coffee-shop chain: sites, machines with components (espresso
machines, grinders, refrigerators, compressors), service requests, work orders. Demo data is
generated on first start; users are listed in the README.

## 1. A bare AI agent implements a feature

With **no Jmix-specific context** installed (no `CLAUDE.md`, no skills), we gave Claude Code
this prompt:

```
Add an "Escalate" action to the Service Requests list view: the user selects a request and
clicks Escalate. The action must: be applicable only to overdue open requests (due date in
the past, status not DONE/CANCELLED) - show a warning notification otherwise; set the
request's priority to CRITICAL; prepend the line "[ESCALATED on <today's date>]" to the
description; save the change and refresh the list. Verify with ./gradlew build run in the
foreground.
```

The result *worked* — build green, feature functional. But it was not idiomatic Jmix:
business logic sat in the view controller, and the result of `dataManager.save()` was thrown
away. Working code is not the same as right code.

## 2. UI tips & tricks of Jmix 3.0 (while the agent worked)

Three small features, each a one-tag change:

- **detailLinkRenderer** — a grid column becomes a deep link to the detail view:
  ```xml
  <column property="serialNumber">
      <detailLinkRenderer viewId="Equipment.detail"/>
  </column>
  ```
- **markdownEditor** — replace a `textArea` with a markdown editor, same binding:
  ```xml
  <markdownEditor id="descriptionField" property="description" height="20em"/>
  ```
- **GenericFilter fluent builder API** — a filter configuration built in code and registered
  at runtime (see `ServiceRequestListView.onInit()` on the `as-aired-20260826` tag). The
  chosen configuration lands in the URL, so a filtered list is a shareable link.

## 3. The skill pack: putting the agent on rails

The [Jmix Agent Toolkit](https://github.com/jmix-framework/jmix-agent-toolkit) (branch `v3`
for Jmix 3) drops a `CLAUDE.md` and a set of skills into the project. Install it from Studio:
**Jmix tool window → Settings → AI Agents Toolkit** — or copy `content/` from the repository.

Then the same agent reviewed its own work:

```
Review your Escalate implementation against jmix-create-service and jmix-create-list-view
skills only, fix deviations, foreground build.
```

It found both deviations itself — moved the logic into a `@Service`, stopped discarding the
save result — and the build stayed green. Same model, same task; the only change was the rails.

Keep review prompts narrow: a full audit against all skills takes many times longer.

## 4. Row-level security, by hand

Some things are faster to click than to prompt. A row-level role created in the running
application (Security → Row-level roles), with one JPQL policy on `ServiceRequest`:

```
{E}.equipment.site.id in (select u.site.id from User u where u.username = :current_user_username)
```

`current_user_username` is built into the platform. After re-login, an engineer sees only
their own site's requests — in every list, lookup and API, application-wide.

Note: the role applies on the **next login**.

## 5. Dynamic Model: a new entity with zero restarts

In **Dynamic model → Dynamic model settings** we created a `PressureTest` entity at runtime:
three attributes (`testNumber` String / instance name, `testedAt` LocalDate, `equipment` — a
reference to the *compiled* `Equipment` JPA entity), both List and Detail views with a menu
item, then **Apply → Apply changes**. No restart, no deployment: the menu item appears, the
views work, records save, and the dynamic entity gets a real table in the database — the
static model stays untouched.

Gotchas we met so you don't have to:

- the reference attribute type is called **Entity** in the editor (docs say "Reference");
- declare **both** List and Detail views before Apply — with List only, Create fails;
- every Apply publishes a new *model version* (full snapshot, one active) — that's the
  versioning, not garbage;
- **collection attributes did not work for us on air** — treat collections in the dynamic
  model as unsupported until verified against the current docs.

## 6. AI inside the application: AI Tools add-on

The AI Tools chat answers natural-language questions over live data: it inspects the
metamodel, generates a **validated, read-only JPQL** query and runs it under the same
security as the logged-in user.

Configuration is three lines in `application.properties` (OpenAI-compatible endpoint):

```properties
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.api-key=${OPENROUTER_API_KEY:}
spring.ai.openai.chat.model=z-ai/glm-5.2
```

The add-on is model-agnostic — swap the model id for any provider yours allows. For
NL-to-database work an inexpensive open-weight model matches flagship APIs at a fraction of
the cost, and a small local model on ordinary hardware handles it too: on-prem is a real
deployment option, not a slide.

## 7. Bonus: a Kanban board by the agent

The Kanban add-on board over work orders — built by the agent from one prompt (see the
`as-aired-20260826` tag): enum-driven columns, drag-and-drop with `autoSave`, the engineer's
full name on cards via a computed `@JmixProperty`. Twenty-ish lines of XML. Price the
alternative without the add-on — a custom drag-and-drop component with persistence wiring —
and the Enterprise subscription math does itself.

## What's free and what's Enterprise

- **Free**: everything in sections 1–3 and 6 (UI components, filter API, AI Tools add-on —
  you bring your own LLM), plus the agent toolkit.
- **Enterprise**: Dynamic Model (section 5) and Kanban (section 7).

Trial and details: [jmix.io](https://www.jmix.io).
