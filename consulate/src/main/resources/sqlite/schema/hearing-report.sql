CREATE TABLE IF NOT EXISTS last_hearing (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    number INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS last_hearing_night (
    position INTEGER PRIMARY KEY,
    night INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS last_crossing (
    position INTEGER PRIMARY KEY,
    dimension TEXT NOT NULL,
    lane TEXT NOT NULL,
    entry_quota INTEGER NOT NULL,
    quota_used INTEGER NOT NULL,
    quota_lost INTEGER NOT NULL,
    crossing_fee TEXT,
    fee_unit TEXT NOT NULL,
    fee_per_unit TEXT,
    collected TEXT
);

CREATE TABLE IF NOT EXISTS last_crossing_traveller (
    crossing_position INTEGER NOT NULL,
    position INTEGER NOT NULL,
    existence_number TEXT NOT NULL,
    PRIMARY KEY (crossing_position, position),
    FOREIGN KEY (crossing_position) REFERENCES last_crossing(position)
);
