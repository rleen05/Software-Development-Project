package overbooked;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Factory for small chips showing time, title, and category. */
public class UIChips {
    public static VBox weekItem(String time, String title, String category) {
        Label timeLbl  = new Label(time == null ? "" : time);
        timeLbl.getStyleClass().add("week-item-time");

        Label titleLbl = new Label(title == null ? "" : title);
        titleLbl.getStyleClass().add("week-item-title");

        Label catLbl   = new Label(category == null ? "" : category);
        catLbl.getStyleClass().add("week-item-cat");

        VBox box = new VBox(2, timeLbl, titleLbl, catLbl);
        box.getStyleClass().add("week-item");
        return box;
    }

    public static VBox dayItem(String time, String title, String category) {
        // Reuse same styling
        return weekItem(time, title, category);
    }
}

