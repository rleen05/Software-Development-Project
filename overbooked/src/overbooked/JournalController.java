package overbooked;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.util.Duration;
import javafx.geometry.Pos;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class JournalController {

    /* FXML */
    @FXML private DatePicker datePicker;
    @FXML private TextField moodField;
    @FXML private TextArea noteArea;
    @FXML private ListView<JournalEntry> journalList;
    @FXML private Button addButton;
    @FXML private Label moodRingLabel;
    @FXML private Label message;
    @FXML private Label newEntryTitle;
    @FXML private StackPane moodRing;
    @FXML private HBox moodHistoryBox;
    @FXML private Pane journalRoot;
    @FXML private VBox journalBody;

    /* Mood Ring */
    private Circle ringOuter;
    private Arc moodArc;
    private Circle ringInner;
    private Circle sparkleA;
    private Circle sparkleB;
    private Timeline glowTimeline;

    /* Data */
    private final ObservableList<JournalEntry> entries = FXCollections.observableArrayList();
    private JournalStore journalStore;
    private JournalEntry editingEntry;
    private UserStore userStore;

    public void setUserStore(UserStore store) {
        this.userStore = store;
    }

    public void init(String username) {
        this.journalStore = new JournalStore(username);
        entries.setAll(journalStore.getAll());
    }

    @FXML
    public void initialize() {
        journalList.setItems(entries);
        datePicker.setValue(LocalDate.now());

        journalList.setOnMouseClicked(e -> {
            JournalEntry selected = journalList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                editingEntry = selected;
                loadEntryForEditing(selected);
                addButton.setText("Update");
                message.setText("Editing selected entry");
            }
        });

        buildMoodRing();
        buildSparkles();
        buildMoodHistoryPlaceholders();
        updateMoodRingAnimated();
    }

    /* Add / Delete */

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

        if (editingEntry != null) journalStore.delete(editingEntry.getId());

        JournalEntry newEntry = new JournalEntry(date, mood, note.trim());
        journalStore.add(newEntry);

        entries.setAll(journalStore.getAll());
        clearFields();

        message.setText("Entry saved!");
        updateMoodRingAnimated();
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

        message.setText("Entry deleted!");
        updateMoodRingAnimated();
    }

    private void loadEntryForEditing(JournalEntry entry) {
        datePicker.setValue(entry.getDate());
        moodField.setText(String.valueOf(entry.getMood()));
        noteArea.setText(entry.getNote());
    }

    private void clearFields() {
        editingEntry = null;
        addButton.setText("Add");
        datePicker.setValue(LocalDate.now());
        moodField.clear();
        noteArea.clear();
    }

    /* Mood Ring */

    private void buildMoodRing() {
        double size = 150;

        ringOuter = new Circle(size / 2);
        ringOuter.setFill(Color.web("#fff7fb"));
        ringOuter.setStroke(Color.web("#e6d7e8"));
        ringOuter.setStrokeWidth(1.5);

        moodArc = new Arc(size / 2, size / 2, size / 2, size / 2, 90, 0);
        moodArc.setType(ArcType.ROUND);
        moodArc.setFill(Color.LIGHTGRAY);

        ringInner = new Circle(size / 2 - 28);
        ringInner.setFill(Color.WHITE);

        moodRing.setAlignment(Pos.CENTER);
        moodRing.getChildren().setAll(ringOuter, moodArc, ringInner);
    }

    /* Sparkles */

    private void buildSparkles() {
        sparkleA = new Circle(4, Color.web("#FFF59D"));
        sparkleB = new Circle(3.5, Color.web("#FFA8D1"));

        sparkleA.setTranslateX(52);
        sparkleA.setTranslateY(-42);
        sparkleB.setTranslateX(-56);
        sparkleB.setTranslateY(40);

        moodRing.getChildren().addAll(sparkleA, sparkleB);

        rotate(sparkleA, 4.5, true);
        rotate(sparkleB, 6, false);
        fade(sparkleA, 0.6, 1.0, 1.8);
        fade(sparkleB, 0.5, 1.0, 2.2);
    }

    private void rotate(Circle c, double seconds, boolean clockwise) {
        RotateTransition rt = new RotateTransition(Duration.seconds(seconds), c);
        rt.setByAngle(clockwise ? 360 : -360);
        rt.setCycleCount(Animation.INDEFINITE);
        rt.setInterpolator(Interpolator.LINEAR);
        rt.play();
    }

    private void fade(Circle c, double from, double to, double seconds) {
        FadeTransition ft = new FadeTransition(Duration.seconds(seconds), c);
        ft.setFromValue(from);
        ft.setToValue(to);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.setAutoReverse(true);
        ft.play();
    }

    /* Mood History */

    private void buildMoodHistoryPlaceholders() {
        moodHistoryBox.getChildren().clear();

        for (int i = 0; i < 8; i++) {
            Region bar = new Region();
            bar.setPrefWidth(12);
            bar.setPrefHeight(8);
            bar.setStyle("-fx-background-color: #e6e6e6; -fx-background-radius: 6;");
            moodHistoryBox.getChildren().add(bar);
        }
    }

    private void updateMoodHistory(List<Integer> moods) {
        int maxBars = moodHistoryBox.getChildren().size();
        List<Integer> last = moods.stream()
                .skip(Math.max(0, moods.size() - maxBars))
                .collect(Collectors.toList());

        for (int i = 0; i < maxBars; i++) {
            Region bar = (Region) moodHistoryBox.getChildren().get(i);

            if (i < last.size()) {
                int mood = last.get(i);
                double height = 12 + (mood - 1) * 12;
                Color color = moodToColor(mood);

                bar.setPrefHeight(height);
                bar.setStyle("-fx-background-color: " + toHex(color) + "; -fx-background-radius: 6;");

                ScaleTransition st = new ScaleTransition(Duration.seconds(0.45), bar);
                st.setFromY(0.2);
                st.setToY(1.0);
                st.play();
            } else {
                bar.setPrefHeight(8);
                bar.setStyle("-fx-background-color: #e6e6e6; -fx-background-radius: 6;");
            }
        }
    }

    /* Mood Ring Animation */

    private void updateMoodRingAnimated() {
        if (entries.isEmpty()) {
            animateArc(0, Color.LIGHTGRAY);
            moodRingLabel.setText("No entries yet 💕");
            updateMoodHistory(List.of());
            return;
        }

        double avg = entries.stream().mapToInt(JournalEntry::getMood).average().orElse(0);
        double pct = (avg - 1) / 4.0;
        double targetLength = -360 * pct;

        Paint gradient = moodGradientForAvg(avg);
        Color primary = moodToColor((int) Math.round(avg));

        String emoji =
                avg >= 4 ? "🥰" :
                avg >= 3 ? "😊" :
                avg >= 2 ? "😐" : "😢";

        moodRingLabel.setText(String.format("Average Mood: %.2f / 5 %s", avg, emoji));

        animateArcWithPaint(targetLength, gradient);
        animateGlow(primary);

        updateMoodHistory(entries.stream().map(JournalEntry::getMood).toList());
    }

    private Paint moodGradientForAvg(double avg) {
        int low = (int) Math.floor(avg);   // lower mood integer
        int high = (int) Math.ceil(avg);   // upper mood integer

        Color c1 = moodToColor(low);
        Color c2 = moodToColor(high);

        return new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, c1),
                new Stop(1, c2)
        );
    }

    private Color moodToColor(int mood) {
        return switch (mood) {
            case 1 -> Color.web("#FF6B6B"); // very low / sad
            case 2 -> Color.web("#FFD93D"); // low / meh
            case 3 -> Color.web("#6BCB77"); // medium / okay
            case 4 -> Color.web("#4D96FF"); // high / happy
            case 5 -> Color.web("#FF6FFF"); // very high / ecstatic
            default -> Color.GRAY;           // unknown
        };
    }

    private LinearGradient gradient(String a, String b) {
        return new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(a)),
                new Stop(1, Color.web(b))
        );
    }

    private void animateArcWithPaint(double targetLength, Paint paint) {
        double start = moodArc.getLength();

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(moodArc.lengthProperty(), start),
                        new KeyValue(moodArc.fillProperty(), moodArc.getFill())
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(moodArc.lengthProperty(), targetLength, Interpolator.EASE_BOTH),
                        new KeyValue(moodArc.fillProperty(), paint, Interpolator.EASE_BOTH)
                )
        );

        tl.play();
    }

    private void animateArc(double targetLength, Color color) {
        double start = moodArc.getLength();

        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(moodArc.lengthProperty(), start),
                        new KeyValue(moodArc.fillProperty(), moodArc.getFill())
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(moodArc.lengthProperty(), targetLength, Interpolator.EASE_BOTH),
                        new KeyValue(moodArc.fillProperty(), color, Interpolator.EASE_BOTH)
                )
        );

        tl.play();
    }

    private void animateGlow(Color primary) {
        DropShadow ds = new DropShadow();
        ds.setColor(primary.deriveColor(0, 1, 1, 0.85));
        ringOuter.setEffect(ds);

        if (glowTimeline != null) glowTimeline.stop();

        glowTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(ds.radiusProperty(), 0)),
                new KeyFrame(Duration.seconds(0.6), new KeyValue(ds.radiusProperty(), 18)),
                new KeyFrame(Duration.seconds(1.2), new KeyValue(ds.radiusProperty(), 6))
        );

        glowTimeline.setCycleCount(2);
        glowTimeline.play();
    }

    /* Theme */

    public void applyTheme(Theme t) {
        if (journalRoot == null) return;

        String bg   = toHex(t.bg);
        String tb   = toHex(t.toolbar);
        String txt  = toHex(t.text);
        String rows = t.rows == null ? bg : toHex(t.rows);

        journalRoot.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + bg + ", " + tb + ");" +
                "-fx-background-radius: 16;"
        );

        journalBody.setStyle(
                "-fx-background-color: " + rows + ";" +
                "-fx-background-radius: 14;" +
                "-fx-padding: 20;"
        );

        newEntryTitle.setStyle("-fx-text-fill: " + txt + ";");
        message.setStyle("-fx-text-fill: " + txt + ";");
        datePicker.setStyle("-fx-text-fill: " + txt + ";");
        moodField.setStyle("-fx-text-fill: " + txt + ";");
        noteArea.setStyle("-fx-text-fill: " + txt + ";");

        journalList.setStyle(
                "-fx-control-inner-background: " + rows + ";" +
                "-fx-control-inner-background-alt: " + rows + ";" +
                "-fx-background-insets: 0;"
        );

        journalList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(JournalEntry it, boolean empty) {
                super.updateItem(it, empty);
                if (empty || it == null) {
                    setText(null);
                } else {
                    setText(it.toString());
                }
                setStyle("-fx-background-color: " + rows + ";");
                setTextFill(t.text);
            }
        });
    }

    /* Utils */
    private static String toHex(Color c) {
        return String.format(
                "#%02X%02X%02X",
                (int) (c.getRed() * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255)
        );
    }
}
