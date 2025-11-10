package overbooked;

// --- ALL IMPORTS ---
import javafx.application.Platform;
import javafx.collections.FXCollections; 
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList; 
import java.util.Comparator;
import java.util.List;
// --- END IMPORTS ---

public class TasksController {
    @FXML private ListView<overbooked.Task> tasksListView;
    @FXML private TextField newTaskTitle;
    @FXML private DatePicker newTaskDueDate;
    @FXML private ComboBox<String> newTaskTime; 
    @FXML private ComboBox<String> newTaskCategory; 
    @FXML private Button addButton;
    @FXML private Button completeButton;
    @FXML private ProgressBar overallProgressBar;
    @FXML private Label overallProgressLabel;

    private TaskManager manager;
    private final DateTimeFormatter df = DateTimeFormatter.ISO_LOCAL_DATE;

    // Sorter: Incomplete first, then by due date, then by title
    private final Comparator<overbooked.Task> taskComparator =
        Comparator.comparing(overbooked.Task::isCompleted)
                  .thenComparing(overbooked.Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(overbooked.Task::getTitle);

    // --- NEW INIT METHOD (FIX for error 10-11) ---
    /**
     * This is called by AppController to give this controller the TaskManager.
     * This replaces AppContext.getTaskManager().
     */
    public void init(TaskManager tm) {
        if (this.manager != null) {
            return; // Already initialized
        }
        this.manager = tm;

        // Now that we have the manager, load the tasks
        if (manager != null) {
            loadTasksAsync();
        } else {
            overallProgressLabel.setText("Error: Manager not found");
        }
    }
    // --- END ---
    
    @FXML
    public void initialize() {
        // --- REMOVED AppContext CALL (FIX for error 10-11) ---
        // manager = AppContext.getTaskManager(); // <-- REMOVED
        // --- END ---
        
        // --- POPULATE CATEGORY COMBOBOX ---
        if (newTaskCategory != null) {
            newTaskCategory.setItems(FXCollections.observableArrayList(
                "General", "Work", "Personal", "Social", "Homework"
            ));
            newTaskCategory.setValue("General"); // Set default
        }
        // --- END ---

        // --- POPULATE TIME COMBOBOX ---
        if (newTaskTime != null) {
            List<String> times = new ArrayList<>();
            times.add("Time"); // Default prompt text
            for (int h = 0; h < 24; h++) {
                times.add(String.format("%02d:00", h));
                times.add(String.format("%02d:30", h));
            }
            newTaskTime.setItems(FXCollections.observableArrayList(times));
            newTaskTime.setValue("Time"); // Set default
        }
        // --- END ---

        // --- ListCell Factory ---
        tasksListView.setCellFactory(list -> new ListCell<>() {
            private final ComboBox<Integer> progressCombo = new ComboBox<>(
                FXCollections.observableArrayList(0, 25, 50, 75, 100)
            );
            private final ProgressBar progressBar = new ProgressBar();
            private final Label titleLabel = new Label();
            private final Label dueLabel = new Label();
            private final VBox textVBox = new VBox(2, titleLabel, dueLabel);
            private final HBox layout = new HBox(5, progressCombo, progressBar, textVBox);
            private overbooked.Task currentTask;
            private boolean isUpdating = false;
            
            private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm");


            {
                titleLabel.setStyle("-fx-font-weight: bold;");
                dueLabel.setStyle("-fx-text-fill: gray;");
                progressBar.setPrefWidth(100);
                progressCombo.setPrefWidth(70);
                layout.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(textVBox, Priority.ALWAYS);

                progressCombo.setOnAction(e -> {
                    if (isUpdating || currentTask == null) return;
                    int newProgress = progressCombo.getValue();
                    try {
                        manager.setProgress(currentTask.getId(), newProgress);
                        progressBar.setProgress(newProgress / 100.0);
                        updateOverallProgress(); 
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });
            }

            @Override
            protected void updateItem(overbooked.Task task, boolean empty) {
                super.updateItem(task, empty);
                currentTask = task; 

                if (empty || task == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    isUpdating = true; 
                    progressCombo.setValue(task.getProgress());
                    isUpdating = false;
                    
                    progressBar.setProgress(task.getProgress() / 100.0);
                    if (task.isCompleted()) {
                        progressBar.setStyle("-fx-accent: green;");
                    } else {
                        progressBar.setStyle("-fx-accent: #007bff;"); 
                    }
                    
                    titleLabel.setText(task.getTitle());
                    
                    String dueText = "No due date";
                    if (task.getScheduledFor() != null) {
                        dueText = "Due: " + task.getScheduledFor().format(dtf);
                    } else if (task.getDueDate() != null) {
                        dueText = "Due: " + task.getDueDate().format(df);
                    }
                    dueLabel.setText(dueText);

                    if (!task.isCompleted() && task.isOverdue()) {
                        dueLabel.setStyle("-fx-text-fill: red; -fx-font-style: italic;");
                    } else {
                        dueLabel.setStyle("-fx-text-fill: gray;");
                    }
                    
                    setGraphic(layout);
                    setText(null);
                }
            }
        });
        // --- End ListCell Factory ---


        tasksListView.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    try {
                        if (!sel.isCompleted()) manager.markComplete(sel.getId());
                        else manager.markIncomplete(sel.getId());
                        refreshList(); 
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }
        });

        // --- ASYNC LOADING ---
        // Loading is now started from the init() method,
        // so we don't do anything here.
        // --- END ---
    }

    private void loadTasksAsync() {
        overallProgressLabel.setText("Loading...");
        overallProgressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS); 
        tasksListView.setVisible(false); 

        javafx.concurrent.Task<List<overbooked.Task>> loadTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<overbooked.Task> call() throws Exception {
                manager.loadFromFile(); 
                List<overbooked.Task> tasks = manager.listTasks();
                tasks.sort(taskComparator); 
                return tasks;
            }
        };

        loadTask.setOnSucceeded(e -> {
            List<overbooked.Task> tasks = loadTask.getValue();
            tasksListView.getItems().setAll(tasks);
            bindToManagerListeners();
            updateOverallProgress(); 
            tasksListView.setVisible(true);
        });

        loadTask.setOnFailed(e -> {
            overallProgressLabel.setText("Error: Failed to load tasks.");
            tasksListView.setVisible(true); 
            overallProgressBar.setProgress(0);
            loadTask.getException().printStackTrace(); 
        });

        new Thread(loadTask).start();
    }

    private void bindToManagerListeners() {
        manager.addChangeListener(() -> Platform.runLater(this::refreshList));
        manager.addReminderListener((task, when) -> Platform.runLater(() ->
            overallProgressLabel.setText("[Reminder] " + task.getTitle())
        ));
    }

    private void updateOverallProgress() {
         if (manager == null) return;
         int total = manager.listTasks().size();
         int percent = manager.getProgressPercent();
         
         overallProgressBar.setProgress(percent / 100.0);
         overallProgressLabel.setText(String.format("%d%% (%d Tasks)", percent, total));
    }

    private void refreshList() {
        if (manager == null) return;
        List<overbooked.Task> tasks = manager.listTasks();
        tasks.sort(taskComparator);
        tasksListView.getItems().setAll(tasks);
        updateOverallProgress(); 
    }

    @FXML
    private void onAdd() {
        String title = newTaskTitle.getText();
        if (title == null || title.isBlank()) { 
            overallProgressLabel.setText("Enter title"); 
            return; 
        }
        
        LocalDate date = newTaskDueDate.getValue();
        String timeString = newTaskTime.getValue();
        String category = newTaskCategory.getValue();

        if (category == null || category.isBlank()) {
            category = "General"; // Default category
        }
        
        overbooked.Task t = new overbooked.Task(title, null, category);
        
        if (date != null) {
            if (timeString != null && !timeString.isBlank() && !timeString.equals("Time")) {
                try {
                    LocalTime time = LocalTime.parse(timeString); 
                    t.setScheduledFor(date.atTime(time));
                    t.setDueDate(date); 
                } catch (DateTimeParseException ex) {
                    overallProgressLabel.setText("Invalid time format."); 
                    return; 
                }
            } else {
                // Only date is provided
                t.setDueDate(date);
                t.setScheduledFor(null);
            }
        }
        
        try { 
            manager.createTask(t); 
            
            refreshList(); // Manually refresh the list right after adding
            
            newTaskTitle.clear(); 
            newTaskDueDate.setValue(null); 
            newTaskTime.setValue("Time"); // <-- Reset to default
            newTaskCategory.setValue("General");
        }
        catch (Exception ex) { 
            ex.printStackTrace(); 
            overallProgressLabel.setText("Failed to add"); 
        }
    }

    @FXML
    private void onComplete() {
        overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
        if (sel == null) { 
            overallProgressLabel.setText("Select task"); 
            return; 
        }
        try { 
            manager.markComplete(sel.getId()); 
            refreshList(); 
        }
        catch (Exception ex) { ex.printStackTrace(); overallProgressLabel.setText("Failed"); }
    }

    @FXML
    private void onDelete() {
        overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
        if (sel == null) { 
            overallProgressLabel.setText("Select task"); 
            return; 
        }
        try { 
            manager.deleteTask(sel.getId()); 
            refreshList(); 
        }
        catch (Exception ex) { ex.printStackTrace(); overallProgressLabel.setText("Failed to delete"); }
    }

    // --- REPLACED THIS METHOD ---
    public void attachManagerIfMissing() {
        // This method is no longer called by AppController,
        // which now calls init() instead.
        if (manager == null) {
             System.err.println("TasksController: attachManagerIfMissing() was called, but this method is deprecated. AppController should call init().");
        }
    }
    // --- END ---
}