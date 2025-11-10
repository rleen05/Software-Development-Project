package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    // injected from LoginController
    private AppController appController;
    private UserStore userStore;

    public void setAppController(AppController app) { this.appController = app; }
    public void setUserStore(UserStore store) { this.userStore = store; }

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
            userStore.create(u, p);

            // return to login and keep using the same app and store
            FXMLLoader fx = new FXMLLoader(Main.class.getResource("/login.fxml"));
            Parent loginRoot = fx.load();
            LoginController lc = fx.getController();
            lc.setAppController(appController);
            lc.setUserStore(userStore);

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
