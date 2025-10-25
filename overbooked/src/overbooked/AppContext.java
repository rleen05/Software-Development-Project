package overbooked;

/**
 * Minimal application-level context to share singletons like TaskManager and current username.
 * Keep this tiny and package-private API to avoid large refactors.
 */
public final class AppContext {
    private static TaskManager taskManager;
    private static String currentUsername;

    private AppContext() {}

    public static void setTaskManager(TaskManager tm) { taskManager = tm; }
    public static TaskManager getTaskManager() { return taskManager; }

    public static void setCurrentUsername(String u) { currentUsername = u; }
    public static String getCurrentUsername() { return currentUsername; }
}
