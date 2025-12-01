package overbooked;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;

public class UserDao {

    public boolean createUser(User user) {
        String sql = "insert into users (username, passwordHash, createdAtEpoch) values (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setLong(3, user.getCreatedAtEpoch());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    public User findByUsername(String username) {
        String sql = "select username, passwordHash, createdAtEpoch from users where username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String uname = rs.getString("username");
                    String ph = rs.getString("passwordHash");
                    long epoch = rs.getLong("createdAtEpoch");

                    return new User(uname, ph, Instant.ofEpochSecond(epoch));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding user: " + e.getMessage());
        }

        return null;
    }

    public boolean validateLogin(String username, String plainPassword) {
        User user = findByUsername(username);
        if (user == null) {
            return false;
        }

        String stored = user.getPasswordHash();

        // Here you plug in the same check you already use with the csv file
        // For example, if you have a PasswordUtils class:
        // return PasswordUtils.verifyPassword(plainPassword, stored);

        // Temporary dummy logic so this compiles
        // Replace with your real hash check
        return PasswordUtil.verifyPassword(plainPassword, stored);
    }

    public boolean updatePassword(User user) {
        String sql = "update users set passwordHash = ? where username = ?";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getPasswordHash());
            stmt.setString(2, user.getUsername());

            int rows = stmt.executeUpdate();
            return rows == 1;

        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
            return false;
        }
    }

}
