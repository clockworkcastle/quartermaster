## ADDED Requirements

### Requirement: Required or optional keys
Each API key in Setup and Settings SHALL show a badge beside its name: "Required" for a key the app needs, "Optional"
for one it works without, with a tooltip saying which.

Checked by: no test yet

#### Scenario: One of each
- **WHEN** the app declares GOAL API (required) and The Odds API (optional)
- **THEN** GOAL API shows "Required" and The Odds API "Optional", whether or not their keys are saved
