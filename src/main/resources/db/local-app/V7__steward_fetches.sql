-- Steward 0.12's fetch log (its steward/schema.sql): when each endpoint call was last fetched and saved, so it's due
-- again only after its fresh-for. request: "ScoresApi.fixtures(PL)", never with an API key.
CREATE TABLE IF NOT EXISTS steward_fetch (
    api        TEXT NOT NULL,
    request    TEXT NOT NULL,
    fetched_at TEXT NOT NULL,
    pages      INTEGER NOT NULL DEFAULT 1,
    PRIMARY KEY (api, request)
);
