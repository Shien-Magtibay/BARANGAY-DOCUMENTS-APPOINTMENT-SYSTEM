import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Records one booking made by a resident. */
public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String referenceNo;
    private final Resident resident;
    private final Document document;
    private TimeSlot timeSlot;
    private AppointmentStatus status;
    private final LocalDateTime createdAt;

    public Appointment(String referenceNo, Resident resident, Document document, TimeSlot timeSlot) {
        if (resident == null || document == null || timeSlot == null) {
            throw new IllegalArgumentException("Resident, document and time slot are required.");
        }
        this.referenceNo = referenceNo;
        this.resident = resident;
        this.document = document;
        this.timeSlot = timeSlot;
        this.status = AppointmentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public Resident getResident() {
        return resident;
    }

    public Document getDocument() {
        return document;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Still waiting to be served (not claimed or cancelled). */
    public boolean isActive() {
        return !status.isFinal();
    }

    /** A resident may change an appointment only while it is Pending and before its date. */
    public boolean canResidentModify(LocalDate today) {
        return status == AppointmentStatus.PENDING
                && today.isBefore(timeSlot.getDate());
    }

    /** Cancels the appointment and frees its slot. */
    public void cancel() {
        if (!canResidentModify(LocalDate.now())) {
            throw new IllegalStateException(
                    "This appointment can no longer be cancelled (only Pending appointments, "
                            + "before the appointment date).");
        }
        updateStatus(AppointmentStatus.CANCELLED);
    }

    /** Moves the appointment to another slot. The old slot is freed only if the new one has room. */
    public void reschedule(TimeSlot newSlot) throws SlotFullException {
        if (!canResidentModify(LocalDate.now())) {
            throw new IllegalStateException(
                    "This appointment can no longer be rescheduled (only Pending appointments, "
                            + "before the appointment date).");
        }
        if (newSlot == timeSlot) {
            throw new IllegalArgumentException("That is already your current slot.");
        }
        newSlot.addBooking();          // throws SlotFullException when full
        timeSlot.removeBooking();
        timeSlot = newSlot;
    }

    /** Changes the status. Final statuses cannot be changed again. */
    public void updateStatus(AppointmentStatus newStatus) {
        if (status.isFinal()) {
            throw new IllegalStateException(
                    "This appointment is already '" + status + "' and can no longer be changed.");
        }
        if (newStatus == status) {
            throw new IllegalArgumentException("The appointment is already '" + status + "'.");
        }
        if (newStatus == AppointmentStatus.PENDING) {
            throw new IllegalArgumentException("An appointment cannot go back to 'Pending'.");
        }
        if (newStatus == AppointmentStatus.CANCELLED) {
            timeSlot.removeBooking();
        }
        status = newStatus;
    }

    public void displayInfo() {
        System.out.println("  Reference No : " + referenceNo);
        System.out.println("  Resident     : " + resident.getName() + " (" + resident.getUserId() + ")");
        System.out.println("  Document     : " + document.getDocumentName());
        System.out.println("  Purpose      : " + document.getPurpose());
        System.out.println("  Schedule     : " + timeSlot.getLabel());
        System.out.println("  Fee          : "
                + (document.getFee() == 0 ? "FREE" : String.format("PHP %.2f", document.getFee())));
        System.out.println("  Status       : " + status);
    }

    @Override
    public String toString() {
        return referenceNo + " | " + document.getDocumentName() + " | " + timeSlot.getShortLabel() + " | " + status;
    }
}
