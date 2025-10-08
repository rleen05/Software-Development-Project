package overbooked;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/**
 * Stores users in CSV at: <dir>/users.csv
 * CSV format: username,passwordHash,createdAtEpoch
 */
public class UserStore {
    private final Path dir;
    private final Path csv;
    private final Map<String, User> byName = new HashMap<>();

    public UserStore(Path dir) {
        this.dir = Objects.requireNonNull(dir);
        this.csv = dir.resolve("users.csv");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(dir);
            if (Files.notExists(csv)) {
                Files.createFile(csv);
            }
            load();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to init user store", e);
        }
    }

    private void load() {
        byName.clear();
        try (BufferedReader br = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                User u = User.fromCsv(line);
                if (u != null) {
                    byName.put(u.getUsername().toLowerCase(Locale.ROOT), u);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load users", e);
        }
    }

    public synchronized User find(String username) {
        if (username == null) return null;
        return byName.get(username.toLowerCase(Locale.ROOT));
    }

    /** Creates and persists a new user (throws if username exists). Returns the created user. */
    public synchronized User create(String username, String rawPassword) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username required");
        if (rawPassword == null || rawPassword.isBlank())
            throw new IllegalArgumentException("Password required");

        String key = username.toLowerCase(Locale.ROOT);
        if (byName.containsKey(key)) {
            throw new IllegalStateException("Username already exists");
        }

        String saltedHash = PasswordUtil.hashPassword(rawPassword);
        User u = new User(username, saltedHash, Instant.now());

        // append to CSV
        try (BufferedWriter bw = Files.newBufferedWriter(csv, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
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
        try (BufferedWriter bw = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            for (User u : byName.values()) {
                bw.write(u.toCsv());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save users", e);
        }
    }
}
