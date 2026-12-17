## 1. Keys

- [ ] 1.1 `ApiKey.required()` (default true); `ApiKeys.requiredSet()`; `SetupState` uses it
- [ ] 1.2 `KeyStatus.required` in `/api/settings`; `openapi.yaml` regenerated
- [ ] 1.3 Tests: `ApiKeysTest` (an optional key missing still counts as set), `PagesTest` (app opens without the optional key)

## 2. Pages

- [ ] 2.1 `settings.js`: Required / Optional badge (kit `UI.badge`) beside each key's name, in Setup and Settings, with its tooltip
- [ ] 2.2 JS test: one required and one optional key show the right badges

## 3. Docs

- [ ] 3.1 `docs/` (API keys) and `docs/decisions.md`
