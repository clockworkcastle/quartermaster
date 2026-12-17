# Proposal: Badges From Steward's Prices

## Why

Show API Costs puts Steward's cost on each button that spends calls, but the page has to say how many units the button
stands for (`data-action="post-match" data-units="5"`), so it works the count out itself (5 = stats, events and
commentary). Steward can now price an action from its fields (`/api/allowances/actions/{action}/price`), so a button
should say what it does, not what it costs.

## What Changes

- **A badge from what the button does:** `data-action` plus `data-field-<name>` attributes (the action class's fields,
  such as `data-field-commentary="true"`), priced by Steward's `/price`. No `data-units` needed: one run of the action.
- **`data-units` still works** for a count that's a fact of the work (the matches ticked), times the action's price.
- **`data-cost-text`** (a whole plan Steward has priced) stays as it is.
- Asked once per action and fields on the page; `CostBadges.refresh()` asks again.

## Capabilities

### Modified Capabilities
- `ui-kit`: Show API Costs badges priced from the button's action and fields.

## Impact

`static/core/js/cost-badges.js`, `cost-badges.test.js`, `docs/usage/api-allowances.md`, the `ui-kit` spec. Apps that
set `data-units` to a count they priced themselves move to fields (the betting app's Post-Match button: its own change,
with `PostMatch` taking its feeds as fields).

**Out of scope:** learnt costs on badges ("~72 calls" stays `data-cost-text`, from the work's own estimate); the
"doesn't fit" wording (the confirmation pop-up says it before anything runs).
