package overbooked;

import javafx.application.Platform;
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

import java.time.LocalDate;

public class AppController {

    private JournalController journalController;

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;
    @FXML private BorderPane root;
    @FXML private HBox toolbar;

    private Theme currentTheme = new Theme(
            javafx.scene.paint.Color.web("#1b1033"),
            javafx.scene.paint.Color.web("#2a1b4d"),
            javafx.scene.paint.Color.web("#ffffff"),
            null
    );

    private final UserStore userStore = new UserStore();
    private User currentUser;

    private LocalDate selectedDate = LocalDate.now();
    public void setSelectedDate(LocalDate d) { this.selectedDate = d; }
    public LocalDate getSelectedDate() { return this.selectedDate; }

    public void setCurrentUser(User u) { this.currentUser = u; }
    public User getCurrentUser() { return currentUser; }
    public UserStore getUserStore() { return userStore; }

    public void init(String username) {
        if (username != null) {
            this.currentUser = userStore.find(username);
        }
        loadThemeFor(username != null ? username : "default");
    }

    private void setTitle(String s) {
        if (titleLabel != null) titleLabel.setText(s);
    }

    @FXML
    public void initialize() {
        setTitle("Monthly Calendar");
        loadCenter("/views/month.fxml");
        ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
    }

    public void openDayView() {
        setTitle("Daily Calendar");
        loadCenter("/views/day.fxml");
    }

    @FXML
    private void showDay(ActionEvent e) {
        setTitle("Daily Calendar");
        loadCenter("/views/day.fxml");
    }

    @FXML
    private void showWeek(ActionEvent e) {
        setTitle("Weekly Calendar");
        loadCenter("/views/week.fxml");
    }

    @FXML
    private void showMonth(ActionEvent e) {
        setTitle("Monthly Calendar");
        loadCenter("/views/month.fxml");
    }

    @FXML
    private void showTasks(ActionEvent e) {
        setTitle("Tasks");
        loadCenter("/tasks.fxml");
    }

    @FXML
    private void showJournal(ActionEvent e) {
        setTitle("My Journal");
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/Journal.fxml"));
            Parent journalRoot = loader.load();

            journalController = loader.getController();
            journalController.setUserStore(userStore);
            journalController.init(currentUser != null ? currentUser.getUsername() : null);
            journalController.applyTheme(currentTheme);

            content.getChildren().setAll(journalRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadCenter(String fxmlPath) {
        try {
            journalController = null;

            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
            Node view = loader.load();

            Object controller = loader.getController();
            TaskManager tm = AppContext.getTaskManager();

            if (controller instanceof MonthController mc) {
                mc.setAppController(this);
                if (tm != null) {
                    mc.setTaskManager(tm);
                    mc.refreshMonth();
                    tm.addChangeListener(() -> Platform.runLater(mc::refreshMonth));
                } else {
                    mc.refreshMonth();
                }
            } else if (controller instanceof WeekController wc) {
                wc.setAppController(this);
                if (tm != null) {
                    wc.setTaskManager(tm);
                    wc.refreshWeek();
                    tm.addChangeListener(() -> Platform.runLater(wc::refreshWeek));
                } else {
                    wc.refreshWeek();
                }
            } else if (controller instanceof DayController dc) {
                dc.setAppController(this);
                if (tm != null) {
                    dc.setTaskManager(tm);
                    dc.refreshDay();
                    tm.addChangeListener(() -> Platform.runLater(dc::refreshDay));
                } else {
                    dc.refreshDay();
                }
            } else if (controller instanceof TasksController tc) {
                tc.setAppController(this);
                tc.attachManagerIfMissing();
            }

            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void logout(ActionEvent e) {
        try {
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

    @FXML
    private void showSettings() {
        try {
            var url = Main.class.getResource("/settings.fxml");
            System.out.println("Loading Settings.fxml => " + url);
            if (url == null) return;

            FXMLLoader fx = new FXMLLoader(url);
            Parent view = fx.load();
            SettingsController sc = fx.getController();
            sc.init(this, currentTheme);
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void closeSettings() {
        showMonth(null);
    }

    void applyUserTheme(Theme t) {
        currentTheme = t;
        ThemeManager.applyTheme(t, root, toolbar, titleLabel, hamburger);
        if (journalController != null) {
            journalController.applyTheme(t);
        }
        persistThemeForCurrentUser();
    }

    private java.nio.file.Path themeFileFor(String user) {
        return java.nio.file.Paths.get("overbooked","data","default_user", user + ".properties");
    }

    private static String toHex(javafx.scene.paint.Color c) {
        int r = (int)Math.round(c.getRed()*255);
        int g = (int)Math.round(c.getGreen()*255);
        int b = (int)Math.round(c.getBlue()*255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

    private static javafx.scene.paint.Color fromHex(String s, String fallback) {
        return javafx.scene.paint.Color.web(s != null ? s : fallback);
    }

    private void persistThemeForCurrentUser() {
        String user = currentUser != null ? currentUser.getUsername() : "default";
        var f = themeFileFor(user);
        try {
            java.nio.file.Files.createDirectories(f.getParent());
            var p = new java.util.Properties();
            p.setProperty("bg", toHex(currentTheme.bg));
            p.setProperty("toolbar", toHex(currentTheme.toolbar));
            p.setProperty("text", toHex(currentTheme.text));
            p.setProperty("rows", currentTheme.rows == null ? "auto" : toHex(currentTheme.rows));
            try (var out = java.nio.file.Files.newOutputStream(f)) { p.store(out, "overbooked theme"); }
        } catch (Exception ignore) {}
    }

    private void loadThemeFor(String user) {
        var f = themeFileFor(user);
        if (!java.nio.file.Files.exists(f)) {
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);
            return;
        }
        try (var in = java.nio.file.Files.newInputStream(f)) {
            var p = new java.util.Properties();
            p.load(in);

            var bg  = fromHex(p.getProperty("bg"), "#1b1033");
            var tb  = fromHex(p.getProperty("toolbar"), "#2a1b4d");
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
