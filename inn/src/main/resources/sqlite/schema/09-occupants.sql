CREATE TABLE IF NOT EXISTS occupants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id INTEGER NOT NULL,
    existance_number TEXT NOT NULL,
    traveller_name TEXT NOT NULL,

    FOREIGN KEY (room_id) REFERENCES room(room_number)
)