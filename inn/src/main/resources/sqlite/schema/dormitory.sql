CREATE TABLE IF NOT EXISTS dormitory (
    room_number INTEGER PRIMARY KEY,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    room_capacity INTEGER NOT NULL,
    cleaned_last_night INTEGER
);

CREATE TABLE IF NOT EXISTS occupants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number INTEGER NOT NULL,
    existence_number TEXT NOT NULL,
    traveller_name TEXT NOT NULL,
    present INTEGER NOT NULL,
    private_room INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (room_number) REFERENCES dormitory (room_number)
);

CREATE TABLE IF NOT EXISTS rejected_rooms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number INTEGER NOT NULL,
    operation TEXT NOT NULL,
    reason TEXT NOT NULL,
    rejected_night INTEGER NOT NULL
);
