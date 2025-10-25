package overbooked;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.stream.Collectors;

public class TaskManager {
    private final Path tasksFile;
    private final Map<UUID, Task> tasks = new LinkedHashMap<>();
    private final ReadWriteLock rw = new ReentrantReadWriteLock(true);

    public interface TaskChangeListener { void onChange(); }
    private final List<TaskChangeListener> listeners = new CopyOnWriteArrayList<>();

    public interface ReminderListener { void onReminder(Task t, LocalDateTime when); }
    private final List<ReminderListener> reminderListeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TaskReminderScheduler");
        t.setDaemon(true);
        return t;
    });

    // Replaced 'completed' with 'progress'
    private static final String HEADER = "id,title,description,category,priority,dueDate,scheduledFor,reminderOffsetMinutes,progress,createdAt,updatedAt";
    private static final long REMINDER_POLL_SECONDS = 30;

    public TaskManager(Path tasksFile) throws IOException {
        this.tasksFile = tasksFile;
        ensureFile();
        // loadFromFile() is no longer called here; controller calls it
    }

    private void ensureFile() throws IOException {
        if (Files.notExists(tasksFile.getParent())) Files.createDirectories(tasksFile.getParent());
        if (Files.notExists(tasksFile)) Files.write(tasksFile, (HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
    }

    // Now public so controller can call it on a background thread
    public void loadFromFile() throws IOException {
        rw.writeLock().lock();
        try (BufferedReader br = Files.newBufferedReader(tasksFile, StandardCharsets.UTF_8)) {
            tasks.clear();
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                Task t = fromCsv(line);
                tasks.put(t.getId(), t);
            }
        } finally {
            rw.writeLock().unlock();
        }
    }

    private void persistAtomic() throws IOException {
        Path tmp = Files.createTempFile(tasksFile.getParent(), "tasks", ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            bw.write(HEADER); bw.newLine();
            for (Task t : tasks.values()) { bw.write(toCsv(t)); bw.newLine(); }
        }
        Files.move(tmp, tasksFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    // listeners
    public void addChangeListener(TaskChangeListener l) { listeners.add(l); }
    public void removeChangeListener(TaskChangeListener l) { listeners.remove(l); }

    public void addReminderListener(ReminderListener l) { reminderListeners.add(l); }
    public void removeReminderListener(ReminderListener l) { reminderListeners.remove(l); }

    private void notifyChange() { listeners.forEach(TaskChangeListener::onChange); }
    private void notifyReminder(Task t, LocalDateTime when) { reminderListeners.forEach(l -> l.onReminder(t, when)); }

    // CRUD
    public Task createTask(Task t) throws IOException {
        rw.writeLock().lock();
        try { tasks.put(t.getId(), t); persistAtomic(); }
        finally { rw.writeLock().unlock(); }
        notifyChange(); return t;
    }

    public Optional<Task> getTask(UUID id) {
        rw.readLock().lock();
        try { return Optional.ofNullable(tasks.get(id)); }
        finally { rw.readLock().unlock(); }
    }

    public List<Task> listTasks() {
        rw.readLock().lock();
        try { return new ArrayList<>(tasks.values()); }
        finally { rw.readLock().unlock(); }
    }

    public Task updateTask(Task updated) throws IOException {
        rw.writeLock().lock();
        try {
            if (!tasks.containsKey(updated.getId())) throw new NoSuchElementException("Task not found");
            tasks.put(updated.getId(), updated);
            persistAtomic();
        } finally { rw.writeLock().unlock(); }
        notifyChange(); return updated;
    }

    public boolean deleteTask(UUID id) throws IOException {
        boolean removed;
        rw.writeLock().lock();
        try { removed = tasks.remove(id) != null; if (removed) persistAtomic(); }
        finally { rw.writeLock().unlock(); }
        if (removed) notifyChange();
        return removed;
    }

    public boolean markComplete(UUID id) throws IOException {
        rw.writeLock().lock();
        try {
            Task t = tasks.get(id); if (t == null) return false; t.markComplete(); persistAtomic(); return true;
        } finally { rw.writeLock().unlock(); }
    }

    public boolean markIncomplete(UUID id) throws IOException {
        rw.writeLock().lock();
        try {
            Task t = tasks.get(id); if (t == null) return false; t.markIncomplete(); persistAtomic(); return true;
        } finally { rw.writeLock().unlock(); }
    }
    
    public boolean setProgress(UUID id, int progress) throws IOException {
         rw.writeLock().lock();
        try {
            Task t = tasks.get(id); if (t == null) return false; t.setProgress(progress); persistAtomic(); return true;
        } finally { rw.writeLock().unlock(); }
    }

    // filters / helpers
    public List<Task> listOverdue() { return listTasks().stream().filter(Task::isOverdue).collect(Collectors.toList()); }
    public List<Task> searchByTitle(String q) {
        String ql = q == null ? "" : q.toLowerCase();
        return listTasks().stream().filter(t -> t.getTitle().toLowerCase().contains(ql)).collect(Collectors.toList());
    }
    public List<Task> listByCategory(String category) {
        if (category == null) return listTasks();
        return listTasks().stream().filter(t -> t.getCategory().equalsIgnoreCase(category)).collect(Collectors.toList());
    }
    public List<Task> listByPriority(int p) { return listTasks().stream().filter(t -> t.getPriority() == p).collect(Collectors.toList()); }

    // --- THIS IS THE FIXED METHOD ---
    public int getProgressPercent() {
        List<Task> all = listTasks(); 
        if (all.isEmpty()) return 0;
        
        // Sum up all individual progress values
        double totalProgress = all.stream().mapToInt(Task::getProgress).sum();
        
        // Calculate the average percentage
        double average = totalProgress / all.size();
        
        return (int)Math.round(average);
    }
    // --- END FIX ---

    // CSV helpers (escape/unescape, toCsv/fromCsv, splitCsvLine) - same safe implementation as before
    private static String escape(String s) { if (s == null) return ""; boolean need = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"); String esc = s.replace("\"","\"\""); return need ? "\""+esc+"\"" : esc; }
    private static String unescape(String s) { if (s == null) return ""; if (s.length()>=2 && s.charAt(0)=='\"' && s.charAt(s.length()-1)=='\"') return s.substring(1,s.length()-1).replace("\"\"","\""); return s; }

    private String toCsv(Task t) {
        return String.join(",",
                t.getId().toString(),
                escape(t.getTitle()),
                escape(t.getDescription()),
                escape(t.getCategory()),
                Integer.toString(t.getPriority()),
                t.getDueDate() == null ? "" : t.getDueDate().toString(),
                t.getScheduledFor() == null ? "" : t.getScheduledFor().toString(),
                t.getReminderOffsetMinutes() == null ? "" : t.getReminderOffsetMinutes().toString(),
                Integer.toString(t.getProgress()), // <-- SAVES PROGRESS
                t.getCreatedAt().toString(),
                t.getUpdatedAt().toString()
        );
    }

    private Task fromCsv(String line) {
        String[] parts = splitCsvLine(line, 11);
        try {
            UUID id = UUID.fromString(parts[0]);
            String title = unescape(parts[1]);
            String desc = unescape(parts[2]);
            String cat = unescape(parts[3]);
            int priority = Integer.parseInt(parts[4].isBlank() ? "3" : parts[4]);
            LocalDate due = parts[5].isBlank() ? null : LocalDate.parse(parts[5]);
            LocalDateTime sched = parts[6].isBlank() ? null : LocalDateTime.parse(parts[6]);
            Integer rem = parts[7].isBlank() ? null : Integer.valueOf(parts[7]);
            int progress = Integer.parseInt(parts[8].isBlank() ? "0" : parts[8]); // <-- READS PROGRESS
            LocalDateTime created = parts[9].isBlank() ? LocalDateTime.now() : LocalDateTime.parse(parts[9]);
            LocalDateTime updated = parts[10].isBlank() ? LocalDateTime.now() : LocalDateTime.parse(parts[10]);
            return new Task(id, title, desc, cat, priority, due, sched, rem, progress, created, updated);
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            return new Task(UUID.randomUUID(), "PARSE_ERROR: " + line, "", "System", 5, null, null, null, 0, LocalDateTime.now(), LocalDateTime.now());
        }
    }

    private String[] splitCsvLine(String line, int expected) {
        List<String> out = new ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        for (int i=0;i<line.length();i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuote && i+1 < line.length() && line.charAt(i+1) == '"') { cur.append('"'); i++; }
                else { inQuote = !inQuote; }
            } else if (c == ',' && !inQuote) { out.add(cur.toString()); cur.setLength(0); }
            else { cur.append(c); }
        }
        out.add(cur.toString());
        while (out.size() < expected) out.add("");
        return out.toArray(new String[0]);
    }

    // Reminder loop: polls tasks for computeReminderTime() within last poll window
    private void startReminderLoop() {
        Runnable checker = () -> {
            try {
                LocalDateTime now = LocalDateTime.now();
                for (Task t : listTasks()) {
                    if (t.isCompleted()) continue;
                    LocalDateTime remind = t.computeReminderTime();
                    if (remind == null) continue;
                    if (!remind.isAfter(now) && !remind.isBefore(now.minusSeconds(REMINDER_POLL_SECONDS))) {
                        notifyReminder(t, remind);
                    }
                }
            } catch (Exception ex) {
                System.err.println("Reminder checker error: " + ex.getMessage());
            }
        };
        scheduler.scheduleAtFixedRate(checker, 5, REMINDER_POLL_SECONDS, TimeUnit.SECONDS);
    }

    public void shutdown() { scheduler.shutdownNow(); }
}

