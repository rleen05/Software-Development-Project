package overbooked;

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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

public class TasksController {
    @FXML private ListView<overbooked.Task> tasksListView; // Use full name
    @FXML private TextField newTaskTitle;
    @FXML private DatePicker newTaskDueDate;
    
    // --- NEW FXML FIELD ---
    @FXML private TextField newTaskTime;
    // --- END NEW FXML FIELD ---
    
    @FXML private Button addButton;
    @FXML private Button completeButton;
    
    // --- UPDATED FXML PROPERTIES ---
    @FXML private ProgressBar overallProgressBar;
    @FXML private Label overallProgressLabel;
    // --- END UPDATED FXML PROPERTIES ---

    private TaskManager manager;
    private final DateTimeFormatter df = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Sorter:
     * 1. Incomplete tasks before completed tasks.
     * 2. Sort by due date (nulls last).
     * 3. Sort by title.
     */
    private final Comparator<overbooked.Task> taskComparator =
        Comparator.comparing(overbooked.Task::isCompleted)
                  .thenComparing(overbooked.Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(overbooked.Task::getTitle);

    @FXML
    public void initialize() {
        manager = AppContext.getTaskManager();

        // --- ListCell Factory (No Changes) ---
        tasksListView.setCellFactory(list -> new ListCell<>() {
            private final ComboBox<Integer> progressCombo = new ComboBox<>(
                FXCollections.observableArrayList(0, 25, 50, 75, 100)
            );
            private final ProgressBar progressBar = new ProgressBar();
            private final Label titleLabel = new Label();
            private final Label dueLabel = new Label();
            private final VBox textVBox = new VBox(titleLabel, dueLabel);
            private final HBox layout = new HBox(5, progressCombo, progressBar, textVBox);
            private overbooked.Task currentTask;
            private boolean isUpdating = false;
            
            // --- NEW FORMATTER FOR TIME ---
            private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm");


            {
                titleLabel.setStyle("-fx-font-weight: bold;");
                layout.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(textVBox, Priority.ALWAYS);
                progressBar.setPrefWidth(100);
                progressCombo.setPrefWidth(80);

                progressCombo.setOnAction(e -> {
                    if (currentTask != null && !isUpdating) {
                        try {
                            Integer selectedProgress = progressCombo.getValue();
                            if (selectedProgress != null) {
                                manager.setProgress(currentTask.getId(), selectedProgress);
                                refreshList();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                });
            }

            @Override
            protected void updateItem(overbooked.Task task, boolean empty) {
                super.updateItem(task, empty);
                isUpdating = true;
                this.currentTask = task; 

                if (empty || task == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    progressCombo.setValue(task.getProgress());
                    progressBar.setProgress(task.getProgress() / 100.0);
                    if (task.isCompleted()) {
                        progressBar.setStyle("-fx-accent: #28a745;"); // Green
                    } else if (task.isOverdue()) {
                        progressBar.setStyle("-fx-accent: #dc3545;"); // Red
                    } else {
                        progressBar.setStyle("-fx-accent: #007bff;"); // Blue
                    }
                    titleLabel.setText(task.getTitle());
                    
                    // --- FIX 2: UPDATED DISPLAY LOGIC ---
                    String dueText = "No due date";
                    if (task.getScheduledFor() != null) {
                        // If we have a specific time, show it
                        dueText = "Due: " + task.getScheduledFor().format(dtf);
                    } else if (task.getDueDate() != null) {
                        // Otherwise, fall back to just the date
                        dueText = "Due: " + task.getDueDate().format(df);
                    }
                    dueLabel.setText(dueText);

                    if (!task.isCompleted() && task.isOverdue()) {
                        dueLabel.setStyle("-fx-text-fill: red; -fx-font-style: italic;");
                    } else {
                        dueLabel.setStyle("-fx-text-fill: gray;");
                    }
                    // --- END FIX 2 ---
                    
                    setGraphic(layout);
                    setText(null);
                }
                isUpdating = false;
            }
        });
        // --- End ListCell Factory ---


        tasksListView.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    System.out.println("Editing task (not implemented): " + sel.getTitle());
                }
            }
        });

        // --- ASYNC LOADING ---
        if (manager != null) {
            loadTasksAsync();
        } else {
            overallProgressLabel.setText("Error: Manager not initialized.");
        }
    }

    private void loadTasksAsync() {
        overallProgressLabel.setText("Loading tasks...");
        overallProgressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS); // Show loading
        tasksListView.setVisible(false);

        javafx.concurrent.Task<List<overbooked.Task>> loadTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<overbooked.Task> call() throws Exception {
                System.out.println("Loading tasks from file on background thread...");
                manager.loadFromFile();
                System.out.println("...done loading tasks.");
                List<overbooked.Task> tasks = manager.listTasks();
                tasks.sort(taskComparator); 
                return tasks;
            }
        };

        loadTask.setOnSucceeded(e -> {
            List<overbooked.Task> tasks = loadTask.getValue();
            tasksListView.getItems().setAll(tasks);
            bindToManagerListeners();
            updateOverallProgress(); // <-- Renamed
            tasksListView.setVisible(true);
        });

        loadTask.setOnFailed(e -> {
            overallProgressLabel.setText("Error: Failed to load tasks.");
            overallProgressBar.setProgress(0.0); // Show 0 on fail
            tasksListView.setVisible(true);
            loadTask.getException().printStackTrace();
        });

        new Thread(loadTask).start();
    }

    private void bindToManagerListeners() {
        manager.addChangeListener(() -> Platform.runLater(this::refreshList));
        manager.addReminderListener((task, when) -> Platform.runLater(() ->
            // This will just temporarily show a reminder.
            overallProgressLabel.setText("[Reminder] " + task.getTitle())
        ));
    }

    // --- RENAMED AND UPDATED METHOD ---
    private void updateOverallProgress() {
        if (manager == null) return;
        
        int progress = manager.getProgressPercent();
        int total = manager.listTasks().size();
        
        // 1. Update the progress bar
        overallProgressBar.setProgress(progress / 100.0);
        
        // 2. Style the progress bar
        if (progress == 100) {
            overallProgressBar.setStyle("-fx-accent: #28a745;"); // Green
        } else {
            overallProgressBar.setStyle("-fx-accent: #007bff;"); // Blue
        }

        // 3. Update the text label
        overallProgressLabel.setText(String.format("%d%% (%d Tasks)", progress, total));
    }

    /**
     * Refreshes the list from the manager AND re-sorts it.
     */
    private void refreshList() {
        if (manager == null) return;
        List<overbooked.Task> tasks = manager.listTasks();
        tasks.sort(taskComparator); 
        
        overbooked.Task selected = tasksListView.getSelectionModel().getSelectedItem();
        tasksListView.getItems().setAll(tasks);
        if (selected != null) {
            tasksListView.getSelectionModel().select(selected);
        }
        
        updateOverallProgress(); // <-- Renamed
    }

    // --- UPDATED onAdd METHOD ---
    @FXML
    private void onAdd() {
        String title = newTaskTitle.getText();
        if (title == null || title.isBlank()) { 
            overallProgressLabel.setText("Enter title"); // Show temp error
            return; 
        }
        
        LocalDate date = newTaskDueDate.getValue();
        String timeString = newTaskTime.getText();
        
        // 1. Create the basic task
        overbooked.Task t = new overbooked.Task(title, null, "General");
        
        // 2. Check for date and time
        if (date != null) {
            if (timeString != null && !timeString.isBlank()) {
                // Time is provided, use scheduledFor
                try {
                    LocalTime time = LocalTime.parse(timeString); // Expects "HH:mm"
                    t.setScheduledFor(date.atTime(time));
                    // --- FIX 1: ALSO SET THE DUE DATE ---
                    t.setDueDate(date); 
                    // --- END FIX 1 ---
                } catch (DateTimeParseException ex) {
                    overallProgressLabel.setText("Invalid time. Use HH:mm format.");
                    return; // Stop
                }
            } else {
                // Only date is provided, use dueDate
                t.setDueDate(date);
                t.setScheduledFor(null);
            }
        }
        
        // 3. Create the task in the manager
        try { 
            manager.createTask(t); 
            newTaskTitle.clear(); 
            newTaskDueDate.setValue(null); 
            newTaskTime.clear(); // <-- Clear the new time field
        }
        catch (Exception ex) { 
            ex.printStackTrace(); 
            overallProgressLabel.setText("Failed to add"); // Show temp error
        }
    }
    // --- END UPDATED onAdd METHOD ---

    @FXML
    private void onComplete() {
        overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
        if (sel == null) { 
            overallProgressLabel.setText("Select task"); // Show temp error
            return; 
        }
        try {
            if (sel.isCompleted()) {
                manager.markIncomplete(sel.getId());
            } else {
                manager.markComplete(sel.getId());
            }
            refreshList();
        }
        catch (Exception ex) { 
            ex.printStackTrace(); 
            overallProgressLabel.setText("Failed"); // Show temp error
        }
    }

    @FXML
    private void onDelete() {
        overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
        if (sel == null) { 
            overallProgressLabel.setText("Select task"); // Show temp error
            return; 
        }
        try { 
            manager.deleteTask(sel.getId()); 
        }
        catch (Exception ex) { 
            ex.printStackTrace(); 
            overallProgressLabel.setText("Failed to delete"); // Show temp error
        }
    }

    public void attachManagerIfMissing() {
        if (manager == null) {
            manager = AppContext.getTaskManager();
            if (manager != null) {
                loadTasksAsync();
            }
        }
    }
}