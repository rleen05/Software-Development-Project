package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class SettingsController {
    @FXML private VBox root;
    @FXML private ColorPicker bgPicker;
    @FXML private ColorPicker toolbarPicker;
    @FXML private ColorPicker textPicker;
    @FXML private ColorPicker rowsPicker;
    @FXML private CheckBox rowsMatch;

    private AppController app;

    public void init(AppController app, Theme current) {
        this.app = app;

        // base pickers
        bgPicker.setValue(current.bg);
        toolbarPicker.setValue(current.toolbar);
        textPicker.setValue(current.text);

        // rows color: null means "same as background"
        boolean match = (current.rows == null) || current.rows.equals(current.bg);
        rowsMatch.setSelected(match);
        rowsPicker.setDisable(match);
        rowsPicker.setValue(match ? current.bg : current.rows);

        rowsMatch.selectedProperty().addListener((obs, was, isMatch) -> {
            rowsPicker.setDisable(isMatch);
            if (isMatch) rowsPicker.setValue(bgPicker.getValue()); // mirror bg while disabled
        });

        // keep labels readable when user changes text color
         applyLabelColor(current.text);
        textPicker.valueProperty().addListener((obs, oldC, newC) -> applyLabelColor(newC));

      
    }

    private void applyLabelColor(Color c) {
        if (root == null) return;
        for (Node n : root.lookupAll(".label")) {
            if (n instanceof Label) ((Label) n).setTextFill(c);
        }
    }

    @FXML
    private void onSave(ActionEvent e) {
        Color bg = bgPicker.getValue();
        Color tb = toolbarPicker.getValue();
        Color txt = textPicker.getValue();
        Color rows = rowsMatch.isSelected() ? bg : rowsPicker.getValue();

        app.applyUserTheme(new Theme(bg, tb, txt, rows));
        app.closeSettings();
    }

    @FXML
    private void onCancel(ActionEvent e) {
        app.closeSettings();
    }
}
