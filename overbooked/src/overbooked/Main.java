package overbooked;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import javafx.scene.paint.Color;

public class Main extends Application {

    // Global theme for the login pages
    private static Theme globalTheme = new Theme(
        Color.web("#1b1033"),
        Color.web("#2a1b4d"),
        Color.web("#ffffff"),
        null
    );

    @Override
    public void start(Stage stage) throws Exception {
        // Load global theme from file
        loadGlobalTheme();

        // Single shared app controller that owns the single UserStore
        AppController app = new AppController();

        // Try several candidate locations for login.fxml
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

        // Give LoginController the shared app and store
        LoginController lc = loader.getController();
        lc.setAppController(app);
        lc.setUserStore(app.getUserStore());

        Scene scene = new Scene(root, 1024, 640);

        // Apply global theme to login scene background
        applyThemeToScene(scene, globalTheme);

        // Try several candidate locations for application.css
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

    private void applyThemeToScene(Scene scene, Theme theme) {
        if (scene == null || scene.getRoot() == null || theme == null) return;

        String bgHex = toHex(theme.bg);
        String textHex = toHex(theme.text);

        scene.getRoot().setStyle(
            "-fx-background-color: " + bgHex + ";" +
            "-fx-text-fill: " + textHex + ";"
        );
    }

    private void loadGlobalTheme() {
        Path themeFile = Paths.get("overbooked", "data", "global_theme.properties");
        if (!Files.exists(themeFile)) {
            return; // use default
        }

        try {
            Properties props = new Properties();
            props.load(Files.newInputStream(themeFile));

            Color bg = Color.web(props.getProperty("bg", "#1b1033"));
            Color toolbar = Color.web(props.getProperty("toolbar", "#2a1b4d"));
            Color text = Color.web(props.getProperty("text", "#ffffff"));
            String rowsProp = props.getProperty("rows", "auto");
            Color rows = "auto".equalsIgnoreCase(rowsProp) ? null : Color.web(rowsProp);

            globalTheme = new Theme(bg, toolbar, text, rows);
        } catch (Exception e) {
            e.printStackTrace();
            // keep default globalTheme on error
        }
    }

    private void saveGlobalTheme() {
        Path themeFile = Paths.get("overbooked", "data", "global_theme.properties");
        try {
            Files.createDirectories(themeFile.getParent());

            Properties props = new Properties();
            props.setProperty("bg", toHex(globalTheme.bg));
            props.setProperty("toolbar", toHex(globalTheme.toolbar));
            props.setProperty("text", toHex(globalTheme.text));
            props.setProperty("rows", globalTheme.rows == null ? "auto" : toHex(globalTheme.rows));

            props.store(Files.newOutputStream(themeFile), "Global theme for login pages");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String toHex(Color c) {
        int r = (int)Math.round(c.getRed() * 255);
        int g = (int)Math.round(c.getGreen() * 255);
        int b = (int)Math.round(c.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

    @Override
    public void stop() throws Exception {
        // Save global theme
        saveGlobalTheme();

        // Clean shutdown for background services if present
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
