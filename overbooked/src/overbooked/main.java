package overbooked;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class main {
    public static void main(String[] args) {
        System.out.println("✅ Overbooked app is running!");

        // Sample event data (will be replaced later with real classes)
        String eventTitle = "CS3710 Lecture";
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10);
        LocalDateTime end = start.plusHours(1);

        // Sample task
        String taskTitle = "Finish Lab 1";
        LocalDate dueDate = LocalDate.now().plusDays(2);

        // Sample journal entry
        int mood = 4; // 1 = bad, 5 = great
        String note = "Stayed focused today.";

        // Demo output
        System.out.println("\n=== Sample Data ===");
        System.out.println("Event: " + eventTitle + " (" + start + " → " + end + ")");
        System.out.println("Task:  " + taskTitle + " (due " + dueDate + ")");
        System.out.println("Journal: mood=" + mood + " | note=" + note);
    }
}
