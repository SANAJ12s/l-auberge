CREATE TABLE IF NOT EXISTS room (
    room_number INTEGER PRIMARY KEY,
    rooms_id INTEGER NOT NULL,
    atmosphere TEXT NOT NULL,
    gravity TEXT NOT NULL,
    temperature TEXT NOT NULL,
    room_capacity INTEGER NOT NULL,

    FOREIGN KEY (rooms_id) REFERENCES rooms(id)
)