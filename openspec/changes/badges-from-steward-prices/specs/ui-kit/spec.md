## ADDED Requirements

### Requirement: Badges priced from the button's action and fields
With Show API Costs on, a button marked `data-action` SHALL show Steward's price of that action
(`/api/allowances/actions/{action}/price`) with its `data-field-*` attributes as the action's fields and `data-units`
(default 1) as its units, number first ("N (max)" for "up to"). The page SHALL give what the button does, never a cost.

Checked by: `cost-badges.test.js`

#### Scenario: From fields
- **WHEN** a button has `data-action="post-match" data-field-events="true" data-field-commentary="true"` and Steward prices it at 5 calls
- **THEN** its badge reads "5 calls", asked as `/api/allowances/actions/post-match/price?events=true&commentary=true`

#### Scenario: Units
- **WHEN** a button has `data-action="squads" data-units="75"` and Steward prices 75 squads as "up to 75 calls"
- **THEN** its badge reads "75 calls (max)"
