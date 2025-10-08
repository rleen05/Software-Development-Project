package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.nio.file.Paths;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    @FXML
    private void onRegister(ActionEvent e) {
        String u = usernameField.getText();
        String p = passwordField.getText();
        String r = reenterField.getText();

        if (u == null || u.isBlank() || p == null || p.isBlank() || r == null || r.isBlank()) {
            message.setText("All fields are required.");
            return;
        }

        if (!p.equals(r)) {
            message.setText("Passwords do not match.");
            return;
        }

        try {
            UserStore store = new UserStore(Paths.get("data")); // adjust path
            store.create(u, p);
            message.setText("Registration successful!");
        } catch (IllegalStateException ex) {
            message.setText("Username already exists.");
        } catch (Exception ex) {
             ex.printStackTrace();
            message.setText("Registration failed.");
        }
    }

    @FXML
    private void onBack(ActionEvent e) {
        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("login.fxml"));
            ((Node)e.getSource()).getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open login page.");
        }
    }
}

