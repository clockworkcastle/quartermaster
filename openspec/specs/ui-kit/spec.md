# ui-kit Specification

## Purpose
How every app looks and behaves the same: the template's head and top bar, slots for the app's pieces, and a kit of
components and templates shown live with their code.

## Requirements

### Requirement: Shared head and slots
Every page SHALL use the template's head and top bar with the app's `NavItem`s in order. An app SHALL add to the template's pages only through slots (`head`, `navEnd`, `generalRows`, `settingsCards`, `setupSteps`, `keysIntro`, `keysCard`, `clearBoxes`, `resetBoxes`, `deleteBoxes`, `pageEnd`).

Checked by: `PagesTest`

#### Scenario: General row
- **WHEN** an app declares a `generalRows` slot with a Sync row
- **THEN** Settings → General shows Sync after Theme and Mode

### Requirement: Readable everywhere
Every page SHALL be readable in every theme, in light and dark mode.

Checked by: by hand

#### Scenario: Black theme, dark mode
- **WHEN** the Black theme is used in dark mode
- **THEN** headers and buttons turn light and text stays readable

### Requirement: The kit, shown live
Every kit piece SHALL be shown live with its code on the Components or Templates page, and SHALL name itself (`data-ui`), so the Template Overlay can outline it as Template (green), Component (blue) or In App (red).

Checked by: `templates.test.js`, `inspect.test.js`

#### Scenario: Overlay
- **WHEN** the overlay is on and a page has a Card Table and a hand-made div
- **THEN** the card is outlined green "Card Table" and the div red "In App"

### Requirement: Loading and failing look the same
A part waiting for data SHALL show the kit's Loading. A part that couldn't load SHALL say so in its own place, with the kit's Empty and how to try again, never a blank space. An empty list SHALL say it's empty. A failed action SHALL show a red message that stays until closed.

Checked by: `cards.test.js`, `ui.test.js`; the red message by hand

#### Scenario: A tab that fails, then works
- **WHEN** a card's tab fails to load, then its tab is clicked again and the load works
- **THEN** it first shows the kit's Empty where the content goes, then the content, with the message gone

### Requirement: Kit hygiene
No kit script SHALL be over 600 lines, every kit part SHALL load on every page with the core first, and a GET already on its way SHALL NOT be sent twice.

Checked by: `regressions.test.js`, `app.test.js`

#### Scenario: Same GET
- **WHEN** two cards ask for `/api/settings` at once
- **THEN** one request is made

### Requirement: Nothing to install
There SHALL be no npm install or front-end build. Scripts SHALL be tested with `node --test` and a fake DOM.

Checked by: the tests themselves

#### Scenario: Fresh checkout
- **WHEN** a developer has only Java, Maven and Node
- **THEN** `node --test "src/test/js/*.test.js"` runs every script test

### Requirement: Wording
Labels SHALL be short, button labels Capitalised, titles with a capital for every word, a short line above each setting, and cost lines with the number first (`UI.numberFirst`, which badges, the breakdown pop-up and apps share).

Checked by: review, `ui.test.js`

#### Scenario: Cost line
- **WHEN** a refresh costs 12 credits
- **THEN** it reads "12 credits per refresh", not "up to 12 credits"

#### Scenario: An up-to cost
- **WHEN** Steward says "up to 75 calls"
- **THEN** `UI.numberFirst` makes it "75 calls (max)"

### Requirement: The offer pop-up
`UI.offer` SHALL draw a pop-up from an offer answer: the API's usage box with the cost on its bar, Steward's why, and
its choices, each with its line (an app's own part, such as what each part fetches, above them); it SHALL resolve with the choice picked, or null for Not Now or Cancel. With
`always`, it SHALL show even when the offer doesn't ask; without, an offer that doesn't ask SHALL resolve All at once.

Checked by: `ui.test.js`, `templates.test.js`

#### Scenario: What fits
- **WHEN** the offer has What Fits "60 calls" and Not Now
- **THEN** the pop-up shows both, and picking What Fits resolves with it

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

### Requirement: The breakdown pop-up
`UI.breakdown({action, title})` SHALL show the breakdown answer as a pop-up: the action's priority as a badge, the calls
by group, a Total row under them with the due calls' cost (number first), the due ones numbered, each with its own cost and marked "due now"
or with why it isn't (the app's reason, else "saved: skipped now"). A usage-box cost row that names an
action SHALL be a link that opens it.

Checked by: `ui.test.js`, `templates.test.js`

#### Scenario: From a usage row
- **WHEN** a usage box row `["3 calls (max) per squads refresh", false, {action: "squads"}]` is clicked
- **THEN** a pop-up titled "Squads Refresh" shows a "Normal priority" badge and the 3 calls, 2 numbered "due now"

#### Scenario: Calls of their own cost
- **WHEN** an extra-markets answer has 15 due calls at 3 credits each, "up to 45 credits"
- **THEN** each call shows "3 credits" and a Total row under the list reads "45 credits (max)"

### Requirement: The usage box draws Steward's answers
Given an allowance as `/api/allowances` answers it, `UI.usage` SHALL draw its bar and line itself (used of
limit, left, and the reset: a time for a daily allowance, a date for a monthly one) and Steward's warnings under it;
given a usage level answer, it SHALL show No Usage (grey) / Low / Medium / High Usage (green / amber / red) with
Steward's line as the tooltip; it SHALL show the allowance's mode as a badge, "Individual" or "Pooled".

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
