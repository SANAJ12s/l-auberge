CREATE TABLE IF NOT EXISTS employees (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    staff_name TEXT NOT NULL,
    species TEXT NOT NULL,
    consecutive_nights INTEGER NOT NULL,
    exhausted INTEGER NOT NULL,
    current_post TEXT,
    current_food_type TEXT
);
