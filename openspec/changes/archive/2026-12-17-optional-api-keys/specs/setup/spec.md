## MODIFIED Requirements

### Requirement: When the app counts as set up
The app SHALL count as set up when a storage place is chosen, every **required** `ApiKey` is saved and every `ReadyCheck` passes. An `ApiKey` is required unless it says otherwise (`required()` false). Until then its own pages SHALL redirect to `/setup`. The template's own pages, files, `/api` and the API docs (`/v3/api-docs` and its `.yaml`) SHALL NOT redirect.

Checked by: `PagesTest`, `ApiKeysTest`

#### Scenario: Missing key
- **WHEN** storage is chosen but the app's one API key isn't saved
- **THEN** `GET /notes` redirects to `/setup`, and `GET /api/settings` and `GET /v3/api-docs.yaml` answer 200

#### Scenario: All done
- **WHEN** storage is chosen, the key saved and every ReadyCheck passes
- **THEN** `/notes` opens, and `/setup` redirects to `/settings`

#### Scenario: Optional key missing
- **WHEN** storage is chosen, the required key is saved and an optional key isn't
- **THEN** `/notes` opens
