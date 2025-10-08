package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;

public class JournalController {

    @FXML private DatePicker datePicker;
    @FXML private TextField moodField;
    @FXML private TextArea noteArea;
    @FXML private ListView<String> journalList;
    @FXML private Label message;

    private ObservableList<String> entries = FXCollections.observableArrayList();
    private int editingIndex = -1; // -1 means not editing

    private String username; // optional if you pass it from AppController

    public void init(String username) {
        this.username = username;
    }

    @FXML
    public void initialize() {
        journalList.setItems(entries);

        // Allow clicking an item to load it for editing
        journalList.setOnMouseClicked((MouseEvent e) -> {
            String selected = journalList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                editingIndex = journalList.getSelectionModel().getSelectedIndex();
                loadEntryForEditing(selected);
                message.setText("Editing entry " + (editingIndex + 1));
            }
        });
    }

    @FXML
    private void onAdd() {
        LocalDate date = datePicker.getValue();
        String mood = moodField.getText();
        String note = noteArea.getText();

        if (date == null || mood.isEmpty() || note.isEmpty()) {
            message.setText("Please fill in all fields!");
            return;
        }

        String entry = date + " | Mood: " + mood + "\n" + note;

        if (editingIndex >= 0) {
            // Update existing entry
            entries.set(editingIndex, entry);
            message.setText("Entry updated!");
            editingIndex = -1;
        } else {
            // Add new entry
            entries.add(entry);
            message.setText("Entry added!");
        }

        clearFields();
    }

    @FXML
    private void onDelete() {
        int selectedIndex = journalList.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            entries.remove(selectedIndex);
            message.setText("Entry deleted!");
            clearFields();
        } else {
            message.setText("Select an entry to delete!");
        }
    }

    private void loadEntryForEditing(String entry) {
        // Simple parsing (split by first line and rest)
        String[] parts = entry.split("\n", 2);
        if (parts.length == 2) {
            // First line like: 2025-10-07 | Mood: 4
            String firstLine = parts[0];
            String note = parts[1];

            try {
                String[] firstParts = firstLine.split("\\| Mood: ");
                LocalDate date = LocalDate.parse(firstParts[0].trim());
                String mood = firstParts[1].trim();

                datePicker.setValue(date);
                moodField.setText(mood);
                noteArea.setText(note);
            } catch (Exception ex) {
                message.setText("Error parsing entry for editing.");
            }
        }
    }

    private void clearFields() {
        datePicker.setValue(null);
        moodField.clear();
        noteArea.clear();
    }
}
