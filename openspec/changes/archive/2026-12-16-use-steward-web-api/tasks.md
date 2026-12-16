## 1. Tests first

- [x] 1.1 `StewardWebApiTest`: `/api/steward/allowances` answers with a declared allowance, a declared action's confirmation and calls, `/api/allowances` is a 404, an app's own base path wins
- [x] 1.2 The "Steward" group in the API docs (`StewardWebApiTest`); `ApiDocsTest` unchanged (it checks only the template's own controllers)
- [x] 1.3 `ui.test.js` / `cost-badges.test.js`: the kit asks the new URLs

## 2. Move over

- [x] 2.1 `steward.web.base-path=/api/steward` in `LocalApp.springDefaults`; the API docs' customizer groups it as "Steward"
- [x] 2.2 Kit: `UI.usage`, `UI.offer`, `UI.breakdown`, `cost-badges.js` on the new URLs; their doc comments
- [x] 2.3 Remove `AllowancesController`, `Offers`, `Breakdowns`, `OfferAnswer` and `AllowancesControllerTest`, `OffersTest`, `BreakdownsTest`; fix any "Checked by:" naming them
- [x] 2.4 Betting app: its 4 scripts on the new URLs (`settings-page.js`, `football-page.js`, `football-data.js`, `live-post-match.js`) and their tests

## 3. Docs and wrap-up

- [x] 3.1 `docs/usage/api-allowances.md` and `docs/usage/rest-api.md`: Steward's endpoints, linking Steward's Web API page; D21 note and a new decision
- [x] 3.2 `openspec validate --all --strict`; `.\run test` green
