package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

import javafx.event.ActionEvent;
import javafx.scene.paint.Color;


public class WeekController {

    @FXML private Label weekTitle;
    @FXML private GridPane weekGrid;

    private AppController app;
    private TaskManager taskManager;

    private LocalDate anchor = LocalDate.now(); // any day in the shown week

    public void setAppController(AppController a) { this.app = a; }
    public void setTaskManager(TaskManager tm) { this.taskManager = tm; }

    public void setAnchorDate(LocalDate d) {
        if (d != null) {
            this.anchor = d;
        }
    }


    @FXML
    public void initialize() {
        render();
    }

    @FXML
    private void prevWeek() 
    { 
        anchor = anchor.minusWeeks(1);
        if (app != null) {
            app.setSelectedDate(anchor);
        }
        render();
    }

    @FXML
    private void nextWeek() 
    { 
        anchor = anchor.plusWeeks(1);
        if (app != null) {
            app.setSelectedDate(anchor);
        }
        render(); 
    }

    public void refreshWeek() { render(); }

     @FXML
    private void goToDay(ActionEvent e) {
         if (app != null) {
            app.setSelectedDate(anchor);
            app.openDayView();
        }
    }

    @FXML
    private void goToMonth(ActionEvent e) {
        if (app != null) {
            app.setSelectedDate(anchor);
            app.openMonthView();
        }
    }

    private void render() {
        LocalDate start = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = start.plusDays(6);
        weekTitle.setText("Week of " + start + " to " + end);

        weekGrid.getChildren().removeIf(n -> GridPane.getRowIndex(n) != null && GridPane.getRowIndex(n) > 0);

        // headers row 0 already in FXML inside your css
        for (int i = 0; i < 7; i++) {
            LocalDate d = start.plusDays(i);

            VBox col = new VBox(6);
            col.getStyleClass().add("week-column");

            // header
            Label head = new Label(d.getDayOfWeek().name() + " " + d.getMonthValue() + "/" + d.getDayOfMonth());
            head.getStyleClass().add("dow");
            col.getChildren().add(head);

            // tasks for this day
            if (taskManager != null) {
                for (Task t : tasksOn(d)) {
                    VBox chip = UIChips.weekChip(t); // uses your existing helper
                    col.getChildren().add(chip);
                }
            }

            weekGrid.add(col, i, 1);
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

        String rows = toHex(t.rows != null ? t.rows : t.bg);
        String text = toHex(t.text);

        if (weekGrid != null) {
            weekGrid.setStyle("-fx-background-color: " + rows + ";");
        }

        if (weekTitle != null) {
            weekTitle.setStyle("-fx-text-fill: " + text + ";");
        }
    }

    private static String toHex(Color c) {
        int r = (int) Math.round(c.getRed() * 255);
        int g = (int) Math.round(c.getGreen() * 255);
        int b = (int) Math.round(c.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

}
