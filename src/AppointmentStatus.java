import java.util.Arrays;

/** All possible statuses of an appointment. */
public enum AppointmentStatus {
    PENDING("Pending"),
    READY_FOR_PICKUP("Ready for Pickup"),
    CLAIMED("Claimed"),
    CANCELLED("Cancelled");

    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    /** Claimed and cancelled appointments can no longer change. */
    public boolean isFinal() {
        return this == CLAIMED || this == CANCELLED;
    }

    /** The statuses staff can choose from (every status except Pending, which is the starting one). */
    public static AppointmentStatus[] staffChoices() {
        return Arrays.stream(values()).filter(s -> s != PENDING).toArray(AppointmentStatus[]::new);
    }

    @Override
    public String toString() {
        return label;
    }
}
