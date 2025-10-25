package overbooked;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Task model (UI-agnostic).
 * Now uses 'progress' (0-100) instead of 'completed' (boolean).
 */
public class Task {
    private final UUID id;
    private String title;
    private String description;
    private String category;
    private int priority; // 1..5
    private LocalDate dueDate;
    private LocalDateTime scheduledFor;
    private Integer reminderOffsetMinutes;
    private int progress; // 0-100
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(String title, LocalDate dueDate, String category) {
        this(UUID.randomUUID(), title, "", category == null ? "General" : category, 3,
             dueDate, null, null, 0, LocalDateTime.now(), LocalDateTime.now());
    }

    public Task(UUID id, String title, String description, String category, int priority,
                LocalDate dueDate, LocalDateTime scheduledFor, Integer reminderOffsetMinutes,
                int progress, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title required");
        if (priority < 1 || priority > 5) throw new IllegalArgumentException("priority 1..5");
        this.id = id == null ? UUID.randomUUID() : id;
        this.title = title;
        this.description = description == null ? "" : description;
        this.category = (category == null || category.isBlank()) ? "General" : category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.scheduledFor = scheduledFor;
        this.reminderOffsetMinutes = reminderOffsetMinutes;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? LocalDateTime.now() : updatedAt;
        this.setProgress(progress); // Use setter to validate
    }

    // --- Getters / Setters ---
    public UUID getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { if (title == null || title.isBlank()) throw new IllegalArgumentException("title required"); this.title = title; touch(); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description == null ? "" : description; touch(); }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = (category == null || category.isBlank()) ? "General" : category; touch(); }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { if (priority < 1 || priority > 5) throw new IllegalArgumentException("priority 1..5"); this.priority = priority; touch(); }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; touch(); }

    public LocalDateTime getScheduledFor() { return scheduledFor; }
    public void setScheduledFor(LocalDateTime scheduledFor) { this.scheduledFor = scheduledFor; touch(); }

    public Integer getReminderOffsetMinutes() { return reminderOffsetMinutes; }
    public void setReminderOffsetMinutes(Integer minutes) { this.reminderOffsetMinutes = minutes; touch(); }

    // --- Progress Methods (replaces 'completed') ---
    public int getProgress() { return progress; }
    public void setProgress(int progress) {
        if (progress < 0) this.progress = 0;
        else if (progress > 100) this.progress = 100;
        else this.progress = progress;
        touch();
    }

    public boolean isCompleted() { return this.progress == 100; }
    public void markComplete() { this.setProgress(100); }
    public void markIncomplete() { this.setProgress(0); }
    // --- End Progress Methods ---

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    // --- helpers ---
    public boolean isOverdue() {
        if (isCompleted()) return false;
        if (dueDate != null) return dueDate.isBefore(LocalDate.now());
        if (scheduledFor != null) return scheduledFor.isBefore(LocalDateTime.now());
        return false;
    }

    /**
     * Compute reminder time (or null). Uses scheduledFor if present; otherwise uses dueDate at 09:00.
     */
    public LocalDateTime computeReminderTime() {
        if (reminderOffsetMinutes == null) return null;
        LocalDateTime base = (scheduledFor != null) ? scheduledFor :
                             (dueDate != null) ? dueDate.atTime(9, 0) : null;
        if (base == null) return null;
        return base.minusMinutes(reminderOffsetMinutes);
    }

    @Override
    public String toString() {
        String status = isCompleted() ? "[DONE]" : (isOverdue() ? "[OVERDUE]" : "["+progress+"%]");
        String due = (scheduledFor != null) ? scheduledFor.toString() : (dueDate != null ? dueDate.toString() : "no date");
        return String.format("[%s] %s (due %s) [%s] %s", id.toString().substring(0,8), title, due, category, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task t = (Task)o;
        return Objects.equals(id, t.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

