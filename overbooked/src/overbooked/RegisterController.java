package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField reenterField;
    @FXML private Label message;

    // injected from LoginController or Main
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
            // prefer the injected store, fall back to the app controller if available
            UserStore store = this.userStore != null
                    ? this.userStore
                    : (this.appController != null ? this.appController.getUserStore() : null);

            if (store == null) {
                throw new IllegalStateException("UserStore not provided to RegisterController.");
            }

            store.create(u, p);

            // go back to login and keep using the same app and store
            Parent loginRoot = loadLoginAndWire();
            ((Node) e.getSource()).getScene().setRoot(loginRoot);

        } catch (IllegalStateException ex) {
            message.setText("Username already exists.");
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Registration failed.");
        }
    }

    @FXML
    private void onBack(ActionEvent e) {
        try {
            Parent loginRoot = loadLoginAndWire();
            ((Node) e.getSource()).getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
            message.setText("Failed to open login page.");
        }
    }

    /** Load login.fxml from several candidate paths and wire shared dependencies. */
    private Parent loadLoginAndWire() throws Exception {
        String[] candidates = new String[] {
            "/overbooked/resources/login.fxml",
            "/resources/login.fxml",
            "/login.fxml"
        };

        URL fxml = null;
        for (String c : candidates) {
            fxml = Main.class.getResource(c);
            System.out.println("RegisterController tried: " + c + " -> " + fxml);
            if (fxml != null) break;
        }
        if (fxml == null) {
            throw new IllegalStateException("login.fxml not found on classpath.");
        }

        FXMLLoader fx = new FXMLLoader(fxml);
        Parent loginRoot = fx.load();

        LoginController lc = fx.getController();
        if (lc != null) {
            lc.setAppController(this.appController);
            lc.setUserStore(this.userStore != null
                    ? this.userStore
                    : (this.appController != null ? this.appController.getUserStore() : null));
        }
        return loginRoot;
    }
}
