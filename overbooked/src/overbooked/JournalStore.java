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
        this.userDir = Paths.get("data").resolve(username);
        this.csv = userDir.resolve("journal.csv");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(userDir);
            if (Files.notExists(csv)) {
                Files.createFile(csv);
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
        try (BufferedWriter bw = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            for (JournalEntry entry : entries.values()) {
                bw.write(toCsv(entry));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save journal", e);
        }
    }

    private String toCsv(JournalEntry entry) {
        return String.join(",",
                entry.getId().toString(),
                entry.getDate().toString(),
                String.valueOf(entry.getMood()),
                entry.getNote().replace(",", ";"));
    }

    private JournalEntry fromCsv(String line) {
        String[] parts = line.split(",", 4);
        if (parts.length < 4) return null;
        UUID id = UUID.fromString(parts[0]);
        LocalDate date = LocalDate.parse(parts[1]);
        int mood = Integer.parseInt(parts[2]);
        String note = parts[3];
        return new JournalEntry(id, date, mood, note);
    }
}
