package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.nio.file.Paths;

import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;


public class ResetPasswordController {

    @FXML private TextField usernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    private AppController appController;
    private UserStore userStore;

    public void setAppController(AppController app) { this.appController = app; }
    public void setUserStore(UserStore store) { this.userStore = store; }

    @FXML
    private void onReset(ActionEvent e) {
        String u = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String p = newPasswordField.getText() == null ? "" : newPasswordField.getText();
        String r = reenterField.getText() == null ? "" : reenterField.getText();

        if (u.isBlank() || p.isBlank() || r.isBlank()) {
            message.setText("All fields are required.");
            return;
        }

        if (!p.equals(r)) {
            message.setText("Passwords do not match.");
            return;
        }

        try {
            userStore.updatePassword(u, p);
                message.setText("Password updated.");
             } catch (IllegalStateException notFound) {
            message.setText("User not found.");
              } catch (RuntimeException ex) {
                 ex.printStackTrace();
                 message.setText("Error resetting password.");
            }
    }


   @FXML
    private void onBack(ActionEvent e) {
        try {
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/login.fxml"));
            Parent loginRoot = fx.load();
            LoginController lc = fx.getController();
            lc.setAppController(appController);
            lc.setUserStore(userStore);
            ((Node) e.getSource()).getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open login page.");
        }
    }
}
