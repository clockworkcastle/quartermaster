-- Steward 0.6's table: each period as it ended (for "it keeps running out"). Steward owns it; Quartermaster runs it with
-- its own migrations and keeps it on Clear Data, as its other tables.
CREATE TABLE IF NOT EXISTS steward_period (
    api        TEXT NOT NULL,
    starts_at  TEXT NOT NULL,     -- ISO-8601 UTC: when the period started
    spent      INTEGER NOT NULL,  -- what it spent
    refused    INTEGER NOT NULL,  -- what was asked for but refused
    ran_out_at TEXT               -- when it first ran out (null: it didn't)
);
