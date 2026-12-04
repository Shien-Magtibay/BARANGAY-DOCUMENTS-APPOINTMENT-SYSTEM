/** Thrown when a time slot has no more room. */
public class SlotFullException extends Exception {
    private static final long serialVersionUID = 1L;

    public SlotFullException(String message) {
        super(message);
    }
}
