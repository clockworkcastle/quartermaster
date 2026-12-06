## 1. Server

- [x] 1.1 `ActionBreakdown` interface (with `Call` record); `Offers.action(name)` public
- [x] 1.2 `service/Breakdowns` and `model/BreakdownAnswer` (`@Schema`); duplicate breakdowns fail at start
- [x] 1.3 `GET /api/allowances/breakdown?action=` (400 undeclared, 404 no breakdown); `docs/openapi.yaml` regenerated
- [x] 1.4 `BreakdownsTest` (order numbers only the due, counts, priority, duplicates) and `AllowancesControllerTest` cases

## 2. Kit

- [x] 2.1 `UI.breakdown` in `ui-popups.js`; `ui.js` index; gallery example
- [x] 2.2 Usage-box rows with `{action}` draw a link opening it
- [x] 2.3 `ui.test.js` and `templates.test.js` cases (the "Squads Refresh" scenario)

## 3. Docs

- [x] 3.1 `docs/api-allowance.md` section; `docs/decisions.md` entry (breakdowns are the app's list, the template's answer and pop-up; exit to Steward)
- [x] 3.2 Update "Checked by" lines; `.\run test` green; `openspec validate action-breakdowns --strict`

## 4. Into Steward 0.4

- [x] 4.1 Steward 0.4.0 (`Breakdown`, its answer, `notDueBecause`); `ActionBreakdown` and `BreakdownAnswer` removed; `Breakdowns` answers Steward's `Breakdown` beans
- [x] 4.2 The pop-up shows the app's reason for a call that isn't due; `ui.test.js`; `BreakdownsTest`; docs and D24 note
