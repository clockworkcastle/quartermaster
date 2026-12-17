## Why

Every `ApiKey` counts toward "set up", so an app can't be used until every key is saved, even one it works without.
In the Sports Betting Assistant, GOAL API is needed but The Odds API only adds odds and markets; today Setup forces
both. Apps need to say which keys are optional, and the person needs to see it.

## What Changes

- `ApiKey` gets `default boolean required() { return true; }`. Existing apps change nothing.
- The app counts as set up once every **required** key is saved (`ApiKeys.requiredSet()`; `allSet()` stays for
  "every key").
- Setup's API Keys step and Settings' API Keys card show a badge beside each key's name: **Required** or
  **Optional**, with a tooltip ("The app needs this key." / "The app works without it; what it adds is off until
  it's saved.").
- `KeyStatus` (`/api/settings`) gets `required`.

## Out of scope

- What an app does without an optional key (that's the app's; the betting app's is `odds-key-optional`).
- Hosted mode.
