package overbooked;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        System.out.println("Overbooked Sprint 1 demo: Caldendar + Events\n");

        //managers
        CalendarManager calendar = new CalendarManager();
        //TaskManager tasks = new TaskManager();

        
        

        // Sample school event
        Event event1 = new Event(
                "CS3710 Lecture", 
                LocalDateTime.of(2025, 9, 29, 10, 30),
                LocalDateTime.of(2025, 9, 29, 11,45),
                "School", true, "weekly lecture"
        );

        calendar.addEvent(event1);

        // Sample Social event
        Event event2 = new Event(
                "Cody and Dez's Birthday Party",
                LocalDateTime.of(2025, 10, 5, 15,0), 
                LocalDateTime.of(2025, 10, 5, 18,0),
                "Social", true, "Joint birthday party"
        );
        calendar.addEvent(event2);

        // Sample Personal event
        Event event3 = new Event(
                "Dr. Appointment",
                LocalDateTime.of(2025, 10, 2, 13,0), 
                LocalDateTime.of(2025, 10, 2, 14,0),
                "Personal", false, "Annual check-up"
        );
        calendar.addEvent(event3);


        // Demo output
        System.out.println("\n--- Calendar Events ---");
        calendar.printEvents();

        //remove event demo
        System.out.println("\n---Removing Event with ID: " + event1.getId() + " ---");
        calendar.removeById(event1.getId());
        System.out.println("\n---Calendar Events After Removal ---");
        calendar.printEvents();
    
    }
}
