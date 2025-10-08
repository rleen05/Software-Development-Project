package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.MenuButton;
import javafx.event.ActionEvent;

public class AppController {

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    private String username;

    public void init(String username) {
        this.username = username;
    }

    @FXML
    public void initialize() {
        // Load default view
        loadCenter("/views/month.fxml");
    }

    @FXML
    private void showDay(ActionEvent e)   { loadCenter("/views/day.fxml"); }

    @FXML
    private void showWeek(ActionEvent e)  { loadCenter("/views/week.fxml"); }

    @FXML
    private void showMonth(ActionEvent e) { loadCenter("/views/month.fxml"); }

    @FXML
    private void showJournal(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/overbooked/Journal.fxml"));
            Parent journalRoot = loader.load();

            JournalController controller = loader.getController();
            controller.init(username);

            content.getChildren().setAll(journalRoot);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadCenter(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/overbooked" + fxmlPath));
            Node view = loader.load();
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void logout(ActionEvent e) {
        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("/overbooked/login.fxml"));
            content.getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
