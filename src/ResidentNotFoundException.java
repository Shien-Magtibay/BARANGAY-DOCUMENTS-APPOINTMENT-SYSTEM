/** Thrown when a resident ID is unknown or the password is wrong. */
public class ResidentNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public ResidentNotFoundException(String message) {
        super(message);
    }
}
