## 1. Server

- [ ] 1.1 `GET /api/allowances/level` (`@Operation`; 400 for an unknown allowance or bad bands); `AllowancesControllerTest`; `docs/openapi`-style checks (`ApiDocsTest`)

## 2. Usage box

- [ ] 2.1 `UI.usage({now})`: the bar and its line (daily: the reset time; monthly: the date), Steward's warnings under it; old fields still work
- [ ] 2.2 `UI.usage({level: answer})`: Low / Medium / High in green / amber / red, Steward's line as the tooltip; old form still works
- [ ] 2.3 A "Pooled" badge with its ⓘ line for a pooled allowance
- [ ] 2.4 `ui.test.js` (the two scenarios, a monthly reset, Pooled), gallery example

## 3. Docs

- [ ] 3.1 `docs/api-allowance.md` (the usage box from Steward), `docs/decisions.md` note; spec "Checked by"; `.\run test` green
