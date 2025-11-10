package overbooked;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

import javafx.application.Platform;
// import javafx.concurrent.Task; // <-- REMOVED THIS CONFLICTING IMPORT
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class WeekController {

    @FXML private Label weekTitle;
    @FXML private GridPane weekGrid;
    
    @FXML private ProgressIndicator loadingIndicator;
    
    private LocalDate anchor;
    private CalendarManager calendarManager;
    private TaskManager taskManager;
    
    private record ColumnData(Node node, int col) {}

    public void init(CalendarManager cm, TaskManager tm) {
        this.calendarManager = cm;
        this.taskManager = tm;
        
        if (this.taskManager != null) {
            this.taskManager.addChangeListener(() -> Platform.runLater(this::loadDataAsync));
        }
        
        loadDataAsync();
    }

    @FXML
    private void initialize() {
        anchor = LocalDate.now();
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (weekGrid != null) weekGrid.setVisible(false);
    }

    @FXML private void prevWeek() { anchor = anchor.minusWeeks(1); loadDataAsync(); }
    @FXML private void nextWeek() { anchor = anchor.plusWeeks(1);  loadDataAsync(); }

    private void loadDataAsync() {
        if (weekGrid == null || weekTitle == null) return;
        
        LocalDate start = startOfWeekSunday(anchor);
        DateTimeFormatter headFmt = DateTimeFormatter.ofPattern("MMM d, yyyy");
        weekTitle.setText("Week of " + start.format(headFmt));
        
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (weekGrid != null) weekGrid.setVisible(false);
        
        // Use full name to avoid import conflict
        javafx.concurrent.Task<List<ColumnData>> loadTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<ColumnData> call() throws Exception {
                List<ColumnData> columns = new ArrayList<>();
                DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a");

                for (int c = 0; c < 7; c++) {
                    LocalDate d = start.plusDays(c);
                    VBox column = new VBox(8);
                    column.setPadding(new Insets(10));
                    column.getStyleClass().add("week-column");
                    GridPane.setVgrow(column, Priority.ALWAYS);

                    Label num = new Label(Integer.toString(d.getDayOfMonth()));
                    num.getStyleClass().add("week-day-number");
                    column.getChildren().add(num);

                    if (calendarManager != null) {
                        List<Event> events = calendarManager.getEventsOn(d);
                        for (Event e : events) {
                            column.getChildren().add(
                                UIChips.weekItem(e.getStart().format(timeFmt), e.getTitle(), e.getCategory())
                            );
                        }
                    }
                    if (taskManager != null) {
                        // --- FIX: Use full class name ---
                        for (overbooked.Task t : taskManager.listTasks()) {
                            if (!t.isCompleted() && t.getDueDate() != null && t.getDueDate().equals(d)) {
                                column.getChildren().add(
                                    UIChips.weekItem("Due", t.getTitle(), t.getCategory())
                                );
                            }
                        }
                    }
                    columns.add(new ColumnData(column, c));
                }
                return columns;
            }
            
            @Override
            protected void succeeded() {
                List<ColumnData> columns = getValue();
                weekGrid.getChildren().clear();

                String[] names = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
                for (int c = 0; c < 7; c++) {
                    Label hdr = new Label(names[c]);
                    hdr.getStyleClass().add("dow");
                    weekGrid.add(hdr, c, 0);
                }
                
                for (ColumnData col : columns) {
                    weekGrid.add(col.node(), col.col(), 1);
                }
                
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
                if (weekGrid != null) weekGrid.setVisible(true);
            }
            
            @Override
            protected void failed() {
                getException().printStackTrace();
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
            }
        };
        new Thread(loadTask).start();
    }

    private static LocalDate startOfWeekSunday(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        int back = dow.getValue() % 7;
        return date.minusDays(back);
    }
}