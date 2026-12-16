## Context

Steward's `web-api` change serves allowances, confirmations, calls lists and usage level under `steward.web.base-path`,
with plain records of the same fields as the template's `OfferAnswer`. The template's `/api` rules (D21) say every
`/api` URL answers an `ApiAnswer`, enforced by `ApiDocsTest`; `App.getJson` unwraps an `ApiAnswer` (the `Api-Answer`
header) and hands any other JSON over as it is.

## Decisions

1. **Mount at `/api/steward`, not wrap.** The template sets the default in `local-app-defaults.properties`, loaded by
   its auto-configuration (`@PropertySource`), so it applies however the app starts (`LocalApp.run` or a test's
   `@SpringBootTest`) and an app's own `steward.web.base-path` wins. Wrapping each answer in `ApiAnswer` would need a
   controller per endpoint (the copy we're removing); a body advice that rewrites Steward's answers was rejected as
   surprising.
2. **`ApiDocsTest` needs no exemption:** it checks the template's own controllers, and Steward's isn't one. D21 notes
   the exception (D25 says why).
3. **springdoc group "Steward"** via a small `OpenApiCustomizer` that tags Steward's paths, so Swagger UI doesn't show
   "steward-web-controller".
4. **Kit URLs only.** `UI.usage`, `UI.offer`, `UI.breakdown` and `cost-badges.js` change URLs:
   `/api/allowances` → `/api/steward/allowances`, `offer?action=&units=` → `actions/{action}/confirmation?units=`,
   `POST offer` → `POST confirmation`, `breakdown?action=` → `actions/{action}/calls`,
   `level?resource=` → `allowances/{resource}/level`.

## Risks / Trade-offs

- `/api/steward` answers look different from the rest of `/api` (no `data`/`meta`). Accepted: the kit handles both,
  and one exemption is cheaper than a copy of Steward's API.
