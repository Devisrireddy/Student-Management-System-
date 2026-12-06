-- Reference copy of the table the app creates automatically on first run.
CREATE TABLE IF NOT EXISTS students (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    roll_no    TEXT    NOT NULL UNIQUE,
    name       TEXT    NOT NULL,
    email      TEXT,
    department TEXT,
    year       INTEGER,
    phone      TEXT
);
