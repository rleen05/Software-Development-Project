package overbooked;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:overbooked.db";

    static {
        init();
    }

    private static void init() {
        String createUsersTable =
            "create table if not exists users (" +
            "id integer primary key autoincrement," +
            "username text not null unique," +
            "passwordHash text not null," +
            "createdAtEpoch integer not null" +
            ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
