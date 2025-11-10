package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;

public class JournalController {

    @FXML private DatePicker datePicker;
    @FXML private TextField moodField;
    @FXML private TextArea noteArea;
    @FXML private javafx.scene.control.ListView<JournalEntry> journalList;
    @FXML private Label message;
    @FXML private Button addButton;  // NEW: dynamic Add/Update button
    
    @FXML private Pane journalRoot;   // matches fx:id on BorderPane
    @FXML private VBox journalBody;   // optional, for inner area styling
    @FXML private Label newEntryTitle;
   


    private final ObservableList<JournalEntry> entries = FXCollections.observableArrayList();
    private JournalStore journalStore;
    private JournalEntry editingEntry = null;

    private UserStore userStore;
    private Color lastText = Color.WHITE;

    public void setUserStore(UserStore store) {
        this.userStore = store;
    }

    public void init(String username) {
        this.journalStore = new JournalStore(username);
        entries.setAll(journalStore.getAll()); // sorted by date
    }

    @FXML
    public void initialize() {
        journalList.setItems(entries);
        datePicker.setValue(LocalDate.now());

        journalList.setOnMouseClicked((MouseEvent e) -> {
            JournalEntry selected = journalList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                editingEntry = selected;
                loadEntryForEditing(selected);
                addButton.setText("Update"); // Show Update when editing
                message.setText("Editing selected entry");
            }
        });
    }

    @FXML
    private void onAdd() {
        LocalDate date = datePicker.getValue();
        String moodText = moodField.getText();
        String note = noteArea.getText();

        if (date == null || note == null || note.trim().isEmpty()) {
            message.setText("Pick a date and write a note.");
            return;
        }

        int mood;
        try {
            mood = Integer.parseInt(moodText.trim());
        } catch (NumberFormatException e) {
            message.setText("Mood must be a number.");
            return;
        }

        if (editingEntry != null) {
            // Update mode: remove old entry
            journalStore.delete(editingEntry.getId());
        }

        JournalEntry newEntry = new JournalEntry(date, mood, note.trim());
        journalStore.add(newEntry);

        entries.setAll(journalStore.getAll()); // refresh list
        clearFields();
        editingEntry = null;
        addButton.setText("Add"); // reset to Add
        message.setText("Entry saved!");
    }

    @FXML
    private void onDelete() {
        JournalEntry selected = journalList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            message.setText("Select an entry to delete!");
            return;
        }

        journalStore.delete(selected.getId());
        entries.setAll(journalStore.getAll());
        clearFields();
        editingEntry = null;
        addButton.setText("Add"); // reset to Add
        message.setText("Entry deleted!");
    }

    private void loadEntryForEditing(JournalEntry entry) {
        datePicker.setValue(entry.getDate());
        moodField.setText(String.valueOf(entry.getMood()));
        noteArea.setText(entry.getNote());
    }

    private void clearFields() {
        datePicker.setValue(LocalDate.now());
        moodField.clear();
        noteArea.clear();
        editingEntry = null;
        addButton.setText("Add");
    }

    
      public void applyTheme(Theme t) {
            if (journalRoot == null) return;

            String bg   = toHex(t.bg);
            String tb   = toHex(t.toolbar);
            String txt  = toHex(t.text);
            String rows = (t.rows == null) ? bg : toHex(t.rows);   // if “match background” is on, use bg

         // Shell around the card (keep your app gradient or switch to bg only)
            journalRoot.setStyle(
             "-fx-background-color: linear-gradient(to bottom right, " + bg + " 0%, " + tb + " 100%);"
                + "-fx-background-radius: 16;"
            );

            // The inner “card” uses the rows color now (this removes the hard-coded purple feel)
            if (journalBody != null) {
                journalBody.setStyle(
                    "-fx-background-color: " + rows + ";"
                + "-fx-background-radius: 14;"
                + "-fx-padding: 20;"
                );
            }

    // Labels and inputs text color
    if (newEntryTitle != null) newEntryTitle.setStyle("-fx-text-fill: " + txt + ";");
    if (message != null)       message.setStyle("-fx-text-fill: " + txt + ";");
    if (datePicker != null)    datePicker.setStyle("-fx-text-fill: " + txt + ";");
    if (moodField != null)     moodField.setStyle("-fx-text-fill: " + txt + ";");
    if (noteArea != null)      noteArea.setStyle("-fx-text-fill: " + txt + ";");

    // ListView background and striping to match “rows”
    if (journalList != null) {
        journalList.setStyle(
            "-fx-control-inner-background: " + rows + ";"
          + "-fx-control-inner-background-alt: " + rows + ";"
          + "-fx-background-insets: 0;"
        );

        //ensure text stays readable
        journalList.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(JournalEntry it, boolean empty) {
                super.updateItem(it, empty);
                if (empty || it == null) { setText(null); }
                else { setText(it.toString()); }
                setStyle("-fx-background-color: " + rows + ";");
                setTextFill(t.text);
            }
        });
    }
}


         private static String toHex(javafx.scene.paint.Color c) {
            int r = (int)Math.round(c.getRed() * 255);
            int g = (int)Math.round(c.getGreen() * 255);
            int b = (int)Math.round(c.getBlue() * 255);
            return String.format("#%02X%02X%02X", r, g, b);
        }
}
