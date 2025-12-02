package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javafx.scene.paint.Color;
import javafx.event.ActionEvent;


public class DayController {

    @FXML private Label dayTitle;
    @FXML private VBox dayList;  // container inside the ScrollPane
    @FXML private ScrollPane dayScroll;

    private AppController app;
    private TaskManager taskManager;
    private LocalDate shown = LocalDate.now();

    public void setAppController(AppController a) { this.app = a; }
    public void setTaskManager(TaskManager tm) { this.taskManager = tm; }

    public void setShownDate(LocalDate d) {
        if (d != null) {
            this.shown = d;
        }
    }

    @FXML
    private void goToWeek(ActionEvent e) {
         if (app != null) {
            app.setSelectedDate(shown);
            app.openWeekView();
        }
    }

    @FXML
    private void goToMonth(ActionEvent e) {
        if (app != null) {
            app.setSelectedDate(shown);
            app.openMonthView();
        }
    }

    @FXML
    public void initialize() {
        render();
    }

    @FXML
    private void prevDay() 
    {
        shown = shown.minusDays(1);
        if (app != null) app.setSelectedDate(shown);
        render();
    }

    @FXML
    private void nextDay() 
    { 
        shown = shown.plusDays(1);
        if (app != null) app.setSelectedDate(shown);
        render();
    }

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

    public void applyTheme(Theme t) {
    if (t == null) return;

    String bg   = toHex(t.bg);
    String rows = toHex(t.rows != null ? t.rows : t.bg);
    String text = toHex(t.text);

        if (dayScroll != null) {
            dayScroll.setStyle(
                "-fx-background: " + rows + ";" +
                "-fx-background-color: " + rows + ";"
            );
        }

        if (dayList != null) {
            dayList.setStyle("-fx-background-color: " + rows + ";");
        }

        if (dayTitle != null) {
            dayTitle.setStyle("-fx-text-fill: " + text + ";");
        }
    }

    private static String toHex(javafx.scene.paint.Color c) {
    int r = (int) Math.round(c.getRed() * 255);
    int g = (int) Math.round(c.getGreen() * 255);
    int b = (int) Math.round(c.getBlue() * 255);
    return String.format("#%02X%02X%02X", r, g, b);
    }

}
