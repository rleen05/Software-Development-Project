package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.nio.file.Path;
import java.nio.file.Paths;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    @FXML
    private void onRegister(ActionEvent e) {
        String u = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String p = passwordField.getText() == null ? "" : passwordField.getText();
        String r = reenterField.getText() == null ? "" : reenterField.getText();

        if (u.isEmpty() || p.isEmpty() || r.isEmpty()) {
            message.setText("All fields are required.");
            return;
        }
        if (!p.equals(r)) {
            message.setText("Passwords do not match.");
            return;
        }

        try {
            Path dataDir = Paths.get("overbooked", "data");   // match LoginController
            System.out.println("Register using data dir = " + dataDir.toAbsolutePath());
            UserStore store = new UserStore(dataDir);

            store.create(u, p);

            // go back to login
            Parent loginRoot = FXMLLoader.load(Main.class.getResource("/login.fxml"));
            ((Node) e.getSource()).getScene().setRoot(loginRoot);

        } catch (IllegalStateException ex) {
            // username already exists from UserStore.create
            message.setText("Username already exists.");
        } catch (IllegalArgumentException ex) {
            // empty username or password guard from UserStore.create
            message.setText(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Registration failed.");
        }
    }

    @FXML
    private void onBack(ActionEvent e) {
        try {
            Parent loginRoot = FXMLLoader.load(Main.class.getResource("/login.fxml"));
            ((Node) e.getSource()).getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open login page.");
        }
    }
}
