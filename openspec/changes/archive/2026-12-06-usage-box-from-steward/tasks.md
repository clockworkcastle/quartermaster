## 1. Server

- [x] 1.1 `GET /api/allowances/level` (`@Operation`; 400 for an unknown allowance or bad bands); `AllowancesControllerTest`; `docs/openapi`-style checks (`ApiDocsTest`)

## 2. Usage box

- [x] 2.1 `UI.usage({now})`: the bar and its line (daily: the reset time; monthly: the date), Steward's warnings under it; old fields still work
- [x] 2.2 `UI.usage({level: answer})`: Low / Medium / High in green / amber / red, Steward's line as the tooltip; old form still works
- [x] 2.3 A "Pooled" badge with its ⓘ line for a pooled allowance
- [x] 2.4 `ui.test.js` (the two scenarios, a monthly reset, Pooled)

## 3. Docs

- [x] 3.1 `docs/api-allowance.md` (the usage box from Steward), `docs/decisions.md` note; spec "Checked by"; `.\run test` green
