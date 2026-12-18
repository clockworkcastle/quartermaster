# API Allowances

Apps keep within their outside APIs' allowances with **Steward**, a library of its own
([clockworkcastle/steward](https://github.com/clockworkcastle/steward), `io.github.clockworkcastle:steward`), which
every app gets with Quartermaster (D22): API keys and their usage are one feature. An app declares a `StewardAllowance`
beside each `ApiKey`, with the same name. Steward's README says how to declare one and spend through it.

What Quartermaster adds:

- **Its tables** made by Quartermaster's own migrations (`db/local-app/V2__steward.sql` and `V3__steward_runs.sql`,
  kept the same as Steward's schema by `StewardTableTest`), and kept by Clear Data.
- **Steward's web API at `/api/allowances`** ([Steward: Web API](https://clockworkcastle.github.io/steward/usage/web-api/)):
  Steward serves it; the template only sets where (`steward.web.base-path`, which your app can change) and groups it
  as "Allowances" in the API docs. Its answers are Steward's own JSON, not `ApiAnswer`; `App.getJson` hands them over as
  they are.
- **`GET /api/allowances`**: every allowance now (limit, spent, left, kept spare, when it resets), for the Settings page.
- **`Meta.Usage.of(u.spent(), u.remaining(), u.resetsAt())`** with `u = steward.usage(resource, spent)`: an answer's `meta.usage` (D21).

An app declares its allowances as beans:

```java
@Component
class TrainsAllowance implements StewardAllowance {    // io.github.clockworkcastle.steward.Allowance
    public String resource() { return "trains-api"; }
    public String label() { return "Example Trains API"; }
    public long limit() { return 1000; }
    public Period period() { return Period.DAY; }
}
```

## Before Work That Costs: Offers, The Pop-up And Cost Badges

An app declares each piece of work that spends calls as a Steward action class in its own packages, named after the
class ("timetables"). Before the work runs, the page asks for Steward's offer and shows it; Steward checks the chosen
work again when it runs.

```java
@Spends("trains-api") @Cost(1) @UpTo                       // "up to": as many as fit
public record Timetables() implements StewardAction {}

@Spends("trains-api") @Cost(1) @Importance(Priority.OPTIONAL)
public record History() implements StewardAction {}
```

```js
// one action, or several on one API as a plan
App.getJson('/api/allowances/actions/timetables/confirmation?units=75')
App.sendJson('/api/allowances/confirmation', [{ action: 'timetables', units: 75 }, { action: 'history', units: 6 }])
  .then(function (offer) { return UI.offer({ title: 'Refresh', offer: offer, ok: 'Refresh', always: true }); })
  .then(function (choice) { if (choice) run(choice.parts); });   // null: Not Now or Cancel
```

- **`GET /api/allowances/actions/{action}/confirmation?units=`** and **`POST /api/allowances/confirmation`**: whether to ask, why, the choices (All, What Fits, Important Only, Not Now),
  each with its cost, whether it fits and its line (number first), and the API's usage. No calls; an action not
  declared is a 400.
- **`UI.offer({title, offer, ok, always})`**: the pop-up (usage box, Steward's why, the choices); resolves the choice
  picked, or null. An offer that doesn't ask resolves All at once, unless `always`.
- **Show API Costs** (Settings › General, off unless switched on): a badge with Steward's price on every button that
  says what it does: `data-action="timetables"`, its action's fields as `data-field-*` (`data-field-line="victoria"`) and
  a count as `data-units="75"`, priced by `/api/allowances/actions/{action}/price`. The page never says a cost. An app
  may declare its own setting under the bean name `showApiCostsSetting`; otherwise the template's is used.

## What A Piece Of Work Calls: Breakdowns

An app can say which calls one of its declared actions would make, so the person can click a cost and see them.
Declare a Steward `Breakdown` bean for the action (Steward 0.4: [What work calls](https://github.com/clockworkcastle/steward#what-work-calls));
Steward answers its priority, unit, How many are due and What Fits' order, and the template shows it:

```java
@Bean
Breakdown timetables(Timetables t) {
    return Breakdown.of(TIMETABLES, () -> t.routes().stream()   // in the order the work makes them, from what's saved
            .map(r -> new Breakdown.Call(r.name() + " · timetable", "departure times", r.area(), r.isStale(),
                    r.isStale() ? null : "saved today"))
            .toList());
}
```

- **`GET /api/allowances/actions/{action}/calls`**: Steward's answer: the API, the action's priority, the unit, how many
  are due of how many, the due ones' cost ("up to 2 calls"), and each call (its label, what it's for, its group,
  whether it's due and why not), the due ones numbered in What Fits' order. No calls; an action not declared is a
  400, one with no calls list a 404. (Steward's own `/actuator/steward/{api}/{action}` answers the same, when exposed.)
- **`UI.breakdown({action, title})`**: the pop-up; a call that isn't due shows the app's reason, else "saved: skipped
  now". A usage box row naming its action, `[text, bold, {action}]`, is a link that opens it.

## The Usage Box, From Steward

Give the kit's usage box an allowance as `/api/allowances` answers it, and Steward's usage level for a run of your
work; the box draws the rest, the same in every app:

```js
App.getJson('/api/allowances').then(function (a) {
  var odds = a.find(function (n) { return n.resource === 'odds-api'; });
  return App.getJson('/api/allowances/odds-api/level?each=23&low=60&medium=25').then(function (level) {
    box.replaceChildren(UI.usage({ api: 'The Odds API Usage', now: odds, level: level, costs: [['23 credits per match']] }));
  });
});
```

- **The bar and its line** ("150 of 500 credits used · 350 remaining · resets on 1 Jan"; a reset within a day shows its
  time, "resets 00:00"), and **Steward's warnings** under it, including "At this rate it runs out around 24 Dec …" and
  "Ran out on 4 of the last 7 days …" (Steward 0.6).
- **The level:** `GET /api/allowances/{resource}/level?each=&low=&medium=` (runs per period: `low` or more is low,
  `medium` or more medium; no calls) gives Steward's `Level`; the box shows No Usage (grey, when it costs nothing) or Low / Medium / High Usage in green / amber /
  red with Steward's line ("about 21 a month at 23 credits each") as its tooltip.
- **Mode**: each box shows "Individual" (the key is yours alone) or "Pooled" (one key shared by everyone), from Steward's `mode`.

Passing `used`, `limit`, `text`, `notes` and `level: [label, kind, tip]` yourself still works.

