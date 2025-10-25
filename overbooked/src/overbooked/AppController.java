package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.MenuButton;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;

public class AppController {

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;

    private String username;

    public void init(String username) {
        this.username = username;

        // Optionally: register a change listener so UI views can be refreshed automatically.
        TaskManager tm = AppContext.getTaskManager();
        if (tm != null) {
            // ... (existing code is fine) ...
            tm.addChangeListener(() -> {
                System.out.println("[AppController] TaskManager changed (user=" + username + "), total tasks=" + tm.listTasks().size());
            });
        }
    }

    private void setTitle(String s) {
        if (titleLabel != null) titleLabel.setText(s);
    }

    @FXML
    public void initialize() {
        // Load default view
        setTitle("Monthly Calendar"); 
        loadCenter("/resources/month.fxml");
    }

    @FXML
    private void showDay(ActionEvent e)   { 
        setTitle("Daily Calendar");
        loadCenter("/resources/day.fxml"); 
    }

    @FXML
    private void showWeek(ActionEvent e)  { 
        setTitle("Weekly Calendar"); 
        loadCenter("/resources/week.fxml"); 
    }

    @FXML
    private void showMonth(ActionEvent e) { 
        setTitle("Monthly Calendar");
        loadCenter("/resources/month.fxml"); 
    }

    @FXML
    private void showJournal(ActionEvent e) {
        setTitle("My Journal");
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/resources/Journal.fxml"));
            Parent journalRoot = loader.load();

            JournalController controller = loader.getController();
            controller.init(username);

            content.getChildren().setAll(journalRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void showTasks(ActionEvent e) {
        setTitle("Tasks");
        try {
            // This logic was already correct, just simplified it to the one path
            URL fxmlUrl = Main.class.getResource("/resources/tasks.fxml");

            if (fxmlUrl == null) {
                System.err.println("tasks.fxml not found on classpath at /resources/tasks.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Node view = loader.load(); // IOException handled by catch below

            // attach controller and ensure it has the TaskManager
            Object controller = loader.getController();
            if (controller instanceof overbooked.TasksController) {
                ((overbooked.TasksController) controller).attachManagerIfMissing();
            }

            content.getChildren().setAll(view);

        } catch (IOException ex) {
            ex.printStackTrace();
            // optional: show a user-friendly error in the UI (if you have a status Label)
        }
    }

    private void loadCenter(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
            Node view = loader.load();
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void logout(ActionEvent e) {
        try {
            // Assumes login.fxml is also in resources, based on your build log
            Parent loginRoot = FXMLLoader.load(Main.class.getResource("/resources/login.fxml"));
            content.getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

