import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One schedule slot: a date, a session (Morning or Afternoon) and a maximum number of residents. */
public class TimeSlot implements Serializable {
    private static final long serialVersionUID = 3L;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, dd/MMM/yy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MMM/yy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("h:mm", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_AMPM_FMT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final LocalDate date;
    private final String name;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int maxCapacity;
    private int currentBookings;

    public TimeSlot(LocalDate date, String name, LocalTime startTime, LocalTime endTime, int maxCapacity) {
        if (date == null || name == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Date, session name and times are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("The end time must be after the start time.");
        }
        if (maxCapacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.date = date;
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
    }

    /** Example: MON, 30/NOV/26 */
    public static String formatDate(LocalDate date) {
        return DATE_FMT.format(date).toUpperCase(Locale.ENGLISH);
    }

    /** Example: 30/NOV/26 */
    public static String formatShortDate(LocalDate date) {
        return SHORT_DATE_FMT.format(date).toUpperCase(Locale.ENGLISH);
    }

    public LocalDate getDate() {
        return date;
    }

    public String getName() {
        return name;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getCurrentBookings() {
        return currentBookings;
    }

    public int getRemaining() {
        return maxCapacity - currentBookings;
    }

    public boolean isAvailable() {
        return currentBookings < maxCapacity;
    }

    /** True when the slot has not started yet. */
    public boolean isInFuture() {
        return LocalDateTime.of(date, startTime).isAfter(LocalDateTime.now());
    }

    /** Reserves one place in this slot. */
    public void addBooking() throws SlotFullException {
        if (!isAvailable()) {
            throw new SlotFullException("Sorry, the " + getLabel() + " slot is already full.");
        }
        currentBookings++;
    }

    /** Frees one place in this slot. */
    public void removeBooking() {
        if (currentBookings > 0) {
            currentBookings--;
        }
    }

    /** Examples: Morning (8:00 - 11:00 am), Afternoon (12:00 - 6:00 pm) */
    public String getSessionLabel() {
        return name + " (" + TIME_FMT.format(startTime) + " - "
                + TIME_AMPM_FMT.format(endTime).toLowerCase(Locale.ENGLISH) + ")";
    }

    /** Example: MON, 30/NOV/26 Morning (8:00 - 11:00) */
    public String getLabel() {
        return formatDate(date) + " " + getSessionLabel();
    }

    /** Example: MON, 30/NOV/26 Morning */
    public String getShortLabel() {
        return formatDate(date) + " " + name;
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
