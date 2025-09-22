package overbooked;

import java.time.LocalDateTime;
import java.util.UUID;

public class Event {
    private final UUID id = UUID.randomUUID();
    private String title;
    private LocalDateTime start;
    private LocalDateTime end;
    private String category;    // Work, School, Social, etc.
    private boolean shareable;
    private String description;

    public Event(String title, LocalDateTime start, LocalDateTime end,
                 String category, boolean shareable, String description) {
        this.title = title;
        this.start = start;
        this.end = end;
        this.category = category;
        this.shareable = shareable;
        this.description = description;
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s → %s) [%s]", 
                id.toString().substring(0, 8), title, start, end, category);
    }
}
