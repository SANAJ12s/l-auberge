CREATE TABLE IF NOT EXISTS lane_rule (
    kind TEXT NOT NULL CHECK (kind IN ('EFFECTIVE', 'PENDING')),
    dimension TEXT NOT NULL,
    lane TEXT NOT NULL,
    status TEXT NOT NULL,
    entry_quota INTEGER,
    crossing_fee TEXT,
    waiting_travellers INTEGER NOT NULL,
    departure_threshold INTEGER,
    PRIMARY KEY (kind, dimension, lane)
);

CREATE TABLE IF NOT EXISTS pending_submission (
    dimension TEXT PRIMARY KEY
);
