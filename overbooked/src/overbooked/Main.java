package overbooked;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // System.out.println("FXML Path: " + Main.class.getResource("/login.fxml"));
        System.out.println("FXML Path: " + Main.class.getResource("/overbooked/login.fxml"));

        FXMLLoader fxml = new FXMLLoader(Main.class.getResource("/overbooked/login.fxml"));
        Parent root = fxml.load();
        root.getStyleClass().add("compact");

        Scene scene = new Scene(root, 1024, 640);
        scene.getStylesheets().add(Main.class.getResource("/overbooked/application.css").toExternalForm());

        stage.setTitle("Overbooked");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
         launch(args); }
}



// import javafx.application.Application;
// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.Scene;
// import javafx.scene.control.*;
// import javafx.scene.layout.*;
// import javafx.stage.Stage;

// public class Main extends Application {
//     @Override
//     public void start(Stage stage) {
//         // Root background is handled by CSS (.root in application.css)
//         StackPane root = new StackPane();
//         root.getStyleClass().add("root");

//         // --- Title + subtitle ---
//         Label appTitle = new Label("Overbooked");
//         appTitle.getStyleClass().add("title");

//         Label subtitle = new Label("Welcome Back!");
//         subtitle.getStyleClass().add("subtitle");

//         // --- Inputs ---
//         TextField username = new TextField();
//         username.setPromptText("Username");
//         username.getStyleClass().add("input");

//         PasswordField password = new PasswordField();
//         password.setPromptText("Password");
//         password.getStyleClass().addAll("input", "password");

//         // --- Links row ---
//         Hyperlink newUser = new Hyperlink("New User?");
//         Hyperlink forgot = new Hyperlink("Forgot Password");
//         newUser.getStyleClass().add("muted-link");
//         forgot.getStyleClass().add("muted-link");

//         HBox links = new HBox(newUser, new Label("  |  "), forgot);
//         links.setAlignment(Pos.CENTER);

//         // Stack it all in a VBox
//         VBox card = new VBox(18, appTitle, subtitle, username, password, links);
//         card.setAlignment(Pos.TOP_CENTER);
//         card.setPadding(new Insets(50, 24, 24, 24));
//         card.setMaxWidth(900); // keeps it centered and tidy on wide screens

//         root.getChildren().add(card);

//         Scene scene = new Scene(root, 1280, 720);

//         // Load CSS
//         scene.getStylesheets().add(
//             Main.class.getResource("resources/application.css").toExternalForm()
//         );

//         stage.setTitle("Overbooked");
//         stage.setScene(scene);
//         stage.show();
//     }

