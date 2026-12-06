## ADDED Requirements

### Requirement: The breakdown pop-up
`UI.breakdown({action, title})` SHALL show the breakdown answer as a pop-up: the action's priority as a badge, the calls
by group, the due ones numbered, each marked "due now" or with why it isn't (the app's reason, else "saved: skipped now"). A usage-box cost row that names an
action SHALL be a link that opens it.

Checked by: `ui.test.js`, `templates.test.js`

#### Scenario: From a usage row
- **WHEN** a usage box row `["3 calls (max) per squads refresh", false, {action: "squads"}]` is clicked
- **THEN** a pop-up titled "Squads Refresh" shows a "Normal priority" badge and the 3 calls, 2 numbered "due now"
