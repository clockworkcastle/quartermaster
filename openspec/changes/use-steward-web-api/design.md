## Context

Steward's `web-api` change serves allowances, confirmations, calls lists and usage level under `steward.web.base-path`,
with plain records of the same fields as the template's `OfferAnswer`. The template's `/api` rules (D21) say every
`/api` URL answers an `ApiAnswer`, enforced by `ApiDocsTest`; `App.getJson` unwraps an `ApiAnswer` (the `Api-Answer`
header) and hands any other JSON over as it is.

## Decisions

1. **Mount at `/api/steward`, not wrap.** The template sets the default with an `EnvironmentPostProcessor` at the
   lowest precedence, so an app's own `steward.web.base-path` wins. Wrapping each answer in `ApiAnswer` would need a
   controller per endpoint (the copy we're removing); a body advice that rewrites Steward's answers was rejected as
   surprising.
2. **`ApiDocsTest` exempts `/api/steward/**`** from the `ApiAnswer` rule (still requires a named group). A note in D21
   says why: they are Steward's, documented in Steward.
3. **springdoc group "Steward"** via a small `OpenApiCustomizer` that tags Steward's paths, so Swagger UI doesn't show
   "steward-web-controller".
4. **Kit URLs only.** `UI.usage`, `UI.offer`, `UI.breakdown` and `cost-badges.js` change URLs:
   `/api/allowances` → `/api/steward/allowances`, `offer?action=&units=` → `actions/{action}/confirmation?units=`,
   `POST offer` → `POST confirmation`, `breakdown?action=` → `actions/{action}/calls`,
   `level?resource=` → `allowances/{resource}/level`.

## Risks / Trade-offs

- `/api/steward` answers look different from the rest of `/api` (no `data`/`meta`). Accepted: the kit handles both,
  and one exemption is cheaper than a copy of Steward's API.
