CREATE TABLE IF NOT EXISTS consulate (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    current_hearing INTEGER NOT NULL,
    last_received_night INTEGER NOT NULL,
    last_read_night INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS night_log (
    position INTEGER PRIMARY KEY,
    night INTEGER NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS night_fact (
    night INTEGER NOT NULL,
    position INTEGER NOT NULL,
    type TEXT NOT NULL,
    existence_number TEXT,
    dimension TEXT,
    mass_kg INTEGER,
    species TEXT,
    PRIMARY KEY (night, position),
    FOREIGN KEY (night) REFERENCES night_log(night)
);

CREATE TABLE IF NOT EXISTS passage_file (
    existence_number TEXT NOT NULL,
    visit INTEGER NOT NULL,
    dimension TEXT NOT NULL,
    mass_kg INTEGER NOT NULL,
    species TEXT NOT NULL,
    opened_at_hearing INTEGER NOT NULL,
    status TEXT NOT NULL,
    boarded_at_hearing INTEGER,
    fee_paid TEXT,
    PRIMARY KEY (existence_number, visit)
);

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
