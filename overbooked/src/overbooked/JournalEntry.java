package overbooked;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;


public class JournalEntry {
    private  UUID id = UUID.randomUUID(); //unique identifier for each journal entry
    private LocalDate date; //Date the entry was made
    private int mood; // 1–5
    private String note; //description or note from the user

    private static final DateTimeFormatter DISPLAY_FMT =
        DateTimeFormatter.ofPattern("MMMM d, yyyy");


    //Contructor used for creating new journal entry/makes new id
    public JournalEntry(LocalDate date, int mood, String note){
        this(UUID.randomUUID(), date, mood, note);
    }

    //Constructor used when loading entery from storage(CSV)
    //Accept exisitng UUID to preserve identity across sessions
    public JournalEntry(UUID id,LocalDate date, int mood, String note) {
        this.id = id;
        this.date = date;
        this.mood = mood;
        this.note = note;
    }

    //Getter methods- read-only to private fields
    public UUID getId() {
         return id;
    }
    public LocalDate getDate(){
        return date;
    }
    public int getMood(){
        return mood;
    }
    public String getNote(){
        return note;
    }



    //Returns a short string representation of the journal entry
   @Override
    public String toString() {
        String dateStr = date != null ? date.format(DISPLAY_FMT) : "";
        return String.format("%s | mood=%d | %s",
            dateStr,
            mood,
            note);
        }

}
