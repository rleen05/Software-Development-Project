package overbooked;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class UIChips {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private UIChips() {}

    public static VBox weekChip(Task t) {
        String timeText = timeLabel(t.getScheduledFor(), t.getDueDate());
        Label time = new Label(timeText);
        time.getStyleClass().add("week-item-time");

        Label title = new Label(t.getTitle() == null ? "(untitled)" : t.getTitle());
        title.getStyleClass().add("week-item-title");

        Label cat = new Label(t.getCategory() == null ? "" : t.getCategory());
        cat.getStyleClass().add("week-item-cat");

        VBox box = new VBox(2, time, title, cat);
        box.getStyleClass().add("week-item");

        // attach category class so your CSS can color it
        String catClass = categoryClass(t.getCategory());
        if (catClass != null) {
            box.getStyleClass().add(catClass);
        }
        return box;
    }

    private static String timeLabel(LocalDateTime scheduledFor, java.time.LocalDate due) {
        if (scheduledFor != null) {
            return "At " + TIME_FMT.format(scheduledFor);
        }
        if (due != null) {
            return "All day";
        }
        return "No date";
    }

    private static String categoryClass(String cat) {
        if (cat == null) return null;
        switch (cat.trim().toLowerCase()) {
            case "general": return "General";
            case "work": return "Work";
            case "personal": return "Personal";
            case "social": return "Social";
            case "hw":
            case "homework": return "HW";
            default: return null;
        }
    }
}
