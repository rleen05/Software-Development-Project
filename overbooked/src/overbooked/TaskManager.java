package overbooked;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();

    public void addTask(Task t) { tasks.add(t); }
    public boolean complete(UUID id) {
        return tasks.stream().filter(t -> t.getId().equals(id)).findFirst()
                .map(t -> { t.markComplete(); return true; }).orElse(false);
    }
    public List<Task> listTasks() { return tasks; }

    public int getProgressPercent() {
        if (tasks.isEmpty()) return 0;
        long done = tasks.stream().filter(Task::isCompleted).count();
        return (int)Math.round(100.0 * done / tasks.size());
    }

    public void printTasks() {
        tasks.forEach(System.out::println);
        System.out.println("Progress: " + getProgressPercent() + "%");
    }
}