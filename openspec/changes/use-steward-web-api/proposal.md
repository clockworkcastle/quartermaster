## Why

The template has its own copy of Steward's logic: `Offers` finds actions by name and builds plans, `Breakdowns` finds
calls lists, `OfferAnswer` shapes the answer, and `AllowancesController` serves them. Steward now serves all of that
itself (its `web-api` change). The template should keep only what is its own: API keys, the UI and tracing.

## What Changes

- **Removed:** `AllowancesController`, `Offers`, `Breakdowns`, `OfferAnswer` and their tests. `/api/allowances…` is gone.
- **Steward's web API at `/api/steward`:** the template sets `steward.web.base-path` to `/api/steward` as a default an
  app can still change.
- **The kit reads Steward:** the usage box, offer pop-up, breakdown pop-up and cost badges call `/api/steward/…`.
  The answers have the same fields, so only the URLs change. `App.getJson` already hands over an answer that isn't an
  `ApiAnswer` as it is.
- **API docs:** `ApiDocsTest` accepts Steward's endpoints under `/api/steward` without `ApiAnswer` (they're Steward's
  format); springdoc lists them under a "Steward" group.
- **Stays in the template:** API keys (`ApiKey` beans, Settings, Setup), Show API Costs, the kit's drawing, and
  `ApiCalls` tracing.
- **Docs:** `docs/usage/api-allowances.md` and `rest-api.md` point to Steward's endpoints; a decision records why.

## Capabilities

### Modified Capabilities
- `rest-api`: offers, breakdowns and usage level now come from Steward's web API at `/api/steward`.
- `ui-kit`: the usage box reads Steward's allowance answer.
- `app-extension`: Steward finds `Action` and `Calls` beans, not the template.

## Out of Scope

- Changing what the pop-ups and badges look like or say.
- The betting app's move (its own `steward-endpoints` change; until then it is updated only for the new URLs).
- Hosted mode: when it comes, its sign-in covers `/api/steward` like any other URL.

## Impact

Needs Steward with `web-api`. Breaks any app calling `/api/allowances…` (only the betting app; updated in the same
build). Drops about 250 lines from the template.
