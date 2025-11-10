package overbooked;

import javafx.scene.paint.Color;


public class Theme {
    public final Color bg;
    public final Color toolbar;
    public final Color text;
    public final Color rows;   // null means match app background

    public Theme(Color bg, Color toolbar, Color text) {
        this(bg, toolbar, text, null);
    }

    public Theme(Color bg, Color toolbar, Color text, Color rows) {
        this.bg = bg;
        this.toolbar = toolbar;
        this.text = text;
        this.rows = rows; // may be null
    }
}