package overbooked;

import javafx.scene.paint.Color;

public class Theme {

    public final Color bg;
    public final Color toolbar;
    public final Color text;
    public final Color rows;   // null means use bg for rows

    public Theme(Color bg, Color toolbar, Color text) {
        this(bg, toolbar, text, null);
    }

    public Theme(Color bg, Color toolbar, Color text, Color rows) {
        this.bg = bg;
        this.toolbar = toolbar;
        this.text = text;
        this.rows = rows;
    }

    // default purple theme (what you started with)
    public static final Theme DEFAULT = new Theme(
        Color.web("#1b1033"),
        Color.web("#2a1b4d"),
        Color.web("#ffffff"),
        null
    );

    // pink theme
    public static final Theme PINK = new Theme(
        Color.web("#e3789e"),   // background
        Color.web("#e3789e"),   // toolbar
        Color.web("#f2f2f2"),   // text
        Color.web("#e699b3")    // rows
    );

    // green theme
    public static final Theme GREEN = new Theme(
        Color.web("#4b5a44"),   // background
        Color.web("#4b5a44"),   // toolbar
        Color.web("#f2f2f2"),   // text
        Color.web("#64755c")    // rows
    );

    // blue theme
    public static final Theme BLUE = new Theme(
        Color.web("#174978"),   // background
        Color.web("#174978"),   // toolbar
        Color.web("#f2f2f2"),   // text
        Color.web("#2f5f8a")    // rows
    );
}
