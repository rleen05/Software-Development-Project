package overbooked;

import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();

    // --- CRUD operations ---
    public void addTask(Task t) { tasks.add(t); }

    public boolean deleteTask(UUID id) {
        return tasks.removeIf(t -> t.getId().equals(id));
    }

    public boolean complete(UUID id) {
        return tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .map(t -> { t.markComplete(); return true; })
                .orElse(false);
    }

    public List<Task> listTasks() { return new ArrayList<>(tasks); }

    // --- Helpers ---
    public int getProgressPercent() {
        if (tasks.isEmpty()) return 0;
        long done = tasks.stream().filter(Task::isCompleted).count();
        return (int) Math.round(100.0 * done / tasks.size());
    }

    public List<Task> listOverdue() {
        return tasks.stream()
                .filter(Task::isOverdue)
                .collect(Collectors.toList());
    }

    public List<Task> listByCategory(String category) {
        return tasks.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public void printTasks() {
        tasks.forEach(System.out::println);
        System.out.println("Progress: " + getProgressPercent() + "%");
    }
}
