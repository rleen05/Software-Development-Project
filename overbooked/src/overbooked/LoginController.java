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

import java.nio.file.Paths;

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

            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/appShell.fxml"));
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
            Parent resetRoot = FXMLLoader.load(Main.class.getResource("/reset_password.fxml"));
            ((Node) e.getSource()).getScene().setRoot(resetRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open reset password page.");
        }
    }

    @FXML
    private void onRegister(ActionEvent e) {
        try {
            Parent registerRoot = FXMLLoader.load(Main.class.getResource("/Register.fxml"));
            ((Node) e.getSource()).getScene().setRoot(registerRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open registration page.");
        }
    }
}
