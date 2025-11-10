package overbooked;

import java.time.Instant;
import java.util.Objects;

public class User {
    private final String username;
    private String passwordHash; // "saltBase64:hashBase64"
    private final Instant createdAt;

    public User(String username, String passwordHash, Instant createdAt) {
        this.username = username == null ? "" : username.trim();
        this.passwordHash = passwordHash == null ? "" : passwordHash.trim();
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Instant getCreatedAt() { return createdAt; }


   public void setPasswordHash(String newHash) {
       this.passwordHash = newHash == null ? "" : newHash.trim(); 
    }

    public long getCreatedAtEpoch() { return createdAt.getEpochSecond(); }


    // CSV: username,passwordHash,createdAtEpoch
    public String toCsv() {
        return String.join(",", username, passwordHash, Long.toString(getCreatedAtEpoch()));
    }

    public static User fromCsv(String line) {
        if (line == null) return null;
            line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) return null;

                 String[] p = line.split(",", -1);
                    if (p.length < 3) return null;

                     String name = p[0].trim();
                    String ph = p[1].trim();
                    String epochStr = p[2].trim();

        // basic sanity for salt colon hash
        if (!ph.contains(":")) return null;

        long epoch;
        try {
            epoch = Long.parseLong(epochStr);
        } catch (NumberFormatException nfe) {
            return null;
        }

        return new User(name, ph, Instant.ofEpochSecond(epoch));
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
