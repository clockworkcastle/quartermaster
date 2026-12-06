## MODIFIED Requirements

### Requirement: Beans found by type
An app SHALL add its pieces as beans (`NavItem`, `AppSetting`, `ApiKey`, `SettingsDefaults`, `SettingsValues`, `ReadyCheck`, `UiSlot`, and Steward `Action`s for the work that spends calls) and the template SHALL find them by type.

Checked by: `PagesTest`, `OffersTest` (Action beans)

#### Scenario: Nav item
- **WHEN** an app declares `new NavItem("Notes", "/notes", 10)`
- **THEN** Notes is in the top bar

#### Scenario: Action
- **WHEN** an app declares `Action.of("scores-api", "squads", Cost.each(1))` as a bean
- **THEN** the offer answer knows "squads"
