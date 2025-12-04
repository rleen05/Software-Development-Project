package overbooked;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class JournalEntry {
    private UUID id = UUID.randomUUID();
    private LocalDate date;
    private int mood; // 1–5
    private String note;

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("MMMM d, yyyy");

    public JournalEntry(LocalDate date, int mood, String note){
        this(UUID.randomUUID(), date, mood, note);
    }

    public JournalEntry(UUID id, LocalDate date, int mood, String note) {
        this.id = id;
        this.date = date;
        this.mood = mood;
        this.note = note;
    }

    public UUID getId() { return id; }
    public LocalDate getDate() { return date; }
    public int getMood() { return mood; }
    public String getNote() { return note; }

    @Override
    public String toString() {
        String dateStr = date != null ? date.format(DISPLAY_FMT) : "";
        return String.format("%s | mood=%d | %s",
                dateStr,
                mood,
                note);
    }
}
