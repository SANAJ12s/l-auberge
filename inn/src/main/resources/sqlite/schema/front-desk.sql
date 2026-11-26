CREATE TABLE IF NOT EXISTS pending_order_placements (
    position INTEGER PRIMARY KEY,
    food_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    delivery_delay INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS pending_subscriptions (
    position INTEGER PRIMARY KEY,
    subscription_name TEXT,
    food_type TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    period INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS pending_subscription_cancellations (
    position INTEGER PRIMARY KEY,
    subscription_name TEXT
);

CREATE TABLE IF NOT EXISTS pending_room_configurations (
    position INTEGER PRIMARY KEY,
    room_number INTEGER NOT NULL,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    room_capacity INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS pending_room_reconfigurations (
    position INTEGER PRIMARY KEY,
    room_number INTEGER NOT NULL,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    room_capacity INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS pending_stay_requests (
    position INTEGER PRIMARY KEY,
    existence_number TEXT,
    traveller_name TEXT,
    species TEXT NOT NULL,
    mass_kg INTEGER NOT NULL,
    home_dimension TEXT NOT NULL,
    room_package TEXT,
    nights INTEGER NOT NULL,
    private_room INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS pending_employee_hirings (
    position INTEGER PRIMARY KEY,
    staff_name TEXT,
    species TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS pending_amenity_subscriptions (
    position INTEGER PRIMARY KEY,
    existence_number TEXT,
    amenity TEXT,
    chosen_diet TEXT
);
