# Proposal

## Why

Steward now answers everything a usage box shows (the counts, the reset, warnings including "runs out early", the
mode, and since 0.6 the usage level), but each app still builds the bar's line and works out Low / Medium / High
itself (the betting app's `settings-page.js`). Every app needs the same box, so the template should draw it from
Steward's answers, and apps should only say what their work costs.

## What Changes

- **`UI.usage({now, ...})`:** given an allowance as `/api/allowances` answers it (Steward's `Now`), the box builds its
  own bar and line, the same in every app: "60 of 1,000 calls used · 940 left · resets 00:00" (daily) or "… · resets
  on 1 Jan" (monthly), and puts Steward's warnings under the bar. The old fields (`used`, `limit`, `text`, `notes`)
  still work for an app that passes its own.
- **The usage level from Steward:** `GET /api/allowances/level?resource=&each=&low=&medium=` answers Steward's `Level`
  (no calls); `UI.usage({level: answer})` draws it: LOW "Low Usage" (green), MEDIUM "Medium Usage" (amber), HIGH "High
  Usage" (red), with Steward's line as its tooltip. The old `[label, kind, tip]` form still works.
- **The mode:** a pooled allowance shows a small "Pooled" badge beside the level, with an ⓘ line ("One key shared by
  everyone"); an individual one shows nothing (the default).

## Out of scope

- The pool's bar and "Yours" for a signed-in user (no app has sign-in yet): when one does.
- The betting app's switch-over: its own change (`usage-from-steward`).

## Capabilities

### New Capabilities
(none)

### Modified Capabilities
- `ui-kit`: the usage box builds its line, level and mode badge from Steward's answers.
- `rest-api`: the usage level endpoint.

## Impact

- `ui-bits.js` (usage box; 275 lines), its gallery example, `ui.test.js`; `AllowancesController` (+ `level`),
  `ApiDocsTest`, `AllowancesControllerTest`; `docs/api-allowance.md`; a line in `docs/decisions.md` (D24's family).
