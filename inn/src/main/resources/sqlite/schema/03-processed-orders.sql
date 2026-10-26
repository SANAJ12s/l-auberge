CREATE TABLE IF NOT EXISTS processed_orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    food_type TEXT,
    quantity INTEGER NOT NULL,
    ordered_at_night INTEGER NOT NULL,
    delivery_night INTEGER NOT NULL,
    pantry_id INTEGER NOT NULL,
    FOREIGN KEY (pantry_id) REFERENCES pantry(id)
);