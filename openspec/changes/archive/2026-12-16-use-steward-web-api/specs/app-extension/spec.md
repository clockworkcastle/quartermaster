## MODIFIED Requirements

### Requirement: Beans found by type
An app SHALL add its pieces as beans (`NavItem`, `AppSetting`, `ApiKey`, `SettingsDefaults`, `SettingsValues`, `ReadyCheck`, `UiSlot`, Steward `Action`s for the work that spends calls, and Steward `Calls` listing an action's calls) and the template SHALL find them by type; Steward SHALL find the `Action` and `Calls` beans.

Checked by: `PagesTest`, `StewardWebApiTest` (Action and Calls beans)

#### Scenario: Nav item
- **WHEN** an app declares `new NavItem("Notes", "/notes", 10)`
- **THEN** Notes is in the top bar

#### Scenario: Action
- **WHEN** an app declares `Action.of("scores-api", "squads", Cost.each(1))` as a bean
- **THEN** `/api/steward/actions/squads/confirmation?units=1` answers

#### Scenario: Breakdown
- **WHEN** an app declares a Steward `Calls` for "squads"
- **THEN** `/api/steward/actions/squads/calls` lists its calls
