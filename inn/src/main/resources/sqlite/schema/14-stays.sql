CREATE TABLE IF NOT EXISTS stays
(
    id INTEGER PRIMARY KEY,
    traveller_existance_number TEXT NOT NULL,

    FOREIGN KEY (traveller_existance_number) REFERENCES traveller(existance_number)
)