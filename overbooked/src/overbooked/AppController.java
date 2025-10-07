package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.control.MenuButton;
import javafx.event.ActionEvent;
import javafx.scene.Parent;

public class AppController {

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;

    @FXML
    public void initialize() {
        // Default: show Month view on load
        showMonth(null);
    }

    @FXML
    private void showDay(ActionEvent e)   { loadCenter("/views/day.fxml"); }

    @FXML
    private void showWeek(ActionEvent e)  { loadCenter("/views/week.fxml"); }

    @FXML
    private void showMonth(ActionEvent e) { loadCenter("/views/month.fxml"); }

    @FXML
    private void showJournal(ActionEvent e) { loadCenter("/views/journal.fxml"); }

    private void loadCenter(String fxmlPath) {
        try {
            Node view = FXMLLoader.load(getClass().getResource(fxmlPath));
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

@FXML
private void logout(ActionEvent e) {
    try {
        Parent loginRoot = FXMLLoader.load(getClass().getResource("/login.fxml")); // Parent, not Node
        content.getScene().setRoot(loginRoot);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
}
