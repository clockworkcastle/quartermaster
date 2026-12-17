## MODIFIED Requirements

### Requirement: The usage box draws Steward's answers
Given an allowance as `/api/allowances` answers it, `UI.usage` SHALL draw its bar and line itself (used of
limit, left, and the reset: a time for a daily allowance, a date for a monthly one) and Steward's warnings under it;
given a usage level answer, it SHALL show Low / Medium / High Usage in green / amber / red with Steward's line as the
tooltip; it SHALL show the allowance's mode as a badge, "Individual" or "Pooled".

Checked by: `ui.test.js`

#### Scenario: A daily allowance
- **WHEN** GOAL API (1,000 a day) has spent 60, resets at 00:00 UTC, and warns "At this rate it runs out around 16:40, 7 hours before it resets."
- **THEN** the bar reads "60 of 1,000 calls used · 940 remaining · resets 00:00" with that warning under it

#### Scenario: High usage
- **WHEN** the level answer is HIGH, "about 21 a month at 23 credits each"
- **THEN** the badge reads "High Usage" in red, with that line as its tooltip

#### Scenario: Mode
- **WHEN** GOAL API's answer has mode INDIVIDUAL and another's POOLED
- **THEN** the first box shows an "Individual" badge and the second a "Pooled" badge
