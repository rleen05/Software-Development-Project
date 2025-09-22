package overbooked;

import java.time.LocalDate;
import java.util.UUID;

public class JournalEntry {
    private final UUID id = UUID.randomUUID();
    private LocalDate date;
    private int mood; // 1–5
    private String note;

    public JournalEntry(LocalDate date, int mood, String note) {
        this.date = date;
        this.mood = mood;
        this.note = note;
    }

    public UUID getId() { return id; }

    @Override
    public String toString() {
        return String.format("[%s] %s | mood=%d | %s",
                id.toString().substring(0, 8), date, mood, note);
    }
}
