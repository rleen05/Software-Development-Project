package overbooked;

import java.time.LocalDate;
import java.util.UUID;

public class Task {
    private final UUID id = UUID.randomUUID();
    private String title;
    private LocalDate dueDate;
    private boolean completed;
    private String category;

    public Task(String title, LocalDate dueDate, String category) {
        this.title = title;
        this.dueDate = dueDate;
        this.category = category;
        this.completed = false;
    }

    public UUID getId() { return id; }
    public boolean isCompleted() { return completed; }
    public void markComplete() { this.completed = true; }

    @Override
    public String toString() {
        return String.format("[%s] %s (due %s) %s", 
                id.toString().substring(0, 8), title, dueDate,
                completed ? "✓" : "•");
    }
}
