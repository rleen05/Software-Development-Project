package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;

import java.nio.file.Paths;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;

    @FXML
    private void onLogin(ActionEvent e) {
        String u = usernameField.getText();
        String p = passwordField.getText();

        if (u == null || u.isBlank() || p == null || p.isBlank()) {
            message.setText("Please enter username and password.");
            return;
        }

        try {
            UserStore store = new UserStore(Paths.get("data"));
            User user = store.find(u);

            if (user == null) {
                message.setText("User does not exist. Please register.");
                return;
            }

            if (!PasswordUtil.verifyPassword(p, user.getPasswordHash())) {
                message.setText("Invalid password.");
                return;
            }

            // Login successful → switch to app
            Parent appRoot = FXMLLoader.load(getClass().getResource("/overbooked/appShell.fxml"));
            ((Node)e.getSource()).getScene().setRoot(appRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Login failed due to an error.");
        }
    }

    @FXML
    private void onForgot(ActionEvent e) {
        try {
            Parent resetRoot = FXMLLoader.load(getClass().getResource("reset_password.fxml"));
            ((Node)e.getSource()).getScene().setRoot(resetRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open reset password page.");
        }
    }

    @FXML
    private void onRegister(ActionEvent e) {
        try {
            Parent registerRoot = FXMLLoader.load(getClass().getResource("register.fxml"));
            ((Node)e.getSource()).getScene().setRoot(registerRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open registration page.");
        }
    }
}
