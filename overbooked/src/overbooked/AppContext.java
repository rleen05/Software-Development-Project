package overbooked;

/**
 * Manages shared, app-wide singleton instances like managers.
 * This ensures all controllers get the same instance.
 * * This class is a simple static "holder". The LoginController is responsible
 * for creating and setting the manager instances.
 */
public class AppContext { // <-- This was misspelled

    // --- Singleton Instances ---
    private static TaskManager taskManagerInstance = null;
    private static CalendarManager calendarManagerInstance = null;
    private static String currentUsername = null;

    /**
     * Gets the single instance of TaskManager.
     * Must be set by LoginController first.
     */
    public static TaskManager getTaskManager() {
        if (taskManagerInstance == null) {
            System.err.println("AppContext: TaskManager has not been set! (Called getTaskManager before login?)");
        }
        return taskManagerInstance;
    }

    /**
     * Gets the single instance of CalendarManager.
     * Must be set by LoginController first.
     */
    public static CalendarManager getCalendarManager() {
        if (calendarManagerInstance == null) {
            System.err.println("AppContext: CalendarManager has not been set! (Called getCalendarManager before login?)");
        }
        return calendarManagerInstance;
    }

    /**
     * Called by LoginController to set the TaskManager instance.
     */
    public static void setTaskManager(TaskManager manager) {
        taskManagerInstance = manager;
    }

    /**
     * Called by LoginController to set the CalendarManager instance.
     */
    public static void setCalendarManager(CalendarManager manager) {
        calendarManagerInstance = manager;
    }

    /**
     * Called by LoginController to set the current user's name.
     */
    public static void setCurrentUsername(String username) {
        currentUsername = username;
    }

    /**
     * Gets the currently logged-in user's name.
     */
    public static String getCurrentUsername() {
        return currentUsername;
    }

    /**
     * Called on logout or app shutdown to close resources.
     */
    public static void shutdown() {
        if (taskManagerInstance != null) {
            taskManagerInstance.shutdown();
        }
        // Add calendarManager.shutdown() if it has one
        
        taskManagerInstance = null;
        calendarManagerInstance = null;
        currentUsername = null;
    }
}

