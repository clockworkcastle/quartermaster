# Design

## Context

`Offers` already collects the app's Steward `Action` beans by name and answers `/api/allowances/offer`; `UI.offer` and
the usage box are the kit's. A breakdown is the same pattern one level down: the app says which calls, the template
answers and draws.

## Goals / Non-Goals

**Goals:** a generic, app-supplied list of an action's calls, with priority and order from Steward's declaration, an
endpoint and a kit pop-up, opened from usage-box rows. **Non-Goals:** past calls; changes to Steward.

## Decisions

- **Extension point (first version; now Steward 0.4's `Breakdown`, with a reason for a call not due):** `public interface ActionBreakdown { String action(); List<Call> calls(); record Call(String
  label, String why, String group, boolean due) {} }` in the template's extension package. The app returns calls in the
  order its work makes them (the order What Fits cuts). Two breakdowns for one action → startup `IllegalStateException`,
  like duplicate actions.
- **`Breakdowns` service** (`ObjectProvider<ActionBreakdown>`, `Offers` for the declared `Action`): `breakdown(name)` →
  `BreakdownAnswer(action, api, priority, due, total, List<Item(order, label, why, group, due)>)`; `order` counts the
  due calls from 1, null for the rest. `Offers` gets a public `action(name)` (it has a private one).
- **Endpoint** on `AllowancesController` (`@Operation`, record answer, `ProblemDetail` errors: 400 unknown action via
  `IllegalArgumentException`, 404 via `ErrorResponseException(NOT_FOUND)`).
- **Kit:** `UI.breakdown` in `ui-popups.js` (fetches, then `modal`); priority badge words: Essential / Normal / Optional
  priority. Usage rows: third element `{action}` → `UI.link` calling `UI.breakdown({action, title})` with title
  "<Action> Refresh" unless the row gives one. Kit scripts stay under 600 lines.
- **Exit (D20):** if a second app needs What Fits per item, move the items into Steward (an itemised `Plan`); the
  answer's shape stays.

## Risks / Trade-offs

- The app's list can drift from what its work really calls: the app should build its work from the same list (the
  betting app does) and run each part as its Steward action, so Steward's declared-vs-learnt warning catches drift.
