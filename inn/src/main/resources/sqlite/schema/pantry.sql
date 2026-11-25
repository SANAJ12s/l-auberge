CREATE TABLE IF NOT EXISTS kitchens (
    food_type TEXT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS food_reserves (
    food_type TEXT PRIMARY KEY,
    max_capacity INTEGER NOT NULL,
    stocked_quantity INTEGER NOT NULL,
    total_discarded INTEGER NOT NULL,
    total_overflowed INTEGER NOT NULL,
    stock_at_service_time INTEGER NOT NULL,
    FOREIGN KEY (food_type) REFERENCES kitchens (food_type)
);

CREATE TABLE IF NOT EXISTS food_reserve_shifts (
    food_type TEXT PRIMARY KEY,
    cooking_capacity INTEGER NOT NULL,
    total_cooking_capacity INTEGER NOT NULL,
    demand INTEGER NOT NULL,
    freshness_keeper TEXT,
    FOREIGN KEY (food_type) REFERENCES kitchens (food_type)
);

CREATE TABLE IF NOT EXISTS food_reserve_cooks (
    food_type TEXT NOT NULL,
    position INTEGER NOT NULL,
    cook_name TEXT NOT NULL,
    PRIMARY KEY (food_type, position),
    FOREIGN KEY (food_type) REFERENCES food_reserve_shifts (food_type)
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
