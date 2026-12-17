## ADDED Requirements

### Requirement: Two modes
An app SHALL run in local mode unless `local-app.mode` is `hosted`. In local mode, nothing in this capability SHALL
apply.

Checked by: no test yet

#### Scenario: Default
- **WHEN** the Notes app starts with no `local-app.mode`
- **THEN** it listens on 127.0.0.1, opens with no sign-in, and has no sign-in page

### Requirement: Signed in to see anything
In hosted mode, every page and `/api` endpoint SHALL need a signed-in person, except the sign-in page, the privacy
page, `/actuator/health` and static files. A page SHALL send a person who isn't signed in to the sign-in page; `/api`
SHALL answer 401.

Checked by: no test yet

#### Scenario: Not signed in
- **WHEN** someone who isn't signed in opens `/notes`, then `GET /api/settings`
- **THEN** `/notes` sends them to `/sign-in`, and `/api/settings` answers 401 as a ProblemDetail

### Requirement: Providers from configuration
The sign-in page SHALL offer Google, Microsoft, GitHub and Facebook, each only when its client ID is configured.
Hosted mode with no provider configured SHALL stop the app as it starts, naming what's missing.

Checked by: no test yet

#### Scenario: Two providers
- **WHEN** only Google's and GitHub's client IDs are configured
- **THEN** the sign-in page has "Sign In With Google" and "Sign In With GitHub", and no others

#### Scenario: None
- **WHEN** `local-app.mode: hosted` and no provider is configured
- **THEN** the app doesn't start, and the error says to configure at least one provider

### Requirement: Secrets outside the app
A provider's client secret SHALL come from the environment (or the host's secrets store), SHALL NOT be shown or
entered in the app, and SHALL NOT appear in a log, trace or error.

Checked by: no test yet

#### Scenario: A failed sign-in
- **WHEN** Google refuses the client secret during sign-in
- **THEN** the log and the page say the sign-in with Google failed, and neither holds the secret

### Requirement: Who may sign in
Only a person whose email (or GitHub username) is on `local-app.hosted.allow` SHALL be let in, unless it says
`anyone`. Someone else SHALL be told they don't have access, and SHALL NOT be added to the users.

Checked by: no test yet

#### Scenario: Not on the list
- **WHEN** the list is `[you@example.com]` and sam@example.com signs in with Google
- **THEN** Sam sees "sam@example.com doesn't have access to Notes", and no user is added

### Requirement: Admins
Only a person on `local-app.hosted.admins` SHALL open Settings, enter or remove API keys, or Clear Data. Anyone else
SHALL get 403.

Checked by: no test yet

#### Scenario: Not an admin
- **WHEN** sam@example.com is allowed but not an admin, and opens `/settings`
- **THEN** the answer is 403, and `/notes` opens as usual

### Requirement: Users
The first sign-in SHALL add a user (provider, the provider's id for them, email, name, first sign-in); each later one
SHALL update their last sign-in. No password SHALL be kept. The signed-in person SHALL be the user Steward's pooled
allowances count by.

Checked by: no test yet

#### Scenario: Signing in twice
- **WHEN** you@example.com signs in with GitHub on 1 March, then on 3 March
- **THEN** one user, first sign-in 1 March, last sign-in 3 March, and their spend on a pooled allowance is counted as theirs

### Requirement: Signing out and leaving
A signed-in person SHALL be able to sign out, and to delete their account, which removes their user and what the app
keeps as theirs. A privacy page SHALL say what's kept and how to delete it.

Checked by: no test yet

#### Scenario: Delete my account
- **WHEN** you@example.com deletes their account
- **THEN** their user is gone, they're signed out, and signing in again starts as a new user

### Requirement: Hosted defaults
In hosted mode, debug tools SHALL be absent, there SHALL be no desktop mode and no storage step in Setup (the database
is configured), the session cookie SHALL be secure and HTTP-only, and forms and `/api` changes SHALL need a CSRF token.

Checked by: no test yet

#### Scenario: A deployed Notes
- **WHEN** Notes runs hosted with `store.file` set
- **THEN** `/swagger-ui.html` answers 404, Setup has no storage step, and a `POST /api/settings` without a CSRF token answers 403
