CREATE TABLE IF NOT EXISTS stay
(
    id                         INTEGER PRIMARY KEY,
    traveller_existance_number TEXT    NOT NULL,
    status                     TEXT    NOT NULL,
    reserved_at_night          INTEGER NOT NULL,
    room_package               TEXT    NOT NULL,
    stay_duration              INTEGER NOT NULL,
    room_number                INTEGER,
    first_night                INTEGER,
    last_night                 INTEGER,
    refusal_reason             TEXT,
    total_billed_amount        FLOAT   NOT NULL,


    FOREIGN KEY (traveller_existance_number) REFERENCES traveller (existance_number)
)