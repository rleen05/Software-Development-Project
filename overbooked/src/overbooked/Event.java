package overbooked;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; //alex, i am changing the time format
import java.util.UUID;

public class Event {
    private final UUID id;
    private final String title;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final String category;
    private final boolean shareable;
    private final String description;

    // Constructor
    public Event(String title, LocalDateTime start, LocalDateTime end,
                 String category, boolean shareable, String description) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.start = start;
        this.end = end;
        this.category = category;
        this.shareable = shareable;
        this.description = description;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public String getCategory() {
        return category;
    }

    public boolean isShareable() {
        return shareable;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {

        //formaters for the date and time
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        //changed the format to include the new formaters for date/time
        return String.format("ID: %s%nTitle: %s%nDate: %s%nStart Time: %s%nEnd Time: %s%nCategory: %s%nShareable: %s%nDescription: %s%n",
                id.toString().substring(0,8), title, start.format(dateFormatter), start.format(timeFormatter), end.format(timeFormatter),
                category, shareable ? "Yes" : "No", description);
    }
}