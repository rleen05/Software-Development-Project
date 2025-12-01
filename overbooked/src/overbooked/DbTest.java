package overbooked;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbTest {

    public static void main(String[] args) {
        String url = "jdbc:sqlite:overbooked.db";

        try (Connection conn = DriverManager.getConnection(url)) {
            if (conn != null) {
                System.out.println("Connected to SQLite");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
