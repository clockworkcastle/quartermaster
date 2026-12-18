# Decisions


Why the template is the way it is. Each entry is short: what was decided, why, and what was rejected. Add one when
something is decided. Don't rewrite old ones: if a decision changes, add a new entry that replaces it and mark the old
one **Replaced by**.

---

### D1. A Shared Template, With Apps As Children (30 Nov 2026)
**Decided:** Setup, Settings, storage, keys, themes and the UI kit live in one library. Each app depends on it
through a parent POM and adds only its own pieces.
**Why:** several apps need the same base, and fixes should happen in one place.
**Rejected:** copying the base into each app, or keeping a template branch per app.

### D2. Apps Extend Through Beans And Slots (30 Nov 2026)
**Decided:** apps declare `NavItem`, `ApiKey`, `AppSetting`, `SettingsDefaults`, `ReadyCheck` and `UiSlot` beans.
The template finds them by type.
**Why:** apps never edit template code, so the template can change underneath them.

### D3. Local First: 127.0.0.1, One SQLite File The User Picks (30 Nov 2026)
**Decided:** the app runs on the user's own computer, bound to 127.0.0.1, with all data in one file whose location
is kept in the per-user registry.
**Why:** easy for friends and family to run, with no server, no account and data they control.
**Kept open:** server mode later (D16). Only `Store` touches SQLite directly.

### D4. API Keys In The Local Database, Never In Files (30 Nov 2026)
**Decided:** keys are entered in Setup or Settings and kept in the `settings` table. Never `.env`, YAML or git.
**Why:** an app is shared as a download, and the repos are public.

### D5. Server-drawn Pages Plus A Small JavaScript Kit, No Build Step (30 Nov 2026)
**Decided:** Thymeleaf and Bootstrap, with a kit (`UI.*`, `Cards.*`) in plain JavaScript and tests running on Node
with a fake DOM.
**Why:** nothing to install for the user, and nothing but Java and Node for a developer.
**Rejected:** a single-page app framework with an npm build.

### D6. Components And Templates Pages, And The Template Overlay (30 Nov – 1 Dec 2026)
**Decided:** every kit piece is shown live with its code. An overlay names each part of a page as template,
component or the app's own.
**Why:** consistent UIs across apps, and making it obvious when an app hand-builds what the kit already has.

### D7. Official Dependencies Only, With Springdoc As The Exception (2 Dec 2026)
**Decided:** Spring, Spring Boot and their managed libraries only. springdoc-openapi is allowed for the API docs.
**Why:** fewer upgrade and supply-chain worries.

### D8. Do It The Spring Way (2 Dec 2026)
**Decided:** replace home-made versions with Spring's: ProblemDetail errors, `@ConfigurationProperties`,
`RestClient.Builder`, the task executor with virtual threads, a `DataSource` with transactions, Flyway,
`@Repository` with `JdbcClient`, and Micrometer Observation for tracing.
**Why:** less custom code, standard and well documented.
**Kept:** `DesktopMode`, because Spring doesn't cover running as a desktop program.

### D9. Flyway With Two Histories, And A Copy Before Migrating (2 Dec 2026)
**Decided:** the template's migrations are in `db/local-app` (`flyway_local_app_history`) and the app's in
`db/migration` (`flyway_app_history`). An existing database is baselined at 0. The file is copied before migrating.
**Why:** the two never clash, and old databases carry on.
**Replaces:** `AppSchema` with `user_version`, which is still read for old databases.

### D10. One Database Connection (2 Dec 2026)
**Decided:** Hikari with a pool size of 1. Each repository call keeps the connection for its whole duration.
**Why:** SQLite has one writer, and nested calls with more connections deadlocked.

### D11. REST, Not GraphQL (2 Dec 2026)
**Decided:** stay with REST and typed records, documented with OpenAPI.
**Why:** simpler, and safer on a public network (no deep or expensive queries, no introspection).
**Later, maybe:** GraphQL to explore what a page needs, then publish each finished query as a fixed REST URL.

### D12. Tracing In Config, Names And Times Only (2 Dec 2026)
**Decided:** one switch, `local-app.debug.tracing`. Requests' traces go out in `Server-Timing`, and jobs' traces as
log lines. Repository calls are traced by name, external calls by service and route.
**Why:** the browser's DevTools is the viewer, and a deploy setting must not be a user toggle.
**Rejected:** the API Map page and the Request Overlay (tried and removed); a UI toggle; the finer `trace-*` options.
**Later:** if deployed, export to Grafana Cloud or OpenTelemetry, sampled, and never in a response header.

### D13. Debug Tools Absent When Deployed (2–3 Dec 2026)
**Decided:** with `local-app.debug.tools: false`, every debug feature is left out entirely: trace, API docs,
Components and Templates pages, Template Overlay and the Debugging tab.
**Why:** hidden features can still be reached. Absent ones can't.

### D14. Our Own Data Model, With Vendors As Adapters (2 Dec 2026)
**Decided (apps):** pages and services use the app's own records. Each outside source is an adapter under
`vendor/<name>`, implementing small capability ports (fixtures, odds, line-ups...). Vendors can be mixed per
capability in config, and a missing capability is normal, not a failure.
**Decided (template):** the generic parts come here: choosing a provider per capability, HTTP interface clients with
key, tracing and usage tracking, one vendor-error mapping, Spring's `@Retryable` and `@ConcurrencyLimit`, and a
capabilities endpoint.
**Why:** changing vendor changes one folder, not the app.
**Status:** planned. Order: template pieces, then Odds, then Stats, then Live.

### D15. Layout By Role, The Same In The Template And The Apps (3 Dec 2026)
**Decided:** top-level packages `config`, `controller`, `service`, `repository`, `model`, `web`, `debug`; in apps
also `vendor/<name>` (APIs and scrapers alike).
**Why:** easy to find things by kind, and the same shape everywhere.
**Rejected:** feature-at-top packages and a Spring Modulith monolith (may still be used later as a test that only
adapters touch vendor records).

### D16. Server Mode Later, Kept Possible Now (30 Nov 2026)
**Not now.** If an app is ever deployed, it would need Postgres instead of the file, keys in a secrets store,
sign-in, config in place of Setup's Storage step, and packaging such as Docker or Helm. Keep `Store` as the only
SQLite code.

### D17. Users And Sign-in Later (1 Dec 2026)
**Not now.** Single user and local. Later: OAuth2 sign-in (Auth0, Google or GitHub). New tables should say whether
they're per user or shared, and settings and keys must always be read through the template's services.

### D18. Docs: Usage In Docs/, Rules In CLAUDE.md, A Spec And This Log (3 Dec 2026)
**Decided:** `CLAUDE.md` holds the working rules, the specs the requirements (one file per feature, written as-built
for what exists, and before building for what's new), this file the reasons, and `docs/*.md` how to use it.
**Why:** an AI writes much of the code, so the rules must be written down where every session reads them.
**Rejected for now:** a big up-front master spec, which goes stale. GitHub Spec Kit's per-feature workflow is to be
tried on D14.

### D19. OpenSpec For Specs, Not GitHub Spec Kit (3 Dec 2026)
**Decided:** specs live in `openspec/specs/<capability>/spec.md` (how it works now: SHALL requirements with WHEN/THEN
scenarios and the tests that check them) and work in progress in `openspec/changes/<name>/`, archived into the specs
when done.
**Why:** the person wants specs for what's already built as well as what's coming. Spec Kit's specs describe the next
change only (its own guide: not "a retroactive specification of every existing behavior"); OpenSpec keeps long-lived
specs and changes apart, and is lighter.
**Replaces:** the Spec Kit set-up and the flat `specs/*.md` files from earlier the same day.

### D20. Official Tools First; Our Own Library Only For A Genuine Case (3 Dec 2026)
**Decided:** use Spring, Spring Boot or a widely used library by default. Write our own code only when the question
"what would we lose by swapping this for the official tool?" has a real answer. A Clockwork Castle library has to
pass all four:
1. **The established tool costs far more than the need:** infrastructure to run (a proxy, Redis, a server), many
   extra jars, or a lot to learn before it does the simple thing. Or it does a related but different job.
2. **The need is a small slice**, nameable in one sentence.
3. **It stays small:** a few hundred lines and one README page, no plugins or config language.
4. **The README names the exit:** "if you outgrow this, switch to X".

**How code gets there (rule of three):** write it in the app first; copy it into a second app when one needs it;
extract it into Quartermaster or its own library on the third use, or when the copies drift. Shared pieces start
inside Quartermaster, each in its own package with its own tests and as few links to the rest as it can manage, and
move to their own library only when people who don't use Quartermaster have a real use for them.
**Why:** our own code has to be maintained (upgrades, bugs, security) and nobody else has tested it; a library
worth publishing is one we've proved in our own apps first.
**Applied:** Store's SQL helpers were made internal in favour of `JdbcClient` (0.2.0). `Sql` (booleans and times
stored one way) moved here from the betting app in 0.3.0: the same code was already in two places, `Store` and the
app, and every SQLite app needs it. Genuine pieces: the local
SQLite file with backup and copy, settings with keys kept out of files. Also genuine: the
UI kit (`UI`, `Cards`, `Footers`, plain JavaScript): ready-made cards with loading, refresh, tabs and usage footers,
where the alternatives (React, Vue) need a build step and npm. Library ideas checked against this (Steward, Sommelier) are in the notes doc.

### D21. One Format For API Answers; Jackson, Not Our Own JSON (3 Dec 2026)
**Decided:** every successful `/api` answer is `{"data": ..., "meta": ...}` in camelCase (`ApiAnswer<T>`): `data`
always an object (a list in `data.items`; a paged one with Google's `totalItems`, `itemsPerPage`, `pageIndex`,
`totalPages`), `meta` only with what applies (`asOf`, `source`, `usage`, `warnings`) and left out when empty, no
`status` in the body. Errors stay Problem Details. The `Api-Answer: 1` header marks an answer, and the kit's
`App.getJson` hands pages its `data`. Spring's Jackson writes and reads JSON; `Json` was deprecated in 0.3.0 and removed in 0.4.0.
**Why:** the person wanted one professional, predictable top level; typed records keep each answer's shape in the
API docs, where a test catches a change. Google's JSON Style Guide was the model for `data` and paging; Problem
Details (RFC 9457) is the newer standard for errors and comes with Spring. camelCase matches the Java and JavaScript
on both ends (the database keeps snake_case).
**Rejected:** a `status` field (the HTTP status already says it, and two copies can disagree); wrapping answers
after the fact with a body advice (the docs would lose the shapes); an envelope for errors.
**Later:** API versioning when there are outside callers (Spring Framework 7 has it built in, e.g. `/api/v1/...`).

One exception: Steward's web API under `/api/allowances` answers in Steward's own JSON (D25).

### D22. Steward: Keep Apps Within Their API Allowances, Independent Of Quartermaster (4 Dec 2026)
**Decided:** a `steward` package keeps each outside API's allowance (declared as an `Allowance` bean): it refuses a call
before it would overspend, records what calls spent, takes the API's own count when an answer gives one, starts again
each period, and keeps it in its own table (`steward_allowance`) across restarts; an answer that says nothing wipes
nothing. It **depends on nothing in Quartermaster** (only the JDK and Spring; `StewardBoundaryTest`): Quartermaster runs
its migration, keeps its table on Clear Data, turns its usage into `Meta.Usage` and serves `GET /api/allowances`.
**Why:** every app with a paid or rationed API needs this (D20's genuine case), and nothing official does it:
Resilience4j and Bucket4j limit rates, not a budget read back from the vendor. Kept independent so it can be split out
as a library ("Steward") when apps without Quartermaster want it; until then it lives here. **Exit:** if allowances
outgrow this (many users, shared budgets), a metering service or an API gateway.
**Moved out (4 Dec 2026):** the same night, Steward became its own library,
[clockworkcastle/steward](https://github.com/clockworkcastle/steward) (`io.github.clockworkcastle:steward`), since it
already depended on nothing here. Quartermaster depends on it, keeps making its table with `V2__steward.sql` (a
committed migration stays; `StewardTableTest` keeps it the same as Steward's schema) and serves `GET /api/allowances`.
**Optional, then not (4 Dec 2026):** Steward was briefly an optional dependency, then made standard again the same
day: Quartermaster is the apps' API management (keys), and usage belongs with the keys. Steward is small (nothing
beyond Spring), so an app without outside APIs loses little by carrying it.
**api_usage dropped (4 Dec 2026):** the template's old calls-left table, superseded by Steward, is dropped by
`V4__drop_api_usage.sql`; `Store.saveUsage` and `Store.usage` are gone.

### D23. Steward's Offers Through The Template (5 Dec 2026)
**Decided:** apps declare the work that spends calls as Steward `Action` beans; the template answers Steward's offer
for them (`/api/allowances/offer`), draws it (`UI.offer`) and badges the buttons with it (Show API Costs, now a
template setting). The app works out only what only it knows (how many units), never a cost. **Why:** every app with a
rationed API needs a cost shown before spending, and a pop-up, a badge and a refusal must say the same number; the
betting app had four ways of adding up a cost. **Needed Steward 0.3.1:** What Fits for a plan (its parts in order,
cut down where they can be), so a refresh that doesn't all fit can still do most of it.

**Action classes (18 Dec 2026):** with Steward 0.12 the work is declared as action classes in the app's packages
(`@Spends("trains-api") @Cost(1) record Timetables() implements StewardAction`), not `Action` beans; Steward finds them by
name.

**One estimate (18 Dec 2026, Steward 0.13):** the offer pop-up and the cost badges ask Steward's estimate
(`/api/allowances/estimate`, `.../actions/{action}/estimate`); a choice says `affordable` (was `fits`).

### D24. Breakdowns: The App's List, The Template's Answer And Pop-up (6 Dec 2026)
**Decided:** an app may list the calls a declared action would make (`ActionBreakdown` beans); the template answers them
with the action's priority and What Fits' order (`/api/allowances/breakdown`) and shows them (`UI.breakdown`, opened
from usage-box rows). **Why:** a cost the person can't see inside is hard to trust; only the app knows which calls its
work makes, but the answer and pop-up are the same for every app. **Exit:** if a second app needs What Fits to name the
exact items it keeps, the items move into Steward (an itemised plan) and the answer keeps its shape.
**Moved into Steward (6 Dec 2026, the same day):** the list and its answer are Steward 0.4's `Breakdown` (with a
reason for a call that isn't due), so any app using Steward has them, with or without this template; the template's
`ActionBreakdown` and `BreakdownAnswer` are gone. The template keeps `/api/allowances/breakdown` (Steward's answer),
the pop-up and the clickable rows.
**The usage box from Steward (6 Dec 2026):** the usage box draws Steward's answers itself (the bar's line, its
warnings, the usage level from `/api/allowances/level`, a Pooled badge), so apps say only what their work costs and
their bands; the betting app's own bar lines and `usageLevel` went.

### D25. Steward Serves Its Own Web API; The Template Mounts It At /api/allowances (16 Dec 2026)

Offers, breakdowns and usage levels were Steward's logic copied into the template (`Offers`, `Breakdowns`,
`OfferAnswer`, `AllowancesController`). Steward now answers them itself (`Actions`, plain Java) and serves them in any
Spring Boot web app (its web API), so an app without Quartermaster gets the same. The template keeps what is its own
(API keys, the UI, tracing), sets `steward.web.base-path` to `/api/allowances` (an app can change it) and groups it as
"Allowances" in the API docs. Those answers are Steward's own JSON, the one exception to D21: wrapping them would mean a
copy of each endpoint again, and `App.getJson` already hands over an answer that isn't an `ApiAnswer` as it is. An app
that wants every answer in one format turns Steward's web API off and answers from `Actions` itself.

Same day: moved from `/api/steward` to `/api/allowances`, and Steward dropped its own `/allowances` part, so the
base is the list itself (`/api/allowances`, `/api/allowances/{resource}`, `/api/allowances/actions/{action}/calls`).
The address names what it is for, not the library behind it.

D25 again (17 Dec): Show API Costs badges ask Steward's `/price` for what a button does (`data-action`, `data-field-*`,
`data-units`), not `/confirmation` for a count the page worked out, so a page holds no prices.

D26 (17 Dec): an `ApiKey` can be optional (`required()` false). Setup waits only for required keys, and each key
shows Required or Optional, so an app that works without an API (the betting app without The Odds API) can be used
before its key is saved. Usage boxes always show their mode: Individual or Pooled.

