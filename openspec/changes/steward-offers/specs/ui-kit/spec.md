## ADDED Requirements

### Requirement: The offer pop-up
`UI.offer` SHALL draw a pop-up from an offer answer: the API's usage box with the cost on its bar, Steward's why, and
its choices, each with its line (an app's own part, such as what each part fetches, above them); it SHALL resolve with the choice picked, or null for Not Now or Cancel. With
`always`, it SHALL show even when the offer doesn't ask; without, an offer that doesn't ask SHALL resolve All at once.

Checked by: `ui.test.js`, `templates.test.js`

#### Scenario: What fits
- **WHEN** the offer has What Fits "60 calls" and Not Now
- **THEN** the pop-up shows both, and picking What Fits resolves with it

### Requirement: Cost badges
With Show API Costs on, a button marked `data-action` (and `data-units`), or with a line Steward has already given (`data-cost-text`), SHALL carry a small badge with Steward's cost
for it, number first ("1 call", "75 calls (max)" for an "up to", "~72 calls" for a learnt one); with it off, none.

Checked by: `cost-badges.test.js`

#### Scenario: One call
- **WHEN** Show API Costs is on and a button has `data-action="highlights"` costing 1 call
- **THEN** its badge reads "1 call"
