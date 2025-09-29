package overbooked;

import java.time.LocalDate;
import java.util.UUID;

public class JournalEntry {
    private  UUID id = UUID.randomUUID(); //unique identifier for each journal entry
    private LocalDate date; //Date the entry was made
    private int mood; // 1–5
    private String note; //description or note from the user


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
    public String getNode(){
        return note;
    }



    //Returns a short string representation of the journal entry
    @Override
    public String toString() {
        return String.format("[%s] %s | mood=%d | %s",
                id.toString().substring(0, 8), date, mood, note);
    }
}
