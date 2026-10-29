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
