## Why

Apps built on Quartermaster run only on their user's own computer (127.0.0.1, one person). To put an app on the web
for several people, it needs sign-in, and building registration, passwords and account management is more than these
apps need. Signing in with an account people already have (Google, Microsoft, GitHub, Facebook) gives that with no
passwords of our own.

## What Changes

- A **hosted mode** beside today's local mode, chosen in configuration (`local-app.mode: hosted`). Local mode, the
  default, is unchanged.
- **Sign-in with Google, Microsoft, GitHub or Facebook**: each provider is offered only when its client ID is
  configured. Every page and `/api` needs a signed-in person, except the sign-in page, the privacy page, health and
  static files.
- **Sign-in secrets from the environment** (or the host's secrets store): never in a file, git, a log or a trace,
  and never entered in the app. App API keys stay as they are (Settings, the database).
- **Who may sign in**: an allowlist of emails (and GitHub usernames), or anyone, if configured so; **admins** (a
  configured list) alone open Settings and enter API keys.
- **A small `users` table**: the provider, its id for the person, email, name, first and last sign-in. No passwords.
- **Sign-out**, a **privacy page**, and **delete my account** (which Facebook requires, and which suits every provider).
- **Deployed defaults** in hosted mode: debug tools absent, no desktop mode, no storage step in Setup (the database is
  configured), secure session cookies and CSRF protection.
- The signed-in person is the user Steward's pooled allowances count by.
- `docs/decisions.md`: hosted mode, and the split between app API keys (database) and sign-in secrets (environment).

## Out of scope

- Apple sign-in, passwords, email checks and user management beyond the allowlist and admins.
- Which data is each person's: the template gives the signed-in person; each app decides what's theirs.
- PostgreSQL: SQLite stays (fine for a few people); another database is a later change.
- Hosting itself (servers, HTTPS certificates, containers).

## Capabilities

### New Capabilities

- `hosted-mode`: running on the web for several people: the mode switch, sign-in, who may sign in, admins, users,
  sign-out, privacy and deleting an account, and hosted defaults.

### Modified Capabilities

- None: local mode's requirements stay as they are, and apply only in local mode.

## Impact

- New dependency: Spring Security's OAuth2 client (official Spring; agreed in this proposal).
- A Flyway migration for `users`; new pages (sign-in, privacy); Settings and `/api` checks for admins; tests for
  each provider with a fake sign-in server, never a real provider.
