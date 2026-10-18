CREATE TABLE IF NOT EXISTS stay
(
    id                  INTEGER PRIMARY KEY,
    stays_id            INTEGER,
    status              TEXT    NOT NULL,
    reserved_at_night   INTEGER NOT NULL,
    room_package        TEXT    NOT NULL,
    stay_duration       INTEGER NOT NULL,
    room_number         INTEGER,
    first_night         INTEGER,
    last_night          INTEGER,
    refusal_reason      TEXT,
    total_billed_amount FLOAT    NOT NULL,

    FOREIGN KEY (stays_id) REFERENCES stays (id)
)