
package overbooked;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

import javafx.scene.paint.Color;


public class TasksController {

    // UI refs
    @FXML private javafx.scene.control.ListView<overbooked.Task> tasksListView; // fully qualified to avoid shadowing
    @FXML private TextField newTaskTitle;
    @FXML private javafx.scene.control.DatePicker newTaskDueDate;
    @FXML private TextField newTaskTime;
    @FXML private Button addButton;
    @FXML private Button completeButton;
    @FXML private ProgressBar overallProgressBar;
    @FXML private Label overallProgressLabel;

    // App link
    private AppController appController;
    public void setAppController(AppController app) { this.appController = app; }

    // Data
    private TaskManager manager;
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ISO_LOCAL_DATE;

    // Sort order
    private final Comparator<overbooked.Task> taskComparator =
        Comparator.comparing(overbooked.Task::isCompleted)
                  .thenComparing(overbooked.Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(overbooked.Task::getTitle);

    @FXML
    public void initialize() {
        manager = AppContext.getTaskManager();

        // Cell factory lives right here
        tasksListView.setCellFactory(list -> new javafx.scene.control.ListCell<overbooked.Task>() {
            private final ComboBox<Integer> progressCombo =
                new ComboBox<>(FXCollections.observableArrayList(0, 25, 50, 75, 100));
            private final ProgressBar progressBar = new ProgressBar();
            private final Label titleLabel = new Label();
            private final Label dueLabel = new Label();
            private final VBox textVBox = new VBox(titleLabel, dueLabel);
            private final HBox layout = new HBox(5, progressCombo, progressBar, textVBox);

            private overbooked.Task currentTask;
            private boolean isUpdating = false;

            private final DateTimeFormatter dateTimeFmt =
                DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm");

            {
                titleLabel.setStyle("-fx-font-weight: bold;");
                layout.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(textVBox, Priority.ALWAYS);
                progressBar.setPrefWidth(100);
                progressCombo.setPrefWidth(80);

                progressCombo.setOnAction(e -> {
                    if (currentTask != null && !isUpdating) {
                        try {
                            Integer selected = progressCombo.getValue();
                            if (selected != null) {
                                manager.setProgress(currentTask.getId(), selected);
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
                currentTask = task;

                if (empty || task == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    progressCombo.setValue(task.getProgress());
                    progressBar.setProgress(task.getProgress() / 100.0);

                    if (task.isCompleted()) {
                        progressBar.setStyle("-fx-accent: #28a745;");
                    } else if (task.isOverdue()) {
                        progressBar.setStyle("-fx-accent: #dc3545;");
                    } else {
                        progressBar.setStyle("-fx-accent: #007bff;");
                    }

                    titleLabel.setText(task.getTitle());

                    String dueText = "No due date";
                    if (task.getScheduledFor() != null) {
                        dueText = "Due: " + task.getScheduledFor().format(dateTimeFmt);
                    } else if (task.getDueDate() != null) {
                        dueText = "Due: " + task.getDueDate().format(dateFmt);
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
                isUpdating = false;
            }
        });

        tasksListView.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                overbooked.Task sel = tasksListView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    System.out.println("Editing task not implemented: " + sel.getTitle());
                }
            }
        });

        if (manager != null) {
            loadTasksAsync();
        } else {
            overallProgressLabel.setText("Error: Manager not initialized.");
        }
    }

    private void loadTasksAsync() {
        overallProgressLabel.setText("Loading tasks...");
        overallProgressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        tasksListView.setVisible(false);

        javafx.concurrent.Task<List<overbooked.Task>> loadTask = new javafx.concurrent.Task<>() {
            @Override
                protected List<overbooked.Task> call() throws Exception {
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
            overallProgressBar.setProgress(0.0);
            tasksListView.setVisible(true);
            loadTask.getException().printStackTrace();
        });

        new Thread(loadTask).start();
    }

    private void bindToManagerListeners() {
        manager.addChangeListener(() -> Platform.runLater(this::refreshList));
        manager.addReminderListener((task, when) ->
            Platform.runLater(() ->
                overallProgressLabel.setText("[Reminder] " + task.getTitle())
            )
        );
    }

    private void updateOverallProgress() {
        if (manager == null) return;
        int progress = manager.getProgressPercent();
        int total = manager.listTasks().size();

        overallProgressBar.setProgress(progress / 100.0);
        if (progress == 100) {
            overallProgressBar.setStyle("-fx-accent: #28a745;");
        } else {
            overallProgressBar.setStyle("-fx-accent: #007bff;");
        }
        overallProgressLabel.setText(String.format("%d%% (%d Tasks)", progress, total));
    }

    private void refreshList() {
        if (manager == null) return;
        List<overbooked.Task> tasks = manager.listTasks();
        tasks.sort(taskComparator);

        overbooked.Task selected = tasksListView.getSelectionModel().getSelectedItem();
        tasksListView.getItems().setAll(tasks);
        if (selected != null) {
            tasksListView.getSelectionModel().select(selected);
        }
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
        String timeString = newTaskTime.getText();

        overbooked.Task t = new overbooked.Task(title, null, "General");

        if (date != null) {
            if (timeString != null && !timeString.isBlank()) {
                try {
                    LocalTime time = LocalTime.parse(timeString); // expects HH:mm
                    t.setScheduledFor(date.atTime(time));
                    t.setDueDate(date);
                } catch (DateTimeParseException ex) {
                    overallProgressLabel.setText("Invalid time. Use HH:mm.");
                    return;
                }
            } else {
                t.setDueDate(date);
                t.setScheduledFor(null);
            }
        }

        try {
            manager.createTask(t);
            newTaskTitle.clear();
            newTaskDueDate.setValue(null);
            newTaskTime.clear();
        } catch (Exception ex) {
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
            if (sel.isCompleted()) {
                manager.markIncomplete(sel.getId());
            } else {
                manager.markComplete(sel.getId());
            }
            refreshList();
        } catch (Exception ex) {
            ex.printStackTrace();
            overallProgressLabel.setText("Failed");
        }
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
        } catch (Exception ex) {
            ex.printStackTrace();
            overallProgressLabel.setText("Failed to delete");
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

    public void applyTheme(Theme t) {
        if (t == null) return;

        String bg   = toHex(t.bg);
        String rows = toHex(t.rows != null ? t.rows : t.bg);
        String text = toHex(t.text);

        // main list background uses rows color so it matches journal cards
        if (tasksListView != null) {
            tasksListView.setStyle(
                "-fx-control-inner-background: " + rows + ";" +
                "-fx-background-color: " + rows + ";"
            );
         }

    // inputs at the top
    if (newTaskTitle != null) {
        newTaskTitle.setStyle("-fx-text-fill: " + text + ";");
    }
    if (newTaskTime != null) {
        newTaskTime.setStyle("-fx-text-fill: " + text + ";");
    }

    // progress label
    if (overallProgressLabel != null) {
        overallProgressLabel.setStyle("-fx-text-fill: " + text + ";");
    }
}


    private static String toHex(Color c) {
        int r = (int)Math.round(c.getRed() * 255);
        int g = (int)Math.round(c.getGreen() * 255);
        int b = (int)Math.round(c.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

}
