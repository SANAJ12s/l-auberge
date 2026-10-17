CREATE TABLE IF NOT EXISTS inn (
   id INTEGER PRIMARY KEY,
   current_night INTEGER NOT NULL,
   pantry_id INTEGER NOT NULL,
   FOREIGN KEY (pantry_id) REFERENCES pantry(id)
);
