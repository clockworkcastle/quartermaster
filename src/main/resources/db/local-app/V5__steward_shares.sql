-- Steward 0.5's table: each person's spend on a pooled allowance this period (Steward.as). Steward owns it;
-- Quartermaster runs it with its own migrations and keeps it on Clear Data, as its other tables.
CREATE TABLE IF NOT EXISTS steward_share (
    api       TEXT NOT NULL,
    who       TEXT NOT NULL,
    spent     INTEGER NOT NULL DEFAULT 0,
    resets_at TEXT,               -- ISO-8601 UTC: when this person's share starts again
    PRIMARY KEY (api, who)
);
