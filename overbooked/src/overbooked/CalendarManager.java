package overbooked;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CalendarManager {
    private final List<Event> events = new ArrayList<>();

    public void addEvent(Event e) { events.add(e); }
    public boolean removeById(UUID id) {
        return events.removeIf(e -> e.getId().equals(id));
    }
    public List<Event> listEvents() { return events; }

    public void printEvents() {
        events.forEach(System.out::println);
    }
}
