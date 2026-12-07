# rest-api Specification

## Purpose
The JSON API the pages use: one format for every answer, typed and documented for Swagger, and errors in one standard shape.

## Requirements

### Requirement: Typed, documented answers
Every `/api` endpoint SHALL answer an `ApiAnswer<T>` of a typed record (never a `String`, `ResponseEntity<String>` or `Map`; `GET /api/settings`'s `data` is a map, since apps add their parts) and SHALL have a `@Tag` group and an `@Operation` summary with examples. The OpenAPI docs SHALL list `/api` URLs only and SHALL show the record's shape inside `data`.

Checked by: `ApiDocsTest`, `PagesTest`

#### Scenario: A hand-built answer
- **WHEN** a controller adds `GET /api/notes` returning `ResponseEntity<String>`
- **THEN** `ApiDocsTest` fails naming it

### Requirement: One top level
Every successful `/api` answer SHALL be `{"data": {...}, "meta": {...}}` in camelCase: `data` always an object (a list in `data.items`, with `totalItems`, `itemsPerPage`, `pageIndex` and `totalPages` when it pages), `meta` only with what applies (`asOf`, `source`, `usage`, `warnings`) and left out when empty, and no `status` in the body. Errors SHALL stay Problem Details. Every answer SHALL carry the `Api-Answer: 1` header.

Checked by: `ApiAnswerTest`, `PagesTest`

#### Scenario: A page of 240
- **WHEN** page 2 of 240 items is answered 50 at a time
- **THEN** the answer is `{"data": {"items": [...50...], "totalItems": 240, "itemsPerPage": 50, "pageIndex": 2, "totalPages": 5}}` with no `meta`

#### Scenario: Where it came from
- **WHEN** an answer's data was fetched from an API at 09:00 and spent 2 calls with 478 remaining
- **THEN** `meta` is `{"asOf": "2026-12-03T09:00:00Z", "source": "...", "usage": {"spent": 2, "remaining": 478}}`

### Requirement: The kit unwraps
`App.getJson` and `App.sendJson` SHALL resolve to `data` for an answer marked `Api-Answer: 1` (and to the body for one that isn't), and `App.getAnswer` SHALL resolve to `{data, meta}`.

Checked by: `app.test.js`

#### Scenario: Remaining credits
- **WHEN** a page calls `App.getJson('/api/quota')` and the answer is `{"data": {"remaining": 481}}`
- **THEN** it gets `{remaining: 481}`

### Requirement: ProblemDetail errors
Errors SHALL be ProblemDetail (`application/problem+json`): `IllegalArgumentException` 400, `IllegalStateException` 503, `ErrorResponseException` its own status. Messages SHALL NOT contain keys, SQL or stack traces.

Checked by: `ApiErrorsTest` (the message only, no stack trace); the betting app's `GoalApiClientTest` (no key in errors)

#### Scenario: Bad id
- **WHEN** `GET /api/notes/../x` throws IllegalArgumentException("Invalid id: ../x")
- **THEN** the answer is 400 with `detail` "Invalid id: ../x"

### Requirement: Pages show the reason
The page script SHALL show an error's `detail` to the user.

Checked by: `app.test.js`

#### Scenario: Refused
- **WHEN** `App.sendJson` gets a 503 with detail "GOAL API is down"
- **THEN** the promise rejects with that message, shown in a toast

### Requirement: Offers before work that costs
`GET /api/allowances/offer?action=&units=` SHALL answer Steward's offer for one declared action, and
`POST /api/allowances/offer` with a list of `{action, units}` the offer for them as one plan: whether to ask, why, and
each choice's kind, units, cost, whether it fits and its line (number first), with the API's usage now. It SHALL make
no API calls; an action not declared SHALL be a 400 ProblemDetail.

Checked by: `OffersTest`, `AllowancesControllerTest`, `ApiDocsTest`

#### Scenario: Fits
- **WHEN** "squads" (up to 1 call each, normal) is asked for 12 units with 900 of 1,000 remaining and 50 spare
- **THEN** `ask` is false and the one choice is All: "up to 12 calls · 850 remaining", fits

#### Scenario: Doesn't fit
- **WHEN** a plan of 6 fixtures, 6 results and 75 squads is asked with 110 remaining and 50 spare
- **THEN** `ask` is true, All isn't offered, and What Fits is "60 calls · squads 48 of the 75"

#### Scenario: Unknown action
- **WHEN** `action=nothing` is asked
- **THEN** a 400 whose `detail` names it

### Requirement: Breakdown of an action's calls
`GET /api/allowances/breakdown?action=` SHALL answer Steward's breakdown of a declared action's calls (Steward 0.4's
answer: priority, unit, each call due or not and why not, the due ones numbered in What Fits' order, and their cost). It SHALL make no API calls. An action not
declared SHALL be a 400 and one with no breakdown a 404 ProblemDetail.

Checked by: `BreakdownsTest`, `AllowancesControllerTest`, `ApiDocsTest`

#### Scenario: Squads
- **WHEN** "squads" (normal priority) lists Peterborough (due), Brentford (not due) and Oxford (due), in that order
- **THEN** the answer has priority "NORMAL", 2 due of 3, Peterborough numbered 1, Oxford 2 and Brentford unnumbered

#### Scenario: No breakdown
- **WHEN** "highlights" is declared but has no breakdown
- **THEN** a 404 whose `detail` says so

### Requirement: Usage level
`GET /api/allowances/level?resource=&each=&low=&medium=` SHALL answer Steward's usage level for a run costing `each`
against the bands (runs per period). It SHALL make no API calls; an unknown allowance or bad bands SHALL be a 400.

Checked by: `AllowancesControllerTest`, `ApiDocsTest`

#### Scenario: Odds
- **WHEN** `resource=odds-api&each=23&low=60&medium=25` on 500 credits a month
- **THEN** the answer is HIGH, 21 runs, "about 21 a month at 23 credits each"
