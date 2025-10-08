package overbooked;

import java.io.IOException;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

public class User {
    private final String username;
    private String passwordHash; // "saltBase64:hashBase64"
    private final Instant createdAt;

    public User(String username, String passwordHash, Instant createdAt) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Instant getCreatedAt() { return createdAt; }


   public void setPasswordHash(String newHash) {
       this.passwordHash = newHash;
   }

    // CSV: username,passwordHash,createdAtEpoch
    public String toCsv() {
        return username + "," + passwordHash + "," + createdAt.getEpochSecond();
    }

    public static User fromCsv(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 3) return null;
        return new User(p[0], p[1], Instant.ofEpochSecond(Long.parseLong(p[2])));
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return Objects.equals(username, ((User) o).username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return "User{" +
              "username='" + username + '\'' +
              ", createdAt=" + createdAt +
              '}';
    }
}
