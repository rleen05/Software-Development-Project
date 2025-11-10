package overbooked;

// --- ALL MISSING IMPORTS ---
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
// --- END IMPORTS ---

public class MonthController {

    // ... existing FXML properties
    @FXML private Label monthTitle;
    @FXML private GridPane monthGrid;
    @FXML private StackPane monthRoot;
    @FXML private ProgressIndicator loadingIndicator;

    private YearMonth current;
    private CalendarManager calendarManager;
    private TaskManager taskManager;
    private AppController appController; // <-- ADD THIS
    
    private record CellData(Node node, int col, int row) {}

    // --- MODIFIED init() signature ---
    public void init(CalendarManager cm, TaskManager tm, AppController app) {
        this.calendarManager = cm;
        this.taskManager = tm;
        this.appController = app; // <-- STORE THE AppController
        
        if (this.taskManager != null) {
            this.taskManager.addChangeListener(() -> Platform.runLater(this::loadDataAsync));
        }
        // if (this.calendarManager != null) {
             // this.calendarManager.addChangeListener(() -> Platform.runLater(this::loadDataAsync));
        // }
        
        loadDataAsync();
    }

    @FXML
    private void initialize() {
        current = YearMonth.now();
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (monthGrid != null) monthGrid.setVisible(false);
    }

    @FXML
    private void prevMonth() {
        current = current.minusMonths(1);
        loadDataAsync();
    }

    @FXML
    private void nextMonth() {
        current = current.plusMonths(1);
        loadDataAsync();
    }

    // --- THIS METHOD WAS BROKEN - NOW FIXED ---
    private List<CellData> buildAllCells() {
        List<CellData> cells = new ArrayList<>();
        
        LocalDate first = current.atDay(1);
        int days = current.lengthOfMonth();

        int startCol = first.getDayOfWeek() == DayOfWeek.SUNDAY ? 0 : first.getDayOfWeek().getValue();
        startCol = (startCol == 7) ? 0 : startCol;

        int row = 1;
        int col = startCol;
        LocalDate today = LocalDate.now();

        for (int d = 1; d <= days; d++) {
            Label num = new Label(Integer.toString(d));
            num.getStyleClass().add("day-number");
            StackPane.setAlignment(num, Pos.TOP_LEFT);
            
            VBox itemBox = new VBox(3);
            itemBox.setPadding(new Insets(20, 0, 0, 2));
            itemBox.setAlignment(Pos.TOP_LEFT);

            StackPane cell = new StackPane(num, itemBox);
            cell.getStyleClass().add("day-cell");
            cell.setPadding(new Insets(6));
            StackPane.setAlignment(cell, Pos.TOP_LEFT);

            if (today.getYear() == current.getYear() &&
                today.getMonth() == current.getMonth() &&
                today.getDayOfMonth() == d) {
                cell.getStyleClass().add("today");
            }
            
            final LocalDate date = current.atDay(d);
            
            // --- ADD CLICK LISTENER ---
            cell.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    if (appController != null) {
                        // Tell the AppController to switch to the day view
                        appController.showDay(date);
                    }
                }
            });
            // --- END ADD CLICK LISTENER ---

            if (calendarManager != null) {
                List<Event> events = calendarManager.getEventsOn(date);
                for (Event e : events.stream().limit(1).collect(Collectors.toList())) {
                    itemBox.getChildren().add(createMonthChip(e.getTitle(), e.getCategory()));
                }
            }
            
            if (taskManager != null) {
                // --- FIX: Use full class name ---
                for (overbooked.Task t : taskManager.listTasks()) {
                    if (!t.isCompleted() && t.getDueDate() != null && t.getDueDate().equals(date)) {
                        itemBox.getChildren().add(createMonthChip(t.getTitle(), t.getCategory()));
                        break;
                    }
                }
            }
            
            cells.add(new CellData(cell, col, row));

            col++;
            if (col > 6) { col = 0; row++; }
        }
        return cells;
    }

    private void loadDataAsync() {
        if (monthGrid == null || monthTitle == null) return;
        
        monthTitle.setText(current.getMonth().toString() + " " + current.getYear());
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (monthGrid != null) monthGrid.setVisible(false);

        // Use full name to avoid import conflict
        javafx.concurrent.Task<List<CellData>> loadTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<CellData> call() throws Exception {
                return buildAllCells();
            }

            @Override
            protected void succeeded() {
                List<CellData> cells = getValue();
                
                monthGrid.getChildren().removeIf(n -> GridPane.getRowIndex(n) != null && GridPane.getRowIndex(n) > 0);
                
                for (CellData data : cells) {
                    monthGrid.add(data.node(), data.col(), data.row());
                }
                
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
                if (monthGrid != null) monthGrid.setVisible(true);
            }

            @Override
            protected void failed() {
                getException().printStackTrace();
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
            }
        };

        new Thread(loadTask).start();
    }
    
    private Label createMonthChip(String title, String category) {
        Label chip = new Label(title);
        chip.getStyleClass().add("month-item-chip");
        chip.getStyleClass().add(category); 
        return chip;
    }
}