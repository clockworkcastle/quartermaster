## ADDED Requirements

### Requirement: Usage level
`GET /api/allowances/level?resource=&each=&low=&medium=` SHALL answer Steward's usage level for a run costing `each`
against the bands (runs per period). It SHALL make no API calls; an unknown allowance or bad bands SHALL be a 400.

Checked by: `AllowancesControllerTest`, `ApiDocsTest`

#### Scenario: Odds
- **WHEN** `resource=odds-api&each=23&low=60&medium=25` on 500 credits a month
- **THEN** the answer is HIGH, 21 runs, "about 21 a month at 23 credits each"
