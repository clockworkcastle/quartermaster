# Design

## Context

`cost-badges.js` reads `data-action` and `data-units` and asks `/confirmation?units=`, shortening the ALL choice's text.

## Goals / Non-Goals

**Goals:** a button names its action and fields; Steward prices it; no counts in pages for prices.

**Non-Goals:** learnt costs and "doesn't fit" on badges.

## Decisions

- **Attributes:** every `data-field-*` attribute is a query parameter (`data-field-markets="btts"` → `markets=btts`);
  `data-units` → `units`. The badge is `/price`'s `text`, "up to N" shown as "N (max)" as now.
- **Watching:** the observer also watches `data-field-*` changes (attributeFilter can't take a prefix: the kit watches
  all attributes on marked buttons and re-badges only when the query changes).
- **Fallback:** an action `/price` doesn't know (an older Steward) gets no badge, as an unknown action does today.

## Risks / Trade-offs

- A badge shows the declared price, not a learnt one: right for a button (what this costs as asked); the pop-up that
  opens still confirms with what's learnt.
