## MODIFIED Requirements

### Requirement: Beans found by type
An app SHALL add its pieces as beans (`NavItem`, `AppSetting`, `ApiKey`, `SettingsDefaults`, `SettingsValues`, `ReadyCheck`, `UiSlot`, Steward `Action`s for the work that spends calls, and Steward `Breakdown`s listing an action's calls) and the template SHALL find them by type.

Checked by: `PagesTest`, `OffersTest` (Action beans), `BreakdownsTest` (Breakdown beans)

#### Scenario: Nav item
- **WHEN** an app declares `new NavItem("Notes", "/notes", 10)`
- **THEN** Notes is in the top bar

#### Scenario: Action
- **WHEN** an app declares `Action.of("scores-api", "squads", Cost.each(1))` as a bean
- **THEN** the offer answer knows "squads"

#### Scenario: Breakdown
- **WHEN** an app declares a Steward `Breakdown` for "squads"
- **THEN** the breakdown answer for "squads" lists its calls
