/** Thrown when a time slot cannot be used: it does not exist, already started, or clashes with the resident's own booking. */
public class SlotUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public SlotUnavailableException(String message) {
        super(message);
    }
}
