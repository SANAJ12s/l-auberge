CREATE TABLE IF NOT EXISTS traveller(
    existance_number TEXT PRIMARY KEY,
    travellers_id INTEGER,
    traveller_name TEXT NOT NULL,
    species TEXT NOT NULL,
    mass_kg INTEGER NOT NULL,
    home_dimention TEXT NOT NULL,
    departure_cause TEXT,

    FOREIGN KEY (travellers_id) REFERENCES travellers(id)
)