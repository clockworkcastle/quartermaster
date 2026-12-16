# Ideas For Later

Not planned yet: noted so they aren't lost. Each becomes an OpenSpec change when it's wanted.

## The Usage Box Draws What Steward Answers

Steward gives values (see its `docs/ideas.md`: "Two ways an app uses a key"); the template picks the words, colours
and layout, the same for every app.

- **The bar's line belongs here:** "60 of 1,000 calls used · 940 remaining · resets 00:00" is built today by the betting app
  (`settings-page.js`) from Steward's numbers (limit, spent, left, reset, unit). Every app needs the same line, so the
  usage box should build it from `/api/steward/allowances` itself; apps then format no usage text.
- **The usage level:** once Steward answers it (`HIGH`, "about 21 matches a month at 23 credits each"), the box draws
  "High Usage" and its colour; the app's own `usageLevel` goes.
- **The mode:** the title stays "GOAL API Usage" in both modes; the mode is a small badge beside the level badge
  (Individual / Pooled, or none for Individual, the default), with an ⓘ line: "Individual: this API key is yours
  alone." / "Pooled: one key shared by everyone, with your share shown separately."
- **Pooled: the pool first.**

  ```
  GOAL API Usage                       [Pooled]  [Low Usage]
    …cost rows…
    Yours  ██░░░░░░░░  40 of your 50 today
    Pool   ███████░░░  62,000 of 100,000 remaining this month
  ```

  - The pool's bar always shows in pooled mode.
  - "Yours" only when a per-user limit is set.
  - What the user can do is Steward's "available to you" (the smaller of their share and what the pool can still give),
    never the share alone and never the page's own sum: with 10 remaining of your 50 and 6 in the pool, it says 6.
- **Limits rare and graceful for users, early for the owner:** offers, not errors ("HT prices only · not now: resets on
  the 1st"); the owner's view shows Steward's warnings ("at this rate the pool runs out on the 24th"; "about 1,400
  calls a day would cover your usage").
