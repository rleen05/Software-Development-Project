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

    // tracks whichever controller is currently in the center
    private Object currentCenterController;

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;
    @FXML private BorderPane root;
    @FXML private HBox toolbar;

    private Theme currentTheme = Theme.DEFAULT;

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

        // make sure tasks are loaded from file BEFORE any calendar view uses them
        TaskManager tm = AppContext.getTaskManager();
        if (tm != null) {
            try {
                tm.loadFromFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void setTitle(String s) {
        if (titleLabel != null) titleLabel.setText(s);
    }

    @FXML
    public void initialize() {
        setTitle("Monthly Calendar");
        loadCenter("/views/month.fxml");

        // apply whatever theme we currently have
        ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);

        if (content != null) {
            content.setStyle("-fx-background-color: " + toHex(currentTheme.bg) + ";");
        }
    }

    public void openDayView() {
        setTitle("Daily Calendar");
        loadCenter("/views/day.fxml");
    }

    public void openWeekView()
    {
        setTitle("Weekly Calendar");
        loadCenter("/views/week.fxml");
    }

    public void openMonthView() 
    {
        setTitle("Monthly Calendar");
        loadCenter("/views/month.fxml");
    }

    @FXML
    private void showDay(ActionEvent e) {
        openDayView();
    }

    @FXML
    private void showWeek(ActionEvent e) {
        openWeekView();
    }

    @FXML
    private void showMonth(ActionEvent e) {
        openMonthView();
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
            currentCenterController = journalController;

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
            // when we switch away from the journal view, clear this special reference
            journalController = null;

            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
            Node view = loader.load();

            Object controller = loader.getController();
            currentCenterController = controller;

            TaskManager tm = AppContext.getTaskManager();

           if (controller instanceof MonthController mc) {
                mc.setAppController(this);

            // Use the app selected date to choose which month to show
            mc.setAnchorDate(selectedDate);

            if (tm != null) {
                mc.setTaskManager(tm);
                mc.refreshMonth();
                tm.addChangeListener(() -> Platform.runLater(mc::refreshMonth));
            } else {
                
            mc.refreshMonth();

            }
            mc.applyTheme(currentTheme);


            } else if (controller instanceof WeekController wc) {
                wc.setAppController(this);
                wc.setAnchorDate(selectedDate);  // new line: use the app selected date

            if (tm != null) {
                wc.setTaskManager(tm);
                wc.refreshWeek();
                tm.addChangeListener(() -> Platform.runLater(wc::refreshWeek));
            } else {
            wc.refreshWeek();
            }
            wc.applyTheme(currentTheme);

            } else if (controller instanceof DayController dc) {
                dc.setAppController(this);
                dc.setShownDate(selectedDate);   // use the date the app stored

        if (tm != null) {
            dc.setTaskManager(tm);
            dc.refreshDay();
            tm.addChangeListener(() -> Platform.runLater(dc::refreshDay));
        } else {
            dc.refreshDay();
        }
        dc.applyTheme(currentTheme);

        } else if (controller instanceof TasksController tc) {
                tc.setAppController(this);
                tc.attachManagerIfMissing();
                tc.applyTheme(currentTheme);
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

            // settings is a special view, do not treat it as the main center controller
            currentCenterController = null;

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

        // frame chrome
        ThemeManager.applyTheme(t, root, toolbar, titleLabel, hamburger);

        // main background behind all views
        if (content != null) {
            content.setStyle("-fx-background-color: " + toHex(t.bg) + ";");
        }

        // center view
        if (currentCenterController instanceof MonthController mc) {
            mc.applyTheme(t);
        } else if (currentCenterController instanceof WeekController wc) {
            wc.applyTheme(t);
        } else if (currentCenterController instanceof DayController dc) {
            dc.applyTheme(t);
        } else if (currentCenterController instanceof TasksController tc) {
            tc.applyTheme(t);
        }

        // journal view if loaded
        if (journalController != null) {
            journalController.applyTheme(t);
        }

        persistThemeForCurrentUser();
    }

    private java.nio.file.Path themeFileFor(String user) {
        // single global app theme file for now
        return java.nio.file.Paths.get("overbooked", "data", "default_user", "theme.properties");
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
            java.nio.file.Files.createDirectories(f.getParent());
            var p = new java.util.Properties();
            p.setProperty("bg", toHex(currentTheme.bg));
            p.setProperty("toolbar", toHex(currentTheme.toolbar));
            p.setProperty("text", toHex(currentTheme.text));
            p.setProperty("rows", currentTheme.rows == null ? "auto" : toHex(currentTheme.rows));
            try (var out = java.nio.file.Files.newOutputStream(f)) {
                p.store(out, "overbooked theme");
            }
        } catch (Exception ignore) { }
    }

    private void loadThemeFor(String user) {
        var f = themeFileFor(user);
        if (!java.nio.file.Files.exists(f)) {
            // use whatever default currentTheme we already have
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);

            if (content != null) {
                content.setStyle("-fx-background-color: " + toHex(currentTheme.bg) + ";");
            }

            // also re theme center and journal
            if (currentCenterController instanceof MonthController mc) {
                mc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof WeekController wc) {
                wc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof DayController dc) {
                dc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof TasksController tc) {
                tc.applyTheme(currentTheme);
            }
            if (journalController != null) {
                journalController.applyTheme(currentTheme);
            }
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

            if (content != null) {
                content.setStyle("-fx-background-color: " + toHex(currentTheme.bg) + ";");
            }

            if (currentCenterController instanceof MonthController mc) {
                mc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof WeekController wc) {
                wc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof DayController dc) {
                dc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof TasksController tc) {
                tc.applyTheme(currentTheme);
            }

            if (journalController != null) {
                journalController.applyTheme(currentTheme);
            }
        } catch (Exception ignore) {
            ThemeManager.applyTheme(currentTheme, root, toolbar, titleLabel, hamburger);

            if (content != null) {
                content.setStyle("-fx-background-color: " + toHex(currentTheme.bg) + ";");
            }

            if (currentCenterController instanceof MonthController mc) {
                mc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof WeekController wc) {
                wc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof DayController dc) {
                dc.applyTheme(currentTheme);
            } else if (currentCenterController instanceof TasksController tc) {
                tc.applyTheme(currentTheme);
            }
            if (journalController != null) {
                journalController.applyTheme(currentTheme);
            }
        }
    }
}
