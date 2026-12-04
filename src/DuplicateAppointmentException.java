/** Thrown when a resident already has an active appointment for the same document. */
public class DuplicateAppointmentException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateAppointmentException(String message) {
        super(message);
    }
}
