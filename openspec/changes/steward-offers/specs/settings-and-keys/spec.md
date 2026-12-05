## ADDED Requirements

### Requirement: Show API Costs
Settings' General card SHALL have Show API Costs (off by default), with a line saying it puts each button's API cost
on it; it SHALL be kept like the other settings.

Checked by: `ApiCostsAutoConfigurationTest`, `cost-badges.test.js`

#### Scenario: Turned on
- **WHEN** Show API Costs is switched on and the app restarts
- **THEN** it's still on and buttons that spend calls show their cost
