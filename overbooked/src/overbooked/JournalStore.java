package overbooked;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class JournalStore {
    private final Path userDir;
    private final Path csv;
    private final Map<UUID, JournalEntry> entries = new LinkedHashMap<>();

    public JournalStore(String username) {
        if (username == null || username.isBlank()) {
            username = "default_user";
        }
        // --- UPDATED to match your TaskManager path ---
        this.userDir = Paths.get("overbooked", "data", "users", username);
        this.csv = userDir.resolve("journal.csv");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(userDir);
            if (Files.notExists(csv)) {
                // Add header
                Files.write(csv, ("#id,date,mood,note" + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
            }
            load();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to init journal store", e);
        }
    }

    private void load() {
        entries.clear();
        try (BufferedReader br = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                JournalEntry entry = fromCsv(line);
                if (entry != null) {
                    entries.put(entry.getId(), entry);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load journal", e);
        }
    }

    public synchronized List<JournalEntry> getAll() {
        List<JournalEntry> list = new ArrayList<>(entries.values());
        list.sort((a, b) -> b.getDate().compareTo(a.getDate())); // Sort DESC by date
        return list;
    }

    public synchronized void add(JournalEntry entry) {
        entries.put(entry.getId(), entry);
        save();
    }

    public synchronized void delete(UUID id) {
        entries.remove(id);
        save();
    }

    private void save() {
        try (BufferedWriter bw = Files.newBufferedWriter(csv, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            bw.write("#id,date,mood,note");
            bw.newLine();
            for (JournalEntry entry : entries.values()) {
                bw.write(toCsv(entry));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save journal", e);
        }
    }

    // Helper to escape commas in notes
    private String escape(String s) {
        if (s.contains(",")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String toCsv(JournalEntry entry) {
        return String.join(",",
                entry.getId().toString(),
                entry.getDate().toString(),
                String.valueOf(entry.getMood()),
                escape(entry.getNote()) // Use helper
        );
    }

    // Basic CSV parser, assumes note is last field
    private JournalEntry fromCsv(String line) {
        try {
            String[] parts = line.split(",", 4);
            if (parts.length < 4) return null;
            
            UUID id = UUID.fromString(parts[0]);
            LocalDate date = LocalDate.parse(parts[1]);
            int mood = Integer.parseInt(parts[2]);
            String note = parts[3];
            
            // Unescape note if it was quoted
            if (note.startsWith("\"") && note.endsWith("\"")) {
                note = note.substring(1, note.length() - 1).replace("\"\"", "\"");
            }
            
            return new JournalEntry(id, date, mood, note);
        } catch (Exception e) {
            System.err.println("Failed to parse journal line: " + line);
            return null;
        }
    }
}