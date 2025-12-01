package overbooked;

public class UserStoreTest {

    public static void main(String[] args) {
        UserStore store = new UserStore();

        // 1  Create a new user
        User u = store.create("testuser", "secret123");
        System.out.println("Created user " + u.getUsername());

        // 2  Correct password should authenticate
        User ok = store.authenticate("testuser", "secret123");
        System.out.println("Correct password returns user? " + (ok != null));

        // 3  Wrong password should fail
        User bad = store.authenticate("testuser", "wrongpass");
        System.out.println("Wrong password returns null? " + (bad == null));
    }
}
