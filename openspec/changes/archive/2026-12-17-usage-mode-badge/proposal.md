## Why

A usage box shows "Pooled" for a shared key but nothing for an individual one, so you can't tell at a glance which
mode an allowance is in, or whether the box knows at all.

## What Changes

- `UI.usage` shows a mode badge from Steward's answer (`mode`): **Individual** ("This key is yours alone.") or
  **Pooled** ("One key shared by everyone, with your share shown separately."). No mode in the answer: no badge.
- Muted, beside the usage-level badge, so the head reads: name ⓘ · Individual · High Usage.

## Out of scope

- Changing modes from the page (it's Steward's config).
