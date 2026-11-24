CREATE TABLE IF NOT EXISTS rejected_amenities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    existence_number TEXT NOT NULL,
    amenity TEXT NOT NULL,
    rejected_at_night INTEGER NOT NULL,
    reason TEXT NOT NULL
);
