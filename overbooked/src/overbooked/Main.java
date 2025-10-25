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
    // Try a short list of candidate resource paths (preserve compatibility).
    String[] candidates = new String[] {
        "/overbooked/resources/login.fxml", // preserved-package layout
        "/resources/login.fxml",            // your current build output location
        "/login.fxml"                       // classpath root fallback
    };

    URL fxml = null;
    for (String c : candidates) {
        fxml = Main.class.getResource(c);
        System.out.println("Tried resource: " + c + " -> " + fxml);
        if (fxml != null) break;
    }

    if (fxml == null) throw new IllegalStateException("login.fxml not found on classpath (tried several locations)");

    Parent root = FXMLLoader.load(fxml);

    Scene scene = new Scene(root, 1024, 640);

    // Try CSS in a few locations as well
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
        // Called when application exits — shutdown background scheduler cleanly
        TaskManager tm = AppContext.getTaskManager();
        if (tm != null) {
            System.out.println("Shutting down TaskManager...");
            tm.shutdown();
        }
        super.stop();
    }

    public static void main(String[] args) { launch(args); }
}
