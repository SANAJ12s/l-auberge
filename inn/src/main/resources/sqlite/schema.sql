CREATE TABLE IF NOT EXISTS inn (
    id INTEGER PRIMARY KEY,
    current_night INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS food_reserves (
    food_type TEXT PRIMARY KEY,
    max_capacity INTEGER NOT NULL,
    stocked_quantity INTEGER NOT NULL,
    total_discarded INTEGER NOT NULL,
    total_overflowed INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS shipments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    food_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    stocked_at_night INTEGER NOT NULL,
    discarded_at_night INTEGER,
    FOREIGN KEY (food_type) REFERENCES food_reserves (food_type)
);

CREATE TABLE IF NOT EXISTS processed_orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    food_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    ordered_at_night INTEGER NOT NULL,
    delivery_night INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS subscriptions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    food_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    period INTEGER NOT NULL,
    status TEXT NOT NULL,
    refusal_reason TEXT,
    next_delivery_night INTEGER
);

CREATE TABLE IF NOT EXISTS rooms (
    room_number INTEGER PRIMARY KEY,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    room_capacity INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS occupants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number INTEGER NOT NULL,
    existance_number TEXT NOT NULL,
    traveller_name TEXT NOT NULL,
    FOREIGN KEY (room_number) REFERENCES rooms (room_number)
);

CREATE TABLE IF NOT EXISTS rejected_rooms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number INTEGER NOT NULL,
    operation TEXT NOT NULL,
    reason TEXT NOT NULL,
    rejected_night INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS travellers (
    existance_number TEXT PRIMARY KEY,
    traveller_name TEXT NOT NULL,
    species TEXT NOT NULL,
    mass_kg INTEGER NOT NULL,
    home_dimension TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS stays (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    traveller_existance_number TEXT NOT NULL,
    status TEXT NOT NULL,
    reserved_at_night INTEGER NOT NULL,
    room_package TEXT NOT NULL,
    stay_duration INTEGER NOT NULL,
    room_number INTEGER,
    first_night INTEGER,
    last_night INTEGER,
    refusal_reason TEXT,
    total_billed_amount REAL NOT NULL,
    FOREIGN KEY (traveller_existance_number) REFERENCES travellers (existance_number)
);
