package overbooked;

import overbooked.Event;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CalendarManager {
    private final List<Event> events = new ArrayList<>();

    // Add event
    public void addEvent(Event e) {
        events.add(e);
    }

    // Remove by UUID
    public boolean removeById(UUID id) {
        return events.removeIf(e -> e.getId().equals(id));
    }

    // List all events
    public List<Event> listEvents() {
        return new ArrayList<>(events); // return copy for safety
    }

    // Get events on a specific date
    public List<Event> getEventsOn(LocalDate date) {
        return events.stream()
                .filter(e -> e.getStart().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    // Filter by category: may not need this one 
    public List<Event> getEventsByCategory(String category) {
        return events.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // Sample events that we can look at
    public void seedSampleEvents() {
        addEvent(new Event("Team Meeting",
                LocalDate.now().atTime(10, 0),
                LocalDate.now().atTime(11, 0),
                "Work", true, "Weekly sync meeting"));

        addEvent(new Event("Doctor Appointment",
                LocalDate.now().plusDays(1).atTime(15, 0),
                LocalDate.now().plusDays(1).atTime(16, 0),
                "Personal", false, "Routine check-up"));

        addEvent(new Event("Dinner with Friends",
                LocalDate.now().plusDays(2).atTime(19, 0),
                LocalDate.now().plusDays(2).atTime(21, 0),
                "Social", true, "Dinner downtown"));
    }

    // Print method
    public void printEvents() {
        if (events.isEmpty()) {
            System.out.println("No events scheduled.");
        } else {
            events.forEach(System.out::println);
        }
    }
}
