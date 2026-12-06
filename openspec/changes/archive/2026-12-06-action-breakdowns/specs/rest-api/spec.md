## ADDED Requirements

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
