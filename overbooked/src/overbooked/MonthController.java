package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import javafx.scene.Node;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

import javafx.scene.paint.Color;
import javafx.event.ActionEvent;

public class MonthController {

    @FXML private Label monthTitle;
    @FXML private GridPane monthGrid;

    private AppController app;
    private TaskManager taskManager;

    private YearMonth shown = YearMonth.now();

    public void setAppController(AppController a) { this.app = a; }
    public void setTaskManager(TaskManager tm) { this.taskManager = tm; }

    public void setAnchorDate(LocalDate d) {
        if (d != null) {
            this.shown = YearMonth.from(d);
        }
    }

    @FXML
    public void initialize() {
        render();
    }

    @FXML
    private void prevMonth() { shown = shown.minusMonths(1); render(); }

    @FXML
    private void nextMonth() { shown = shown.plusMonths(1); render(); }

    public void refreshMonth() { render(); }

    @FXML
    private void goToDay(ActionEvent e) {
        if (app != null) app.openDayView();
    }

    @FXML
    private void goToWeek(ActionEvent e) {
        if (app != null) app.openWeekView();
    }

    private void render() {
        monthTitle.setText(shown.getMonth().name() + " " + shown.getYear());
        monthGrid.getChildren().removeIf(n -> GridPane.getRowIndex(n) != null && GridPane.getRowIndex(n) > 0);

        LocalDate first = shown.atDay(1);
        int firstDOW = first.getDayOfWeek().getValue() % 7; // 0 for Sun
        int days = shown.lengthOfMonth();

        int cellIndex = 0;
        for (int day = 1; day <= days; day++) {
            LocalDate date = shown.atDay(day);
            int col = (firstDOW + cellIndex) % 7;
            int row = 1 + (firstDOW + cellIndex) / 7;

            VBox cell = buildDayCell(date);
            monthGrid.add(cell, col, row);
            cellIndex++;
        }
    }

    private VBox buildDayCell(LocalDate date) {
        VBox box = new VBox(4);
        box.getStyleClass().add("day-cell");
        box.setFillWidth(true);

        Label num = new Label(Integer.toString(date.getDayOfMonth()));
        num.getStyleClass().add("day-number");
        box.getChildren().add(num);

        if (date.equals(LocalDate.now())) {
            box.getStyleClass().add("today");
        }

        // add up to one chip for tasks on this date
        if (taskManager != null) {
            List<Task> todays = tasksOn(date);
            if (!todays.isEmpty()) {
                Task t = todays.get(0);
                Label chip = new Label(t.getTitle());
                chip.getStyleClass().addAll("month-item-chip", t.getCategory());
                box.getChildren().add(chip);
            }
        }

        // open Day view on click
        box.setOnMouseClicked(e -> {
            if (app != null) {
                app.setSelectedDate(date);
                app.openDayView();
            }
        });

        return box;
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
        String text = toHex(t.text);

        // Background for the month grid
        if (monthGrid != null) {
            monthGrid.setStyle("-fx-background-color: " + bg + ";");
        }

        // Month title text color
        if (monthTitle != null) {
            monthTitle.setStyle("-fx-text-fill: " + text + ";");
        }
    }

    private static String toHex(Color c) {
        int r = (int) Math.round(c.getRed() * 255);
        int g = (int) Math.round(c.getGreen() * 255);
        int b = (int) Math.round(c.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }
}

