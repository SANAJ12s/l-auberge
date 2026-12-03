CREATE TABLE IF NOT EXISTS last_night_summary (
    id INTEGER PRIMARY KEY,
    night INTEGER NOT NULL,
    staffing_policy TEXT,
    freshness_policy TEXT
);

CREATE TABLE IF NOT EXISTS last_night_servings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    existence_number TEXT NOT NULL,
    food_type TEXT NOT NULL,
    required INTEGER NOT NULL,
    received INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS last_night_departures (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    existence_number TEXT NOT NULL,
    cause TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS last_night_housekeepers (
    position INTEGER PRIMARY KEY,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    occupants INTEGER NOT NULL,
    staff_name TEXT
);

CREATE TABLE IF NOT EXISTS last_night_housekeeper_rooms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    housekeeper_position INTEGER NOT NULL,
    room_number INTEGER NOT NULL,
    FOREIGN KEY (housekeeper_position) REFERENCES last_night_housekeepers (position)
);

CREATE TABLE IF NOT EXISTS last_night_reserves (
    position INTEGER PRIMARY KEY,
    food_type TEXT NOT NULL,
    demand INTEGER NOT NULL,
    capacity INTEGER NOT NULL,
    freshness_keeper TEXT,
    stock_at_service_time INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS last_night_reserve_cooks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    reserve_position INTEGER NOT NULL,
    cook_name TEXT NOT NULL,
    FOREIGN KEY (reserve_position) REFERENCES last_night_reserves (position)
);

CREATE TABLE IF NOT EXISTS last_night_resting_employees (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    staff_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS last_night_exhausted_employees (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    staff_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS last_night_transformations (
    position INTEGER PRIMARY KEY,
    existence_number TEXT NOT NULL,
    previous_form TEXT NOT NULL,
    target_form TEXT NOT NULL,
    copied_from TEXT,
    previous_room INTEGER,
    new_room INTEGER,
    outcome TEXT NOT NULL,
    resulting_form TEXT NOT NULL,
    resulting_copied_from TEXT
);
