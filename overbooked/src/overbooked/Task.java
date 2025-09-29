package overbooked;

import java.time.LocalDate;
import java.util.UUID;

public class Task {
    private final UUID id;
    private String title;
    private LocalDate dueDate;
    private boolean completed;
    private String category;

    public Task(String title, LocalDate dueDate, String category) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        this.id = UUID.randomUUID();
        this.title = title;
        this.dueDate = dueDate;
        this.category = (category == null || category.isBlank()) ? "General" : category;
        this.completed = false;
    }

    // --- Getters / Setters ---
    public UUID getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        this.title = title;
    }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = (category == null || category.isBlank()) ? "General" : category;
    }

    public boolean isCompleted() { return completed; }
    public void markComplete() { this.completed = true; }
    public void markIncomplete() { this.completed = false; }

    public boolean isOverdue() {
        return !completed && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    @Override
        public String toString() {
        String status;
        if (completed) status = "[DONE]";
        else if (isOverdue()) status = "[OVERDUE]";
        else status = "[ ]";
        return String.format("[%s] %s (due %s) [%s] %s",
                id.toString().substring(0, 8),
                title,
                dueDate != null ? dueDate : "no date",
                category,
                status);
}

}

