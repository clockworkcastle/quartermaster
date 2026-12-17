# settings-and-keys Specification

## Purpose
The template's settings (theme, mode, the app's declared settings) and API keys: saved locally, served to the pages,
reset to defaults, and never written anywhere else.

## Requirements

### Requirement: Theme and mode
There SHALL be seven colour themes and a light, dark or auto mode (auto follows the computer). A page SHALL start in the saved mode before it draws.

Checked by: `SettingsTest`, `PagesTest`

#### Scenario: Dark
- **WHEN** mode is set to dark
- **THEN** the next page is dark from its first paint

### Requirement: Settings declared in one line
An `AppSetting` bean SHALL be saved, served in `GET /api/settings`, drawn in General (or where `.placed()` puts it), changed through `POST /api/settings/app/{key}`, and reset by Reset Default Settings. A change SHALL publish `AppSettings.Changed`.

Checked by: `AppSettingsTest`, `PagesTest`

#### Scenario: Toggle
- **WHEN** `POST /api/settings/app/sounds?value=off`
- **THEN** the answer is `{key: sounds, value: off}` and `isOn("sounds")` is false

### Requirement: Defaults from config
Every setting's default SHALL be overridable under `settings.defaults`. Defaults SHALL be saved into a new database, and Reset Default Settings SHALL put them back while keeping API keys.

Checked by: `SettingsTest`

#### Scenario: Blue by default
- **WHEN** `settings.defaults.theme: blue` and the user picked red
- **THEN** Reset makes it blue, and the saved key is still there

### Requirement: Keys tried before they're kept
Saving an API key SHALL try it first. A key that fails SHALL NOT be kept (422 with the reason), and the old key SHALL stay.

Checked by: `ApiKeysTest`, `SettingsControllerTest`

#### Scenario: Bad key
- **WHEN** a key is saved whose `check()` fails with "401 unauthorised"
- **THEN** the answer is 422 "That key didn't work, so it wasn't saved: 401 unauthorised" and the previous key remains

### Requirement: Keys stay local
API keys SHALL be kept only in the local database as `key/<name>`, read on each use (a new key works with no restart), and SHALL NOT appear in a file, log, trace or error message.

Checked by: `SettingsTest`, `ApiCallsTest`, `ApiKeysTest`

#### Scenario: Traced call
- **WHEN** an external call with `?key=abc123` is traced
- **THEN** the trace shows the path only, with no query and no key

### Requirement: Calls left
Each API's calls left (limit, remaining, reset) SHALL be recorded and shown as a usage bar.

Checked by: `settings.test.js`, `ApiKeysTest`, `ui.test.js` (the bar); the betting app's `GoalApiClientTest` (calls left read from each answer)

#### Scenario: After a call
- **WHEN** an answer has `X-RateLimit-Remaining: 940` of 1,000
- **THEN** the usage bar shows 60 of 1,000 used

### Requirement: Show API Costs
Settings' General card SHALL have Show API Costs (off by default), with a line saying it puts each button's API cost
on it; it SHALL be kept like the other settings.

Checked by: `ApiCostsAutoConfigurationTest`, `cost-badges.test.js`

#### Scenario: Turned on
- **WHEN** Show API Costs is switched on and the app restarts
- **THEN** it's still on and buttons that spend calls show their cost

### Requirement: Required or optional keys
Each API key in Setup and Settings SHALL show a badge beside its name: "Required" (yellow) for a key the app needs,
"Optional" (muted) for one it works without, with a tooltip saying which. Required keys SHALL be listed first, then optional ones, each
in the app's order.

Checked by: `settings.test.js`

#### Scenario: One of each
- **WHEN** the app declares GOAL API (required) and The Odds API (optional)
- **THEN** GOAL API shows "Required" and The Odds API "Optional", whether or not their keys are saved

#### Scenario: Required first
- **WHEN** the app declares The Odds API (optional) before GOAL API (required)
- **THEN** GOAL API is listed first
