package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Button;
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

    @FXML private Button purpleThemeBtn;
    @FXML private Button pinkThemeBtn;
    @FXML private Button greenThemeBtn;
    @FXML private Button blueThemeBtn;

    private AppController app;

    public void init(AppController app, Theme current) {
        this.app = app;

        bgPicker.setValue(current.bg);
        toolbarPicker.setValue(current.toolbar);
        textPicker.setValue(current.text);

        boolean match = (current.rows == null) || current.rows.equals(current.bg);
        rowsMatch.setSelected(match);
        rowsPicker.setDisable(match);
        rowsPicker.setValue(match ? current.bg : current.rows);

        rowsMatch.selectedProperty().addListener((obs, was, isMatch) -> {
            rowsPicker.setDisable(isMatch);
            if (isMatch) rowsPicker.setValue(bgPicker.getValue());
        });

        applyLabelColor(current.text);

        textPicker.valueProperty().addListener((obs, oldC, newC) -> applyLabelColor(newC));

        setupThemeButtons();
    }

    private void applyLabelColor(Color c) {
        if (root == null) return;
        for (Node n : root.lookupAll(".label")) {
            if (n instanceof Label) {
                ((Label) n).setTextFill(c);
            }
        }
    }

    @FXML
    private void onSave(ActionEvent e) {
        Color bg = bgPicker.getValue();
        Color toolbar = toolbarPicker.getValue();
        Color txt = textPicker.getValue();
        Color rows = rowsMatch.isSelected() ? bg : rowsPicker.getValue();

        Theme t = new Theme(bg, toolbar, txt, rows);

        app.applyUserTheme(t);
        app.closeSettings();
    }

    @FXML
    private void onCancel(ActionEvent e) {
        app.closeSettings();
    }

    private void setupThemeButtons() {

        purpleThemeBtn.setOnAction(e -> applyPredefinedTheme(Theme.DEFAULT));

        pinkThemeBtn.setOnAction(e -> applyPredefinedTheme(Theme.PINK));

        greenThemeBtn.setOnAction(e -> applyPredefinedTheme(Theme.GREEN));

        blueThemeBtn.setOnAction(e -> applyPredefinedTheme(Theme.BLUE));
    }

    private void applyPredefinedTheme(Theme t) {
        bgPicker.setValue(t.bg);
        toolbarPicker.setValue(t.toolbar);
        textPicker.setValue(t.text);

        if (t.rows == null || t.rows.equals(t.bg)) {
            rowsMatch.setSelected(true);
            rowsPicker.setDisable(true);
            rowsPicker.setValue(t.bg);
        } else {
            rowsMatch.setSelected(false);
            rowsPicker.setDisable(false);
            rowsPicker.setValue(t.rows);
        }

        applyLabelColor(t.text);
    }
}
