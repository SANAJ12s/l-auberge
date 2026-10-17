CREATE TABLE IF NOT EXISTS shipments (
     id INTEGER PRIMARY KEY AUTOINCREMENT,
     pantry_id INTEGER NOT NULL,
     food_type TEXT NOT NULL,
     quantity INTEGER NOT NULL,
     stocked_at_night INTEGER NOT NULL,
     discarded_at_night INTEGER,

     FOREIGN KEY (pantry_id, food_type)
        REFERENCES food_reserves(pantry_id, food_type)
);