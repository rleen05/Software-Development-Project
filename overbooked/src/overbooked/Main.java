package overbooked;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
         // one shared app controller that owns the single UserStore
        AppController app = new AppController();

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/login.fxml"));
        Parent root = loader.load();

        // give LoginController the shared app and store
        LoginController lc = loader.getController();
        lc.setAppController(app);
        lc.setUserStore(app.getUserStore());

        Scene scene = new Scene(root, 1024, 768); // Increased height a bit

        // Load the merged application.css
        URL css = Main.class.getResource("/resources/application.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Warning: /resources/application.css not found.");
        }

        stage.setTitle("Overbooked");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}