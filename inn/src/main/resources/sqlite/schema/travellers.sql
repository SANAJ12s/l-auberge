CREATE TABLE IF NOT EXISTS travellerRegistry (
    existence_number TEXT PRIMARY KEY,
    traveller_name TEXT NOT NULL,
    species TEXT NOT NULL,
    mass_kg INTEGER NOT NULL,
    home_dimension TEXT NOT NULL,
    departure_cause TEXT,
    current_form TEXT,
    copied_from TEXT
);

CREATE TABLE IF NOT EXISTS stays (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    traveller_existence_number TEXT NOT NULL,
    status TEXT NOT NULL,
    reserved_at_night INTEGER NOT NULL,
    room_package TEXT NOT NULL,
    stay_duration INTEGER NOT NULL,
    room_number INTEGER,
    first_night INTEGER,
    last_night INTEGER,
    refusal_reason TEXT,
    total_billed_amount REAL NOT NULL,
    last_meal_satisfied INTEGER,
    private_room INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (traveller_existence_number) REFERENCES travellerRegistry (existence_number)
);

CREATE TABLE IF NOT EXISTS stay_amenities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    traveller_existence_number TEXT NOT NULL,
    stay_position INTEGER NOT NULL,
    amenity TEXT NOT NULL,
    chosen_diet TEXT,
    effective_from_night INTEGER NOT NULL
);
