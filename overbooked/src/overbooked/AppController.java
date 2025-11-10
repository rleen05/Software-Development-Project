package overbooked;

// --- ALL MISSING IMPORTS ---
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
// --- END IMPORTS ---


public class AppController {

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;

    private String username;
    
    private CalendarManager calendarManager;
    private TaskManager taskManager;

    /**
     * This is now the ONLY place where managers are retrieved and
     * the initial view is loaded.
     */
    public void init(String username) {
        this.username = username;
        
        // 1. Get managers (LoginController should have set them)
        this.taskManager = AppContext.getTaskManager();
        this.calendarManager = AppContext.getCalendarManager(); 

        if (taskManager != null) {
            taskManager.addChangeListener(() -> {
                System.out.println("[AppController] TaskManager changed (user=" + username + "), total tasks=" + taskManager.listTasks().size());
            });
        }
        
        // 2. Load the default view (NOW it's safe)
        setTitle("Monthly Calendar"); 
        showMonth(null); 
    }

    private void setTitle(String s) {
        if (titleLabel != null) titleLabel.setText(s);
    }

    /**
     * Initialize should NOT load any views, because the
     * managers are not ready yet.
     */
    @FXML
    public void initialize() {
        // Do nothing here.
        // The init(username) method will be called by LoginController
        // and will load the default view.
    }

    // --- NEW HELPER METHOD (from LoginController) ---
    /**
     * Tries a few likely resource locations and returns the first non-null URL.
     */
    private URL resolveResource(String name, Label errorLabel) {
        String[] candidates = new String[] {
            "/resources/" + name,          // e.g. /resources/views/month.fxml
            "/" + name                     // e.g. /login.fxml (fallback)
        };
        
        StringBuilder errorLog = new StringBuilder("FXML not found: " + name + "\nTried:\n");
        
        for (String c : candidates) {
            URL u = Main.class.getResource(c);
            System.out.println("[AppController] resolveResource tried: " + c + " -> " + u);
            errorLog.append(c).append(" (").append(u == null ? "FAILED" : "OK").append(")\n");
            if (u != null) return u;
        }
        
        // If we get here, all failed. Show the error.
        System.err.println(errorLog.toString());
        if (errorLabel != null) {
            errorLabel.setText(errorLog.toString());
        } else {
            content.getChildren().setAll(new Label(errorLog.toString()));
        }
        return null;
    }
    // --- END NEW HELPER METHOD ---

    // --- MODIFIED ---
    @FXML
    private void showDay(ActionEvent e) { 
        // This is for the hamburger menu button. Default to today.
        showDay(LocalDate.now()); 
    }
    
    /**
     * NEW public method that MonthController can call.
     * This switches the view to a SPECIFIC day.
     */
    public void showDay(LocalDate date) {
        setTitle("Daily Calendar");
        loadViewWithManagers("views/day.fxml", date);
    }

    @FXML
    private void showWeek(ActionEvent e) { 
        setTitle("Weekly Calendar"); 
        loadViewWithManagers("views/week.fxml", null); // Pass null for date
    }

    @FXML
    private void showMonth(ActionEvent e) { 
        setTitle("Monthly Calendar");
        loadViewWithManagers("views/month.fxml", null); // Pass null for date
    }

    @FXML
    private void showJournal(ActionEvent e) {
        setTitle("My Journal");
        // --- UPDATED: Using loadViewWithManagers ---
        loadViewWithManagers("Journal.fxml", null);
    }

    @FXML
    private void showTasks(ActionEvent e) {
        setTitle("Tasks");
        loadViewWithManagers("tasks.fxml", null);
    }

    /**
     * Helper method to load FXML, get its controller, and call init().
     * NOW uses resolveResource()
     */
    // --- MODIFIED to accept a date ---
    private void loadViewWithManagers(String fxmlName, LocalDate date) {
        try {
            Label errorLabel = new Label(); // For error reporting
            URL fxmlUrl = resolveResource(fxmlName, errorLabel); // Use the helper
            if (fxmlUrl == null) {
                content.getChildren().setAll(errorLabel); // Show detailed error
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Node view = loader.load();
            
            // --- UPDATED to handle all controller types ---
            Object controller = loader.getController();
            if (controller instanceof DayController) {
                // Use the new init method with the date!
                ((DayController) controller).init(calendarManager, taskManager, date);
            } else if (controller instanceof WeekController) {
                ((WeekController) controller).init(calendarManager, taskManager);
            } else if (controller instanceof MonthController) {
                // Pass 'this' (the AppController) to the MonthController
                ((MonthController) controller).init(calendarManager, taskManager, this);
            } else if (controller instanceof JournalController) {
                ((JournalController) controller).init(username);
            } else if (controller instanceof overbooked.TasksController) {
                ((overbooked.TasksController) controller).attachManagerIfMissing();
            }
            
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
            content.getChildren().setAll(new Label("Failed to load view:\n" + fxmlName + "\n\nError:\n" + ex.getMessage()));
        }
    }

    // This method is no longer used
    private void loadCenter(String fxmlPath) {
        // ...
    }

    @FXML
    private void logout(ActionEvent e) {
        try {
            AppContext.shutdown(); 
            
            URL fxmlUrl = resolveResource("login.fxml", null); // Use the helper
            if (fxmlUrl == null) {
                System.err.println("CRITICAL: login.fxml not found!");
                return;
            }

            Parent loginRoot = FXMLLoader.load(fxmlUrl);
            content.getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}