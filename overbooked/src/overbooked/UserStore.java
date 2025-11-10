package overbooked;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
/**
 * Stores users in CSV at: <dir>/users.csv
 * CSV format: username,passwordHash,createdAtEpoch
 */
public class UserStore {
    public static final Path DEFAULT_DIR = Paths.get("overbooked", "data");
    public UserStore() { this(DEFAULT_DIR); } 

    private final Path dir;
    private final Path csv;
    private final Map<String, User> byName = new HashMap<>();

    public UserStore(Path dir) {
        this.dir = Objects.requireNonNull(dir);
        this.csv = dir.resolve("users.csv");
        init();
    }

     private static String norm(String s) {
        return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
    }

    private void init() {
        try {
            Files.createDirectories(dir);
            if (Files.notExists(csv)) {
                Files.createFile(csv);
            }
            load();
        } catch (IOException e) {
            System.err.println("UserStore init warning: " + e.getMessage());
        }
    }

private void load() {
    byName.clear();
    if (Files.notExists(csv)) return;
    try (BufferedReader br = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                User u = User.fromCsv(line);
                if (u != null && u.getUsername() != null) {
                    byName.put(norm(u.getUsername()), u);
                }
            } catch (RuntimeException ex) {
                System.err.println("Skipping bad user row: " + line);
            }
        }
    } catch (IOException e) {
        System.err.println("Failed to load users: " + e.getMessage());
    }
}

    public synchronized User find(String username) {
        if (username == null) return null;
        return byName.get(norm(username));
    }

    /** Creates and persists a new user (throws if username exists). Returns the created user. */
    public synchronized User create(String username, String rawPassword) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username required");
        if (rawPassword == null || rawPassword.isBlank())
            throw new IllegalArgumentException("Password required");

        username = username.trim();    
        String key = norm(username);
        if (byName.containsKey(key)) {
            throw new IllegalStateException("Username already exists");
        }

        String saltedHash = PasswordUtil.hashPassword(rawPassword);
        User u = new User(username, saltedHash, Instant.now());

        // append to CSV
        try (BufferedWriter bw = Files.newBufferedWriter(csv, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            bw.write(u.toCsv());
            bw.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write users.csv", e);
        }

        byName.put(key, u);
        return u;
    }

    /**
     * Updates an existing user's password and rewrites the entire CSV file.
     */
    public synchronized void updatePassword(String username, String newRawPassword) {
        User user = find(username);
        if (user == null) {
            throw new IllegalStateException("User not found");
        }

        // re-hash password
        String newHash = PasswordUtil.hashPassword(newRawPassword);
        user.setPasswordHash(newHash);
        save();
    }

    /** Rewrites the users.csv file from memory. */
    private synchronized void save() {
        Path tmp = csv.resolveSibling("users.csv.tmp");
            try (BufferedWriter bw = Files.newBufferedWriter(
                 tmp, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {

             byName.values().stream()
                     .sorted(Comparator.comparing(u -> u.getUsername().toLowerCase(Locale.ROOT)))
                     .forEach(u -> {
                          try {
                              bw.write(u.toCsv());
                             bw.newLine();
                         } catch (IOException e) {
                             throw new UncheckedIOException(e);
                        }
                    });

             bw.flush();
             Files.move(tmp, csv, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

         } catch (UncheckedIOException uioe) {
             try { Files.deleteIfExists(tmp); } catch (IOException ignore) {}
             throw uioe;
            } catch (IOException ioe) {
             try { Files.deleteIfExists(tmp); } catch (IOException ignore) {}
             throw new UncheckedIOException("Failed to save users", ioe);
         }
    }
}