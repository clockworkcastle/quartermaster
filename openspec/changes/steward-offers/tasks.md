# Tasks

## 1. Action beans and the offer answer

- [x] 1.1 Tests (`AllowancesControllerTest`, `ApiDocsTest`): one action fits (All, "12 calls"); a plan that doesn't fit (What Fits "60 calls", no All); an unknown action is a 400 naming it; no API calls made; two actions with one name fail start-up
- [x] 1.2 Collect `Action` beans by name (`LocalAppAutoConfiguration`)
- [x] 1.3 The offer answer record and the GET/POST endpoints on `AllowancesController`

## 2. The offer pop-up

- [x] 2.1 Tests (`ui.test.js`): What Fits and Not Now shown with their lines; picking resolves the choice; Not Now and Cancel resolve null; an offer that doesn't ask resolves All without a pop-up unless `always`
- [x] 2.2 `UI.offer` on `UI.confirm` and `UI.usage` (a new `ui-offer.js` if `ui-popups.js` would pass 600 lines); in the gallery

## 3. Show API Costs and the badges

- [ ] 3.1 Tests (`settings.test.js`, `ui.test.js`): the General setting, off by default, kept; a `data-action` button gets "1 call"; off: no badge
- [ ] 3.2 The `AppSetting` and the badge script in the kit (same key the betting app uses)

## 4. Docs and check

- [ ] 4.1 `docs/`: how an app declares actions and uses `UI.offer`; a decision (Steward's offers through the template)
- [ ] 4.2 `openspec validate --all --strict`; `.\run test` green
