package overbooked;

import java.nio.file.*;

public class AuthService {
    private final UserStore store;

    /** Default constructor uses repo-local data dir: overbooked/data/users */
    public AuthService() {
        this(getDefaultStore());
    }

    public AuthService(UserStore store) {
        this.store = store;
    }

    private static UserStore getDefaultStore() {
        Path dir = Paths.get("overbooked", "data", "users");
        return new UserStore(dir);
    }

    /** Try to log in; return the User if OK, otherwise null. */
    public User login(String username, String rawPassword) {
        if (username == null || rawPassword == null) return null;
        User u = store.find(username.trim());
        if (u == null) return null;
        return PasswordUtil.verifyPassword(rawPassword, u.getPasswordHash()) ? u : null;
    }

    /** Register a new account; throws if username exists or input invalid. */
    public User register(String username, String rawPassword) {
        return store.create(username.trim(), rawPassword);
    }
}
