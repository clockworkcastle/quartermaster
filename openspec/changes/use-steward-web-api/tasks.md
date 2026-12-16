## 1. Tests first

- [ ] 1.1 `StewardWebApiTest`: `/api/steward/allowances` answers with a declared allowance, a declared action's confirmation and calls, `/api/allowances` is a 404, an app's own base path wins
- [ ] 1.2 `ApiDocsTest`: the `/api/steward/**` exemption and the "Steward" group
- [ ] 1.3 `ui.test.js` / `cost-badges.test.js`: the kit asks the new URLs

## 2. Move over

- [ ] 2.1 `EnvironmentPostProcessor` with `steward.web.base-path=/api/steward` at lowest precedence; `OpenApiCustomizer` for the "Steward" group
- [ ] 2.2 Kit: `UI.usage`, `UI.offer`, `UI.breakdown`, `cost-badges.js` on the new URLs; their doc comments
- [ ] 2.3 Remove `AllowancesController`, `Offers`, `Breakdowns`, `OfferAnswer` and `AllowancesControllerTest`, `OffersTest`, `BreakdownsTest`; fix any "Checked by:" naming them
- [ ] 2.4 Betting app: its 4 scripts on the new URLs (`settings-page.js`, `football-page.js`, `football-data.js`, `live-post-match.js`) and their tests

## 3. Docs and wrap-up

- [ ] 3.1 `docs/usage/api-allowances.md` and `docs/usage/rest-api.md`: Steward's endpoints, linking Steward's Web API page; D21 note and a new decision
- [ ] 3.2 `openspec validate --all --strict`; `.\run test` green
