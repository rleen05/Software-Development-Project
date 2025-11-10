package overbooked;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.*;

public class ThemeManager {
    public static void applyTheme(Theme t, BorderPane root, HBox toolbarBox,
                                  Label title, MenuButton hamburger) {
        if (root != null) {
            root.setBackground(new Background(new BackgroundFill(t.bg, CornerRadii.EMPTY, Insets.EMPTY)));
        }
        if (toolbarBox != null) {
            toolbarBox.setBackground(new Background(new BackgroundFill(t.toolbar, CornerRadii.EMPTY, Insets.EMPTY)));
        }
        if (title != null) title.setTextFill(t.text);
        if (hamburger != null) hamburger.setTextFill(t.text);
    }
}
