# Design

## Context

Quartermaster already depends on Steward (D22) and answers `/api/allowances` (each API's usage now) for Settings'
usage bars; the kit has `UI.confirm` (a pop-up with a top part, boxes and extras) and `UI.usage` (an API's usage box
with a bar). Steward 0.3 has `steward.offer(action, units, settings)`, `steward.plan(resource).add(...).offer()` and
`Offer` (ask, why, choices). Apps already declare `NavItem`, `ApiKey`... as beans found by type.

## Goals / Non-Goals

**Goals:** any app gets Steward's offers, a pop-up drawing them and cost badges by declaring its actions; one wording.
**Non-Goals:** no Steward change; no running the chosen work for the app; nothing app-specific (no football words).

## Decisions

1. **Actions are found by name.** The template collects `Action` beans by `name()`; two with one name fail start-up
   (a clear message), so an offer can't be ambiguous.
2. **One controller, two shapes.** GET for one action (simple, cacheable by the page), POST for a plan (a list in the
   body, a typed record, never a map). Both answer the same record: `{ask, why, choices[{kind, units, cost, fits,
   text, items}], usage}`; `usage` is the `Steward.Now` the Settings bars already use.
3. **The pop-up builds on `UI.confirm` and `UI.usage`,** so it looks like every other pop-up; choices are the kit's
   radio tiles, the cost goes on the usage bar's lighter "next" piece. It returns a promise of the choice.
4. **Badges ask once per action and units** on the page (a small map), and re-ask after a pop-up resolves, so a
   badge never shows a stale number. With the setting off nothing is asked.
5. **Show API Costs moves here** as a template `AppSetting`; the betting app's own setting goes (same key, so a saved
   "on" carries over).

## Risks / Trade-offs

- **Another request per pop-up.** Small and local; worth it for one source of numbers.
- **Kit size:** if `ui-popups.js` would pass 600 lines, the pop-up goes in `ui-offer.js` (the regression test checks).
