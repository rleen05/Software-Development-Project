package overbooked;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
// import javafx.concurrent.Task; // <-- REMOVED THIS CONFLICTING IMPORT
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DayController {

    // ... existing FXML properties
    @FXML private Label dayTitle;
    @FXML private VBox dayList;
    @FXML private ProgressIndicator loadingIndicator;

    private LocalDate current; // This will now be set by init()
    private CalendarManager calendarManager;
    private TaskManager taskManager;
    
    private record HourSlotData(List<Node> eventChips, List<Node> taskChips) {}

    // --- MODIFIED init() signature ---
    public void init(CalendarManager cm, TaskManager tm, LocalDate date) {
        this.calendarManager = cm;
        this.taskManager = tm;
        this.current = date; // <-- SET THE DATE
        
        if (this.taskManager != null) {
            this.taskManager.addChangeListener(() -> Platform.runLater(this::loadDataAsync));
        }
        
        loadDataAsync(); // Load the data for the specified date
    }

    @FXML
    private void initialize() {
        // --- This is the correct initialize method ---
        // current = LocalDate.now(); // <-- REMOVED THIS, date is set by init()
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (dayList != null) dayList.setVisible(false);
    }
    
    // --- MOVED THESE METHODS BACK INSIDE THE CLASS ---
    
    @FXML private void prevDay() { current = current.minusDays(1); loadDataAsync(); }
    @FXML private void nextDay() { current = current.plusDays(1);  loadDataAsync(); }

    private void loadDataAsync() {
        if (dayList == null || dayTitle == null) return;
        
        DateTimeFormatter headFmt = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
        dayTitle.setText(current.format(headFmt));
        
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
        if (dayList != null) dayList.setVisible(false);
        
        // Use full name to avoid import conflict
        javafx.concurrent.Task<List<HourSlotData>> loadTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<HourSlotData> call() throws Exception {
                List<HourSlotData> allSlotsData = new ArrayList<>(24);
                DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a");
                // --- ADDED FORMATTER FOR TASK TIME ---
                DateTimeFormatter taskTimeFmt = DateTimeFormatter.ofPattern("h:mm a");

                List<Event> eventsToday = (calendarManager != null) ? calendarManager.getEventsOn(current) : new ArrayList<>();
                
                // --- FIX: Use full class name ---
                List<overbooked.Task> tasksToday = new ArrayList<>();
                if (taskManager != null) {
                    // --- FIX: Use full class name ---
                    for (overbooked.Task t : taskManager.listTasks()) {
                        // --- FIX: Use full class name ---
                        if (!t.isCompleted() && t.getDueDate() != null && t.getDueDate().equals(current)) {
                            tasksToday.add(t);
                        }
                    }
                }

                for (int h = 0; h < 24; h++) {
                    List<Node> eventChips = new ArrayList<>();
                    List<Node> taskChips = new ArrayList<>();
                    
                    for (Event e : eventsToday) {
                        if (e.getStart().getHour() == h) {
                            eventChips.add(UIChips.dayItem(e.getStart().format(timeFmt), e.getTitle(), e.getCategory()));
                        }
                    }
                    
                    // --- UPDATED TASK LOGIC ---
                    for (overbooked.Task t : tasksToday) {
                        LocalDateTime taskTime = t.getScheduledFor();
                        if (taskTime != null) {
                            // Task has a specific time, check if it's for this hour
                            if (taskTime.getHour() == h) {
                                taskChips.add(UIChips.dayItem(taskTime.format(taskTimeFmt), t.getTitle(), t.getCategory()));
                            }
                        } else {
                            // Task is just "due today" with no time, put in 00:00 slot
                            if (h == 0) {
                                taskChips.add(UIChips.dayItem("Due Today", t.getTitle(), t.getCategory()));
                            }
                        }
                    }
                    // --- END UPDATED TASK LOGIC ---
                    
                    allSlotsData.add(new HourSlotData(eventChips, taskChips));
                }
                return allSlotsData;
            }
            
            @Override
            protected void succeeded() {
                List<HourSlotData> allSlotsData = getValue();
                dayList.getChildren().clear();

                for (int h = 0; h < 24; h++) {
                    String label = String.format("%02d:00", h);
                    Label hour = new Label(label);
                    hour.getStyleClass().add("hour-label");

                    VBox lane = new VBox(6);
                    lane.getStyleClass().add("hour-block");
                    HBox.setHgrow(lane, Priority.ALWAYS);

                    HBox row = new HBox(10, hour, lane);
                    row.setPadding(new Insets(6, 6, 6, 6));
                    
                    HourSlotData data = allSlotsData.get(h);
                    lane.getChildren().addAll(data.eventChips());
                    lane.getChildren().addAll(data.taskChips());
                    
                    dayList.getChildren().add(row);
                }
                
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
                if (dayList != null) dayList.setVisible(true);
            }
            
            @Override
            protected void failed() {
                getException().printStackTrace();
                if (loadingIndicator != null) loadingIndicator.setVisible(false);
            }
        };
        new Thread(loadTask).start();
    }
}