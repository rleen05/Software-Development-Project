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
        URL fxml = Main.class.getResource("/login.fxml");
        System.out.println("login url = " + fxml);
        if (fxml == null) throw new IllegalStateException("login.fxml not found on classpath");

        Parent root = FXMLLoader.load(fxml);

        Scene scene = new Scene(root, 1024, 640);

        URL css = Main.class.getResource("/application.css");
        System.out.println("css url = " + css);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Overbooked");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
