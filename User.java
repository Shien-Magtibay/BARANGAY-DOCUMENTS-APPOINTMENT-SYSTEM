import java.io.Serializable;

/**
 * Abstract parent class of every person who uses the system.
 * Demonstrates ABSTRACTION, ENCAPSULATION and INHERITANCE.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private String name;
    private String password;

    protected User(String userId, String name, String password) {
        this.userId = requireText(userId, "User ID");
        this.name = requireText(name, "Name");
        this.password = checkPassword(password);
    }

    // ---------- validation helpers (shared by subclasses and Main) ----------

    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank.");
        }
        return value.trim();
    }

    public static String checkPassword(String value) {
        if (value == null || value.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        return value;
    }

    // ---------- getters / setters ----------

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public final void setPassword(String password) {
        this.password = checkPassword(password);
    }

    // ---------- behavior ----------

    /** Returns true when the given credentials match this user. */
    public boolean login(String id, String pass) {
        return userId.equalsIgnoreCase(id == null ? "" : id.trim())
                && password.equals(pass);
    }

    /** Each kind of user has a different role label (POLYMORPHISM). */
    public abstract String getRole();

    /** Each kind of user sees a different menu (POLYMORPHISM). */
    public abstract void displayMenu();

    @Override
    public String toString() {
        return getRole() + " " + userId + " - " + name;
    }
}
