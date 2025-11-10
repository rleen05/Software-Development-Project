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
        // single shared app controller that owns the single UserStore
        AppController app = new AppController();

        // try several candidate locations for login.fxml
        String[] fxmlCandidates = new String[] {
                "/overbooked/resources/login.fxml",
                "/resources/login.fxml",
                "/login.fxml"
        };

        URL fxml = null;
        for (String c : fxmlCandidates) {
            fxml = Main.class.getResource(c);
            System.out.println("Tried resource: " + c + " -> " + fxml);
            if (fxml != null) break;
        }
        if (fxml == null) {
            throw new IllegalStateException("login.fxml not found on classpath");
        }

        FXMLLoader loader = new FXMLLoader(fxml);
        Parent root = loader.load();

        // give LoginController the shared app and store
        LoginController lc = loader.getController();
        lc.setAppController(app);
        lc.setUserStore(app.getUserStore());

        Scene scene = new Scene(root, 1024, 640);

        // try several candidate locations for application.css
        String[] cssCandidates = new String[] {
                "/application.css",
                "/resources/application.css",
                "/overbooked/resources/application.css"
        };
        URL css = null;
        for (String c : cssCandidates) {
            css = Main.class.getResource(c);
            if (css != null) {
                System.out.println("Found stylesheet: " + c + " -> " + css);
                scene.getStylesheets().add(css.toExternalForm());
                break;
            }
        }

        stage.setTitle("Overbooked");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        // clean shutdown for background services if present
        TaskManager tm = AppContext.getTaskManager();
        if (tm != null) {
            System.out.println("Shutting down TaskManager...");
            tm.shutdown();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
