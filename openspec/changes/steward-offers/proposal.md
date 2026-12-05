# Proposal: Steward's offers for every app

## Why

Steward 0.3 can answer, before work that costs, whether to ask the person, why, and their choices (`Offer`, `Plan`),
but nothing in Quartermaster passes that on. Each app would build its own cost endpoint, pop-up and cost badges, and
they'd drift apart (the betting app has four ways of adding up a cost today). Every app with a rationed API needs the
same three things, so they belong here in a generic form.

## What Changes

- **Actions as beans.** An app declares each piece of work that spends calls as a Steward `Action` bean (its API,
  cost per unit, priority, "up to"). The template finds them by type, like `NavItem` and `ApiKey`.
- **An offer answer.** `GET /api/allowances/offer?action=<name>&units=<n>` answers Steward's offer for one action;
  `POST /api/allowances/offer` with `[{action, units}]` answers a plan's offer for several. Each: whether to ask, why,
  the choices (All, What Fits, Important Only, Not Now) with cost, whether it fits and its line, number first, plus the
  API's usage now. A record, `@Tag`/`@Operation`; an unknown action is a 400 ProblemDetail. No API calls.
- **An offer pop-up in the kit.** `UI.offer(...)` draws a pop-up from an offer: the usage box (`UI.usage`) with the
  cost on its bar, Steward's why, the choices, and resolves with the one picked (null for Not Now or Cancel).
  `always: true` shows it even when Steward wouldn't ask (an app that wants every run confirmed).
- **Cost badges in the kit.** A button marked `data-action` (and `data-units`) gets a small badge with Steward's cost
  for it, number first, when the General setting **Show API Costs** is on (moved here from the betting app; off by
  default).

## Capabilities

### New Capabilities
- (none)

### Modified Capabilities
- `app-extension`: Beans found by type: Steward `Action` beans too.
- `rest-api`: Typed, documented answers: the offer answer.
- `ui-kit`: the offer pop-up and cost badges (new requirements).
- `settings-and-keys`: Show API Costs as a General setting.

## Out of scope

- Changes to Steward itself (if `Offer`/`Plan` miss something, that's a Steward change first).
- Running the chosen work: the app does that, and Steward checks it again when it runs.
- Learnt costs and runs beyond what apps already do; anything running by itself.

## Impact

- Java: `controller/AllowancesController` (the offer answers), a record for the answer, `LocalAppAutoConfiguration`
  (Action beans), the General setting.
- Kit: `ui-popups.js` (or a new `ui-offer.js` if that would pass 600 lines), `ui-bits.js` (badges), `settings.js`.
- Tests: `AllowancesControllerTest`, `ApiDocsTest`, `ui.test.js`, `settings.test.js`; the gallery shows the pop-up.
- Apps: the betting app then registers its actions, uses `UI.offer` and drops its own badge script (its
  `costs-from-steward` change).
