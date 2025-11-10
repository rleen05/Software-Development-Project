package overbooked;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Properties;

/**
 * MERGED AppController.
 * This is now the central controller for the entire application,
 * managing themes and holding instances of the managers.
 */
public class AppController {

    // --- FXML Fields from appShell.fxml ---
    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;
    @FXML private BorderPane root;
    @FXML private HBox toolbar;

    // --- New Fields from Teammate ---
    private JournalController journalController;
    private Theme currentTheme = new Theme(
        javafx.scene.paint.Color.web("#1b1033"),
        javafx.scene.paint.Color.web("#2a1b4d"),
        javafx.scene.paint.Color.web("#ffffff"),
        null
    );
    private final UserStore userStore = new UserStore();
    private User currentUser;

    // --- Merged Fields from Your Branch ---
    private String username;
    private CalendarManager calendarManager;
    private TaskManager taskManager;

    // --- Public Setters for LoginController to use ---
    public void setCurrentUser(User u) { this.currentUser = u; }
    public UserStore getUserStore() { return userStore; }
    public void setTaskManager(TaskManager tm) { this.taskManager = tm; }
    public void setCalendarManager(CalendarManager cm) { this.calendarManager = cm; }
    
    /**
     * Called by LoginController AFTER managers are set.
     * This replaces your old init() and your teammate's initialize().
     */
    public void init(String username) {
        this.username = username;
        this.currentUser = userStore.find(username);
        
        // 1. Load theme
        loadThemeFor(username);

        // 2. Add listener to TaskManager (from your branch)
        if (taskManager != null) {
            taskManager.addChangeListener(() -> {
                System.out.println("[AppController] TaskManager changed, total tasks=" + taskManager.listTasks().size());
            });
        }
        
        // 3. Load the default view (Month)
        setTitle("Monthly Calendar"); // <-- This will now work
        showMonth(null); // Load default view
    }

    // --- THIS METHOD WAS MISSING (FIX for errors 1-7) ---
    private void setTitle(String s) {
        if (titleLabel != null) titleLabel.setText(s);
    }
    // --- END FIX ---

    /**
     * FXML initialize() - now only applies the default theme.
     * The main init() is called by LoginController.
     */
    @FXML
    public void initialize() {
        ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
    }

    // --- Merged Navigation Methods ---

    @FXML
    private void showDay(ActionEvent e) {
        showDay(LocalDate.now());
    }

    // Public method for MonthController to call
    public void showDay(LocalDate date) {
        setTitle("Daily Calendar");
        loadViewWithManagers("views/day.fxml", date);
    }

    @FXML
    public void showWeek(ActionEvent e) {
        setTitle("Weekly Calendar");
        loadViewWithManagers("views/week.fxml", null);
    }

    @FXML
    public void showMonth(ActionEvent e) {
        setTitle("Monthly Calendar");
        loadViewWithManagers("views/month.fxml", null);
    }

    @FXML
    public void showTasks(ActionEvent e) {
        setTitle("Tasks");
        loadViewWithManagers("tasks.fxml", null);
    }
    
    @FXML
    public void showJournal(ActionEvent e) {
        setTitle("My Journal");
        loadViewWithManagers("Journal.fxml", null);
    }

    @FXML
    public void showSettings(ActionEvent e) {
        setTitle("Settings");
        loadViewWithManagers("settings.fxml", null);
    }
    
    @FXML
    public void logout(ActionEvent e) {
        try {
            if(taskManager != null) {
                // We can't use AppContext anymore, but we can get the manager
                // to shut down its scheduler
                taskManager.shutdown();
            }
            currentUser = null;
            
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/login.fxml"));
            Parent loginRoot = fx.load();

            LoginController lc = fx.getController();
            lc.setAppController(this);
            lc.setUserStore(userStore);

            content.getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    // --- Merged View Loader (YOURS) ---
    // This is the key to making your views work.
    
    private URL resolveResource(String name, Label errorLabel) {
        String[] candidates = new String[]{
            "/resources/" + name,      // e.g., /resources/tasks.fxml
            "/resources/views/" + name, // e.g., /resources/views/day.fxml
            "/" + name                 // e.g., /login.fxml
        };

        StringBuilder errorLog = new StringBuilder("FXML not found: " + name + "\nTried:\n");

        for (String c : candidates) {
            URL u = Main.class.getResource(c);
            System.out.println("[AppController] resolveResource tried: " + c + " -> " + u);
            errorLog.append(c).append(" (").append(u == null ? "FAILED" : "OK").append(")\n");
            if (u != null) return u;
        }

        System.err.println(errorLog.toString());
        if (errorLabel != null) {
            errorLabel.setText(errorLog.toString());
        } else {
            content.getChildren().setAll(new Label(errorLog.toString()));
        }
        return null;
    }

    private void loadViewWithManagers(String fxmlName, LocalDate date) {
        try {
            journalController = null; // Clear old reference
            
            Label errorLabel = new Label();
            URL fxmlUrl = resolveResource(fxmlName, errorLabel);
            if (fxmlUrl == null) {
                content.getChildren().setAll(errorLabel);
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Node view = loader.load();
            
            Object controller = loader.getController();

            // --- Your Manager Injection Logic ---
            if (controller instanceof DayController) {
                ((DayController) controller).init(calendarManager, taskManager, date);
            } else if (controller instanceof WeekController) {
                ((WeekController) controller).init(calendarManager, taskManager);
            } else if (controller instanceof MonthController) {
                ((MonthController) controller).init(calendarManager, taskManager, this);
            } else if (controller instanceof overbooked.TasksController) {
                // --- THIS IS THE NEW INJECTION (FIX for error 10-11) ---
                // Instead of using AppContext, we pass the managers directly.
                ((overbooked.TasksController) controller).init(taskManager);
                // --- END ---
            
            // --- Teammate's Controller Injection Logic ---
            } else if (controller instanceof JournalController) {
                journalController = (JournalController) controller;
                journalController.setUserStore(userStore);
                journalController.init(currentUser != null ? currentUser.getUsername() : null);
                journalController.applyTheme(currentTheme);
            } else if (controller instanceof SettingsController) {
                ((SettingsController) controller).init(this, currentTheme);
            }
            
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
            content.getChildren().setAll(new Label("Failed to load view:\n" + fxmlName + "\n\nError:\n" + ex.getMessage()));
        }
    }

    // --- Teammate's Theme Methods ---
    
    void closeSettings() {
        showMonth(null); // Return to default view
    }

    void applyUserTheme(Theme t) {
        currentTheme = t;
        ThemeManager.applyTheme(t, root, toolbar, titleLabel, hamburger);
        if (journalController != null) {
            journalController.applyTheme(t);
        }
        persistThemeForCurrentUser();
    }

    private Path themeFileFor(String user) {
        // Use teammate's user folder structure
        return Paths.get("overbooked", "data", "users", user, "theme.properties");
    }

    private static String toHex(javafx.scene.paint.Color c) {
        int r = (int) Math.round(c.getRed() * 255);
        int g = (int) Math.round(c.getGreen() * 255);
        int b = (int) Math.round(c.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

    private static javafx.scene.paint.Color fromHex(String s, String fallback) {
        return javafx.scene.paint.Color.web(s != null ? s : fallback);
    }

    private void persistThemeForCurrentUser() {
        String user = currentUser != null ? currentUser.getUsername() : "default";
        var f = themeFileFor(user);
        try {
            Files.createDirectories(f.getParent());
            var p = new Properties();
            p.setProperty("bg", toHex(currentTheme.bg));
            p.setProperty("toolbar", toHex(currentTheme.toolbar));
            p.setProperty("text", toHex(currentTheme.text));
            p.setProperty("rows", currentTheme.rows == null ? "auto" : toHex(currentTheme.rows));
            try (var out = Files.newOutputStream(f)) { p.store(out, "overbooked theme"); }
        } catch (Exception ignore) {}
    }

    private void loadThemeFor(String user) {
        var f = themeFileFor(user);
        if (!Files.exists(f)) {
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
            return;
        }
        try (var in = Files.newInputStream(f)) {
            var p = new Properties();
            p.load(in);

            var bg = fromHex(p.getProperty("bg"), "#1b1033");
            var tb = fromHex(p.getProperty("toolbar"), "#2a1b4d");
            var txt = fromHex(p.getProperty("text"), "#ffffff");
            var rowsProp = p.getProperty("rows", "auto");
            javafx.scene.paint.Color rows =
                "auto".equalsIgnoreCase(rowsProp) ? null : javafx.scene.paint.Color.web(rowsProp);

            currentTheme = new Theme(bg, tb, txt, rows);
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
            if (journalController != null) journalController.applyTheme(currentTheme);
        } catch (Exception ignore) {
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
        }
    }
}