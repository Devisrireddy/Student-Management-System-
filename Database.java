package com.devisri.sms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens SQLite connections and creates the table on first run. */
public final class Database {

    private static final String URL = "jdbc:sqlite:students.db";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    roll_no    TEXT    NOT NULL UNIQUE,
                    name       TEXT    NOT NULL,
                    email      TEXT,
                    department TEXT,
                    year       INTEGER,
                    phone      TEXT
                )
                """;
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }
}
