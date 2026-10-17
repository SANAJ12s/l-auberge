CREATE TABLE IF NOT EXISTS food_reserves (
    pantry_id INTEGER NOT NULL,
    food_type TEXT NOT NULL,
    max_capacity INTEGER NOT NULL,
    stocked_quantity INTEGER NOT NULL,
    total_discarded INTEGER NOT NULL,
    total_overflowed INTEGER NOT NULL,
    PRIMARY KEY (pantry_id, food_type),
    FOREIGN KEY (pantry_id)
    REFERENCES pantry(id)
    );