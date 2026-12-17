## MODIFIED Requirements

### Requirement: Cost badges
With Show API Costs on, a button marked `data-action` (with its fields as `data-field-*` and a count as `data-units`),
or with a line Steward has already given (`data-cost-text`), SHALL carry a small badge with Steward's price for it
(`/api/allowances/actions/{action}/price`), number first ("1 call", "75 calls (max)" for an "up to"); with it off,
none. The page SHALL give what the button does, never a cost.

Checked by: `cost-badges.test.js`

#### Scenario: One call
- **WHEN** Show API Costs is on and a button has `data-action="highlights"` costing 1 call
- **THEN** its badge reads "1 call"

#### Scenario: From fields
- **WHEN** a button has `data-action="post-match" data-field-events="true" data-field-commentary="false"` and Steward prices it at 4 calls
- **THEN** its badge reads "4 calls", asked as `/api/allowances/actions/post-match/price?events=true&commentary=false`

#### Scenario: Units
- **WHEN** a button has `data-action="squads" data-units="75"` and Steward prices 75 squads as "up to 75 calls"
- **THEN** its badge reads "75 calls (max)"
