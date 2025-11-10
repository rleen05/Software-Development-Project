package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DayController {

    @FXML private Label dayTitle;
    @FXML private VBox dayList;  // container inside the ScrollPane

    private AppController app;
    private TaskManager taskManager;
    private LocalDate shown = LocalDate.now();

    public void setAppController(AppController a) { this.app = a; }
    public void setTaskManager(TaskManager tm) { this.taskManager = tm; }

    @FXML
    public void initialize() {
        render();
    }

    @FXML
    private void prevDay() { shown = shown.minusDays(1); render(); }

    @FXML
    private void nextDay() { shown = shown.plusDays(1); render(); }

    public void refreshDay() { render(); }

    private void render() {
        dayTitle.setText(shown.getDayOfWeek().name() + ", " + shown.toString());
        dayList.getChildren().clear();

        if (taskManager == null) return;

        List<Task> todays = tasksOn(shown).stream()
                .sorted(Comparator.comparing((Task t) -> t.getScheduledFor() == null)
                                  .thenComparing(t -> t.getScheduledFor() == null ? null : t.getScheduledFor()))
                .collect(Collectors.toList());

        for (Task t : todays) {
            VBox chip = UIChips.weekChip(t); // reuse same look for now
            dayList.getChildren().add(chip);
        }
    }

    private List<Task> tasksOn(LocalDate d) {
        return taskManager.listTasks().stream().filter(t -> {
            if (t.getScheduledFor() != null) return t.getScheduledFor().toLocalDate().isEqual(d);
            if (t.getDueDate() != null) return t.getDueDate().isEqual(d);
            return false;
        }).collect(Collectors.toList());
    }
}
