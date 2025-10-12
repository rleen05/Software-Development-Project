package overbooked;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.MenuButton;
import javafx.event.ActionEvent;
import javafx.scene.control.Label; 

public class AppController {

    @FXML private StackPane content;
    @FXML private MenuButton hamburger;
    @FXML private Label titleLabel;

    private String username;

    public void init(String username) {
        this.username = username;
    }

    private void setTitle(String s) {
    if (titleLabel != null) titleLabel.setText(s);
}

    @FXML
    public void initialize() {
        // Load default view
        setTitle("Monthly Calendar"); 
        loadCenter("/views/month.fxml");
    }

    @FXML
    private void showDay(ActionEvent e)   { 
        setTitle("Daily Calendar");
        loadCenter("/views/day.fxml"); }

    @FXML
    private void showWeek(ActionEvent e)  { 
        setTitle("Weekly Calendar"); 
        loadCenter("/views/week.fxml"); }

    @FXML
    private void showMonth(ActionEvent e) { 
        setTitle("Monthly Calendar");
        loadCenter("/views/month.fxml"); }

    @FXML
    private void showJournal(ActionEvent e) {
        setTitle("My Journal");
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/Journal.fxml"));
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
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
            Node view = loader.load();
            content.getChildren().setAll(view);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void logout(ActionEvent e) {
        try {
            Parent loginRoot = FXMLLoader.load(Main.class.getResource("/login.fxml"));
            content.getScene().setRoot(loginRoot);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
