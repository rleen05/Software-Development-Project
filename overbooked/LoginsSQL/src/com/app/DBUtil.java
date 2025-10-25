package com.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:users.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    // Initialize database and create table if not exists
    public static void initializeDatabase() throws Exception {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "username TEXT UNIQUE NOT NULL," +
                         "password TEXT NOT NULL" +
                         ");";
            stmt.executeUpdate(sql);
        }
    }
}
