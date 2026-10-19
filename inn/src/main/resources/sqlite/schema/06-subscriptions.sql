CREATE TABLE IF NOT EXISTS subscriptions (

     id INTEGER PRIMARY KEY AUTOINCREMENT,
     pantry_id INTEGER NOT NULL,
     name TEXT NOT NULL,
     food_type TEXT NOT NULL,
     quantity INTEGER NOT NULL,

     period INTEGER NOT NULL,
     status TEXT NOT NULL,
     refusal_reason TEXT,
     next_delivery_night INTEGER,

     FOREIGN KEY (pantry_id) REFERENCES pantry(id)
);