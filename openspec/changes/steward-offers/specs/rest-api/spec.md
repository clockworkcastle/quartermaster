## ADDED Requirements

### Requirement: Offers before work that costs
`GET /api/allowances/offer?action=&units=` SHALL answer Steward's offer for one declared action, and
`POST /api/allowances/offer` with a list of `{action, units}` the offer for them as one plan: whether to ask, why, and
each choice's kind, units, cost, whether it fits and its line (number first), with the API's usage now. It SHALL make
no API calls; an action not declared SHALL be a 400 ProblemDetail.

Checked by: no test yet

#### Scenario: Fits
- **WHEN** "squads" (1 call each, normal) is asked for 12 units with 900 of 1,000 left and 50 spare
- **THEN** `ask` is false and the one choice is All: "12 calls", fits

#### Scenario: Doesn't fit
- **WHEN** a plan of 6 fixtures, 6 results and 75 squads is asked with 110 left and 50 spare
- **THEN** `ask` is true, All isn't offered, and What Fits is "60 calls"

#### Scenario: Unknown action
- **WHEN** `action=nothing` is asked
- **THEN** a 400 whose `detail` names it
