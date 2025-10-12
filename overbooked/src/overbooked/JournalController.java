package overbooked;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

public class JournalController {

    @FXML private DatePicker datePicker;
    @FXML private TextField moodField;
    @FXML private TextArea noteArea;
    @FXML private ListView<String> journalList;
    @FXML private Label message;

    private final ObservableList<String> entries = FXCollections.observableArrayList();
    private int editingIndex = -1;        // -1 means not editing

    private String username;
    private Path userFile;                // overbooked/data/journal/<username>.csv

    /** AppController calls this right after loading the FXML. */
    public void init(String username) {
        this.username = username;

        // prepare storage path
        Path dir = Paths.get("overbooked", "data", "journal");
        try { Files.createDirectories(dir); } catch (IOException ignore) {}
        this.userFile = dir.resolve(username + ".csv");
        System.out.println("Journal file = " + userFile.toAbsolutePath());

        // load previously saved entries
        loadFromDisk();
    }

    @FXML
    public void initialize() {
        journalList.setItems(entries);
        datePicker.setValue(LocalDate.now());

        // click to load for editing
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
        String mood = moodField.getText() == null ? "" : moodField.getText().trim();
        String note = noteArea.getText() == null ? "" : noteArea.getText().trim();

        if (date == null || note.isEmpty()) {
            message.setText("Pick a date and write a note.");
            return;
        }

        String entry = formatEntry(date, mood, note);

        if (editingIndex >= 0) {
            entries.set(editingIndex, entry);
            editingIndex = -1;
            message.setText("Entry updated!");
        } else {
            entries.add(entry);
            message.setText("Entry added!");
        }

        saveToDisk();
        clearFields();
    }

    @FXML
    private void onDelete() {
        int i = journalList.getSelectionModel().getSelectedIndex();
        if (i < 0) { message.setText("Select an entry to delete!"); return; }

        entries.remove(i);
        saveToDisk();
        clearFields();
        message.setText("Entry deleted!");
    }

    /* -------- helpers -------- */

    private void loadEntryForEditing(String entry) {
        String[] parts = entry.split("\n", 2);
        if (parts.length == 2) {
            try {
                String first = parts[0]; // e.g. 2025-10-12 | Mood: 3
                String[] fp = first.split("\\| Mood: ");
                LocalDate date = LocalDate.parse(fp[0].trim());
                String mood = fp.length > 1 ? fp[1].trim() : "";
                datePicker.setValue(date);
                moodField.setText(mood);
                noteArea.setText(parts[1]);
            } catch (Exception ex) {
                message.setText("Error parsing entry for editing.");
            }
        }
    }

    private void clearFields() {
        datePicker.setValue(LocalDate.now());
        moodField.clear();
        noteArea.clear();
    }

    private String formatEntry(LocalDate date, String mood, String note) {
        return date + " | Mood: " + (mood == null ? "" : mood) + "\n" + note;
    }

    /* ----- persistence: one entry per line as "YYYY-MM-DD|mood|note" ----- */

    private void loadFromDisk() {
        entries.clear();
        if (userFile == null || Files.notExists(userFile)) return;
        try (BufferedReader br = Files.newBufferedReader(userFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                // CSV-ish: date|mood|note (note may contain commas, so we use |)
                String[] p = line.split("\\|", 3);
                String date = p.length > 0 ? p[0].trim() : "";
                String mood = p.length > 1 ? p[1].trim() : "";
                String note = p.length > 2 ? p[2] : "";
                // display format matches your editor parser
                entries.add(date + " | Mood: " + mood + "\n" + note);
            }
        } catch (IOException e) {
            e.printStackTrace();
            message.setText("Failed to load journal.");
        }
    }

    private void saveToDisk() {
        if (userFile == null) return;
        try (BufferedWriter bw = Files.newBufferedWriter(userFile, StandardCharsets.UTF_8)) {
            for (String entry : entries) {
                // convert display format back to pipe-delimited single line
                String[] parts = entry.split("\n", 2);
                String first = parts[0];                     // "YYYY-MM-DD | Mood: X"
                String note = parts.length > 1 ? parts[1] : "";
                String[] fp = first.split("\\| Mood: ");
                String date = fp[0].trim();
                String mood = fp.length > 1 ? fp[1].trim() : "";
                // write: date|mood|note
                bw.write(date + "|" + mood + "|" + note.replace("\n", " ").trim());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            message.setText("Failed to save journal.");
        }
    }
}
