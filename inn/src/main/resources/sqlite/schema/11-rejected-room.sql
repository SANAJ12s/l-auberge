CREATE TABLE IF NOT EXISTS rejected_room
(
    room_number       INTEGER PRIMARY KEY,
    rejected_rooms_id INTEGER NOT NULL,
    operation         TEXT    NOT NULL,
    reason            TEXT    NOT NULL,
    rejected_night    INTEGER NOT NULL,

    FOREIGN KEY (rejected_rooms_id) REFERENCES rejected_rooms (id)
)