package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;
    @FXML private Button loginButton;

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

            // session level managers
            CalendarManager calendarManager = new CalendarManager();

            // TaskManager requires a Path
            Path tasksPath = Paths.get("overbooked", "data", "default_user",
                    user.getUsername() + "-tasks.json");
            Files.createDirectories(tasksPath.getParent());
            TaskManager taskManager = new TaskManager(tasksPath);

            // register in the shared context for controllers to fetch
            AppContext.setCalendarManager(calendarManager);
            AppContext.setTaskManager(taskManager);

            // load the app shell
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/appShell.fxml"));
            Parent appRoot = fx.load();

            AppController app = fx.getController();
            app.setCurrentUser(user);
            app.init(user.getUsername());

            ((Node) e.getSource()).getScene().setRoot(appRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Login failed due to an error.");
        }
    }

    @FXML
    private void onForgot(ActionEvent e) {
        try {
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/reset_password.fxml"));
            Parent resetRoot = fx.load();
            ResetPasswordController rc = fx.getController();
            rc.setAppController(appController);
            rc.setUserStore(userStore);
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
