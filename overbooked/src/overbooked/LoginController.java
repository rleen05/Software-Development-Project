package overbooked;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException; // Added
import java.net.URL;
import java.nio.file.Paths;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;
    @FXML private Button loginButton;

    // --- Injected from Main ---
    private AppController appController;
    private UserStore userStore;

    public void setAppController(AppController app) { this.appController = app; }
    public void setUserStore(UserStore store) { this.userStore = store; }

    @FXML
    public void initialize() {
        if (loginButton != null) {
            loginButton.disableProperty().bind(
                usernameField.textProperty().isEmpty()
                    .or(passwordField.textProperty().isEmpty())
            );
        }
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
            User user = userStore.find(u);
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

            // --- MERGED LOGIC ---
            // 1. Set the user
            appController.setCurrentUser(user);

            // 2. Create and set the TaskManager (from your branch)
            var tasksPath = Paths.get("overbooked", "data", "users", u, "tasks.csv");
            TaskManager taskManager = new TaskManager(tasksPath);
            appController.setTaskManager(taskManager); // Pass to AppController
            
            // --- REMOVED AppContext (FIX for error 8) ---
            // AppContext.setTaskManager(taskManager); // <-- REMOVED
            // --- END ---

            // 4. Create and set the CalendarManager (from your branch)
            CalendarManager calendarManager = new CalendarManager();
            // calendarManager.seedSampleEvents(); // Optional: for testing
            appController.setCalendarManager(calendarManager); // Pass to AppController
            
            // --- REMOVED AppContext (FIX for error 9) ---
            // AppContext.setCalendarManager(calendarManager); // <-- REMOVED
            // --- END ---
            
            // Load the app shell and set the *same* AppController instance
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/appShell.fxml"));
            loader.setController(appController); 
            Parent appRoot = loader.load();
            
            // Call init AFTER loading, so FXML fields are ready
            appController.init(u); 

            ((Node) e.getSource()).getScene().setRoot(appRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Login failed due to an error.");
        }
    }

    @FXML
    private void onForgot(ActionEvent e) {
        // This is from your teammate, assuming ResetPasswordController exists
        try {
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/reset_password.fxml"));
            Parent resetRoot = fx.load();
            // You'll need to create ResetPasswordController.java
            // ResetPasswordController rc = fx.getController();
            // rc.setAppController(appController);
            // rc.setUserStore(userStore);
            ((Node) e.getSource()).getScene().setRoot(resetRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open reset password page.");
        }
    }

    @FXML
    private void onRegister(ActionEvent e) {
        try {
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/Register.fxml"));
            Parent registerRoot = fx.load();
            RegisterController rc = fx.getController();
            rc.setAppController(appController);
            rc.setUserStore(userStore);
            ((Node) e.getSource()).getScene().setRoot(registerRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open registration page.");
        }
    }
}