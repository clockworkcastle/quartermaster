# Proposal

## Why

An app's usage box says what each piece of work costs ("42 calls (max) per squads refresh") but not which calls those
are. Any app with an outside API benefits from letting the user click a cost and see every call behind it, why it's
made, how important it is and which would be cut first, so they can see how they use the API.

## What Changes

- **Steward `Breakdown` bean (app extension; moved into Steward 0.4 the same day, it was first Quartermaster's
  `ActionBreakdown`):** an app may declare, for one of its Steward actions, the list of calls that
  action would make, in order: each with a label, what it's for, an optional group and whether it's due now. The app
  works the list out from its own data; the template never needs to know the domain.
- **`GET /api/allowances/breakdown?action=`:** the template's answer for one action: the API, the action's priority (its
  Steward `Action`), and the calls, the due ones numbered in the order What Fits takes them, with counts (due, all). No
  API calls. Undeclared action → 400; a declared action with no breakdown → 404.
- **`UI.breakdown({action, title})`:** the kit's pop-up for that answer: a priority badge, the calls grouped, numbered,
  each marked "due now" or "saved: skipped now".
- **Usage box rows can open it:** a `Footers.usage` / `UI.usage` cost row may name its action (`[text, bold,
  {action}]`); its text is then a link opening `UI.breakdown` for it.

## Out of scope

- A record of calls already made (needs a table; traces hold names and timings only).
- Steward knowing the items (an itemised Steward plan, where What Fits names the exact items kept): the exit if a
  second app needs What Fits per item. The breakdown's shape (label, group, due, in order) is what that would take.
- Calls made outside any declared action (a Steward follow-up, in the ideas backlog).

## Capabilities

### New Capabilities
(none)

### Modified Capabilities
- `app-extension`: Steward `Breakdown` beans join the beans the template finds by type.
- `rest-api`: the breakdown endpoint.
- `ui-kit`: `UI.breakdown`, and usage-box rows that open it.

## Impact

- New: `service/Breakdowns` (Steward's `Breakdown` beans, Steward's answer), the endpoint on
  `AllowancesController`; `docs/openapi.yaml` regenerated.
- Kit: `ui-popups.js` (308 lines) gains `breakdown`; `ui-bits.js` (271) usage rows; gallery example; `ui.js` index.
- Docs: `docs/api-allowance.md` section; a decision in `docs/decisions.md`.
- Nothing app-specific: labels and groups are the app's own words.
