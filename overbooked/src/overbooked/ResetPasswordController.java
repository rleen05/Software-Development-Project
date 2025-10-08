package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import java.nio.file.Paths;

public class ResetPasswordController {

    @FXML private TextField usernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    @FXML
    private void onReset(ActionEvent e) {
        String u = usernameField.getText();
        String p = newPasswordField.getText();
        String r = reenterField.getText();

        if (u.isBlank() || p.isBlank() || r.isBlank()) {
            message.setText("All fields are required.");
            return;
        }

        if (!p.equals(r)) {
            message.setText("Passwords do not match.");
            return;
        }

        try {
            UserStore store = new UserStore(Paths.get("data"));
            User user = store.find(u);

            if (user == null) {
                message.setText("User not found.");
                return;
            }

            // Hash new password and update
            String hashed = PasswordUtil.hashPassword(p);
            store.updatePassword(u, hashed);

            message.setText("Password reset successful!");
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Error resetting password.");
        }
    }

    @FXML
    private void onBack(ActionEvent e) {
        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("login.fxml"));
            ((Node)e.getSource()).getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to return to login page.");
        }
    }
}
