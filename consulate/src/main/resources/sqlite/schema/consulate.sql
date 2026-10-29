CREATE TABLE IF NOT EXISTS consulate (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    current_hearing INTEGER NOT NULL,
    last_received_night INTEGER NOT NULL,
    last_read_night INTEGER NOT NULL
);
