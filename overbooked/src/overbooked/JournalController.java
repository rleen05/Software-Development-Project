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
    @FXML private ListView<JournalEntry> journalList;
    @FXML private Label message;
    @FXML private Button addButton;  // NEW: dynamic Add/Update button

    private final ObservableList<JournalEntry> entries = FXCollections.observableArrayList();
    private JournalStore journalStore;
    private JournalEntry editingEntry = null;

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

        int mood = 0;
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
}
