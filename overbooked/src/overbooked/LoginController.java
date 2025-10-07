package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label message;

    @FXML
    private void onLogin(ActionEvent e) {
        String u = usernameField.getText();
        String p = passwordField.getText();

        // TODO: replace with your real auth logic
        boolean ok = (u != null && !u.isBlank() && p != null && !p.isBlank());

        if (ok) {
            try {
                Parent appRoot = FXMLLoader.load(getClass().getResource("/appShell.fxml"));
                ((Node)e.getSource()).getScene().setRoot(appRoot);
                // Option A: reuse the current Scene and just swap the root:
                Scene scene = ((Node)e.getSource()).getScene();
                scene.setRoot(appRoot);

                // Option B: make a new Scene (if you prefer):
                // Stage stage = (Stage)((Node)e.getSource()).getScene().getWindow();
                // Scene scene = new Scene(appRoot, 1024, 640);
                // scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());
                // stage.setScene(scene);

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText("Failed to open app.");
            }
        } else {
            message.setText("Invalid username or password.");
        }
    }

    @FXML
    private void onRegister(ActionEvent e) {
        message.setText("Registration not implemented yet.");
    }

    @FXML
    private void onForgot(ActionEvent e) {
        message.setText("Password reset not implemented yet.");
    }
}
