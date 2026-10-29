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
