## 1. Server

- [ ] 1.1 `ActionBreakdown` interface (with `Call` record); `Offers.action(name)` public
- [ ] 1.2 `service/Breakdowns` and `model/BreakdownAnswer` (`@Schema`); duplicate breakdowns fail at start
- [ ] 1.3 `GET /api/allowances/breakdown?action=` (400 undeclared, 404 no breakdown); `docs/openapi.yaml` regenerated
- [ ] 1.4 `BreakdownsTest` (order numbers only the due, counts, priority, duplicates) and `AllowancesControllerTest` cases

## 2. Kit

- [ ] 2.1 `UI.breakdown` in `ui-popups.js`; `ui.js` index; gallery example
- [ ] 2.2 Usage-box rows with `{action}` draw a link opening it
- [ ] 2.3 `ui.test.js` and `templates.test.js` cases (the "Squads Refresh" scenario)

## 3. Docs

- [ ] 3.1 `docs/api-allowance.md` section; `docs/decisions.md` entry (breakdowns are the app's list, the template's answer and pop-up; exit to Steward)
- [ ] 3.2 Update "Checked by" lines; `.\run test` green; `openspec validate action-breakdowns --strict`
