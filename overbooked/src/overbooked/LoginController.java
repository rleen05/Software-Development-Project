package overbooked;

// --- ALL MISSING IMPORTS ---
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
// --- END IMPORTS ---


public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;
    @FXML private Button loginButton; // add fx:id="loginButton" in login.fxml for the button

    @FXML
    public void initialize() {
        // Optional quality of life
        if (loginButton != null) {
            loginButton.disableProperty().bind(
                usernameField.textProperty().isEmpty()
                    .or(passwordField.textProperty().isEmpty())
            );
        }
    }

    /**
     * Minimal helper that tries a few likely resource locations and returns the first non-null URL.
     * Keeps behavior tolerant to different build setups (resources copied to root vs kept under resources/).
     */
    private URL resolveResource(String name) {
        String[] candidates = new String[] {
            "/" + name,                     // classpath root, e.g. /Register.fxml
            "/resources/" + name,           // preserved resources folder, e.g. /resources/Register.fxml
            "/overbooked/resources/" + name,  // older package-preserved path
            "/overbooked/" + name             // fallback
        };
        for (String c : candidates) {
            URL u = Main.class.getResource(c);
            System.out.println("resolveResource tried: " + c + " -> " + u);
            if (u != null) return u;
        }
        return null;
    }

    @FXML
    private void onLogin(ActionEvent e) {
        String u = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String p = passwordField.getText() == null ? "" : passwordField.getText();

        if (u.isEmpty() || p.isEmpty()) {
            message.setText("Please enter username and password.");
            return;
        }

        try {
            // Choose the right data path for how you run the app
            // If you run from the project root, keep this:
            UserStore store = new UserStore(Paths.get("overbooked", "data"));
            // If you run from inside overbooked, change to:
            // UserStore store = new UserStore(Paths.get("data"));

            User user = store.find(u);
            if (user == null) {
                message.setText("User does not exist. Please register.");
                passwordField.clear();
                return;
            }

            if (!PasswordUtil.verifyPassword(p, user.getPasswordHash())) {
                message.setText("Invalid password.");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }

            // ======== CREATE AND SET MANAGERS ========
            
            // 1. TaskManager
            // tasks path: overbooked/data/users/<username>/tasks.csv
            var tasksPath = Paths.get("overbooked", "data", "users", u, "tasks.csv");
            TaskManager taskManager = new TaskManager(tasksPath); // may throw IOException
            AppContext.setTaskManager(taskManager);
            AppContext.setCurrentUsername(u);
            
            // --- THIS IS THE FIX ---
            // 2. CalendarManager
            // (I'm guessing the constructor is empty)
            CalendarManager calendarManager = new CalendarManager();
            AppContext.setCalendarManager(calendarManager);
            // --- END FIX ---
            
            // ==========================================================================

            // load app shell (use tolerant resource lookup)
            URL appShellUrl = resolveResource("appShell.fxml");
            if (appShellUrl == null) {
                message.setText("Internal error: appShell.fxml not found.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(appShellUrl);
            Parent appRoot = loader.load();
            AppController app = loader.getController();
            app.init(u);

            ((Node) e.getSource()).getScene().setRoot(appRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Login failed due to an error.");
        }
    }

    @FXML
    private void onForgot(ActionEvent e) {
        try {
            URL url = resolveResource("reset_password.fxml");
            if (url == null) {
                message.setText("Reset page missing (reset_password.fxml).");
                return;
            }
            Parent resetRoot = FXMLLoader.load(url);
            ((Node) e.getSource()).getScene().setRoot(resetRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open reset password page.");
        }
    }

    @FXML
    private void onRegister(ActionEvent e) {
        try {
            URL url = resolveResource("Register.fxml");
            if (url == null) {
                message.setText("Register page missing (Register.fxml).");
                return;
            }
            Parent registerRoot = FXMLLoader.load(url);
            ((Node) e.getSource()).getScene().setRoot(registerRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open registration page.");
        }
    }
}