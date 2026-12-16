## REMOVED Requirements

### Requirement: Offers before work that costs
**Reason**: Steward serves it (`GET /api/steward/actions/{action}/confirmation`, `POST /api/steward/confirmation`).
**Migration**: Call Steward's endpoints; the answer has the same fields.

### Requirement: Breakdown of an action's calls
**Reason**: Steward serves it (`GET /api/steward/actions/{action}/calls`).
**Migration**: Call Steward's endpoint; the answer is unchanged.

### Requirement: Usage level
**Reason**: Steward serves it (`GET /api/steward/allowances/{resource}/level`).
**Migration**: Call Steward's endpoint; the answer is unchanged.

## ADDED Requirements

### Requirement: Steward's web API at /api/steward
The template SHALL serve Steward's web API under `/api/steward` unless the app sets `steward.web.base-path`, and SHALL
serve no allowance endpoints of its own.

Checked by: `StewardWebApiTest`

#### Scenario: Default
- **WHEN** an app sets nothing and `GET /api/steward/allowances` is asked
- **THEN** 200 with each allowance, and `GET /api/allowances` is a 404

#### Scenario: The app's own path
- **WHEN** the app sets `steward.web.base-path: /steward`
- **THEN** `GET /steward/allowances` answers

### Requirement: Steward's answers in the API docs
`/api/steward/**` SHALL be listed in a "Steward" group and SHALL be the only `/api` URLs allowed to answer without an
`ApiAnswer`.

Checked by: `StewardWebApiTest` (the group), `ApiDocsTest` (the template's own URLs)

#### Scenario: Swagger UI
- **WHEN** the API docs are read
- **THEN** `/api/steward/allowances` is in the "Steward" group and every other `/api` URL answers an ApiAnswer
