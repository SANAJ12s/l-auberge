CREATE TABLE IF NOT EXISTS inn
(
    id                INTEGER PRIMARY KEY,
    current_night     INTEGER NOT NULL,
    pantry_id         INTEGER NOT NULL,
    rooms_id          INTEGER NOT NULL,
    rejected_rooms_id INTEGER NOT NULL,
    travellers_id INTEGER NOT NULL ,
    FOREIGN KEY (pantry_id) REFERENCES pantry (id),
    FOREIGN KEY (rooms_id) REFERENCES rooms (id),
    FOREIGN KEY (rejected_rooms_id) REFERENCES rejected_rooms(id),
    FOREIGN KEY (travellers_id) REFERENCES travellers(id)
);
