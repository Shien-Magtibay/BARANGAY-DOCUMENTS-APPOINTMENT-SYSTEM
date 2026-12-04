import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Main manager of the system. It holds all residents, staff, time slots and
 * appointments in ArrayLists and contains the booking and report logic.
 */
public class AppointmentManager implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Booking window: one week from today (Monday to Friday only). */
    public static final int DAYS_AHEAD = 7;
    /** Maximum residents per time slot. */
    public static final int SLOT_CAPACITY = 5;
    /** Most appointments one resident can hold in the same time slot (each one takes a place). */
    public static final int MAX_PER_PERSON_PER_SLOT = 2;
    /** Two sessions per weekday: Morning 8:00 - 11:00 am and Afternoon 12:00 - 6:00 pm. */
    private static final String[] SESSION_NAMES = {"Morning", "Afternoon"};
    private static final LocalTime[] SESSION_STARTS = {LocalTime.of(8, 0), LocalTime.of(12, 0)};
    private static final LocalTime[] SESSION_ENDS = {LocalTime.of(11, 0), LocalTime.of(18, 0)};

    /** Default staff account. */
    public static final String DEFAULT_STAFF_ID = "A001";
    public static final String DEFAULT_STAFF_PASSWORD = "admin123";

    private final List<Resident> residents = new ArrayList<>();
    private final List<BarangayStaff> staffList = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<TimeSlot> timeSlots = new ArrayList<>();
    private int residentCounter = 0;
    private int appointmentCounter = 0;

    public AppointmentManager() {
        // Default staff account. Change the password after the first use.
        staffList.add(new BarangayStaff(DEFAULT_STAFF_ID, "Barangay Staff", DEFAULT_STAFF_PASSWORD,
                "Barangay Secretary"));
        ensureSlots();
    }

    /** For save files made by an older version: replaces the old "admin" account with the default one. */
    public void ensureDefaultStaff() {
        for (BarangayStaff s : staffList) {
            if (s.getUserId().equalsIgnoreCase(DEFAULT_STAFF_ID)) {
                return;
            }
        }
        staffList.removeIf(s -> s.getUserId().equalsIgnoreCase("admin"));
        staffList.add(new BarangayStaff(DEFAULT_STAFF_ID, "Barangay Staff", DEFAULT_STAFF_PASSWORD,
                "Barangay Secretary"));
    }

    // ===================== time slots =====================

    /** A date can be booked when it is a weekday inside the one-week window starting today. */
    private static boolean isBookableDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        return !date.isBefore(today) && date.isBefore(today.plusDays(DAYS_AHEAD))
                && date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    /** Creates any missing slots for the bookable dates (this week, Monday to Friday only). */
    public void ensureSlots() {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < DAYS_AHEAD; i++) {
            LocalDate date = today.plusDays(i);
            if (!isBookableDate(date)) {
                continue;
            }
            for (int k = 0; k < SESSION_NAMES.length; k++) {
                if (findSlot(date, SESSION_STARTS[k]) == null) {
                    timeSlots.add(new TimeSlot(date, SESSION_NAMES[k], SESSION_STARTS[k],
                            SESSION_ENDS[k], SLOT_CAPACITY));
                }
            }
        }
    }

    private TimeSlot findSlot(LocalDate date, LocalTime time) {
        for (TimeSlot s : timeSlots) {
            if (s.getDate().equals(date) && s.getStartTime().equals(time)) {
                return s;
            }
        }
        return null;
    }

    /** Dates that still have at least one open slot that has not started. */
    public List<LocalDate> getAvailableDates() {
        return getAvailableDates(null);
    }

    /** Same as above, but ignores one slot (the resident's current slot when rescheduling). */
    public List<LocalDate> getAvailableDates(TimeSlot exclude) {
        TreeSet<LocalDate> dates = new TreeSet<>();
        for (TimeSlot s : timeSlots) {
            if (s != exclude && isBookableDate(s.getDate()) && s.isAvailable() && s.isInFuture()) {
                dates.add(s.getDate());
            }
        }
        return new ArrayList<>(dates);
    }

    /** Open slots of one date, earliest first. */
    public List<TimeSlot> getAvailableSlots(LocalDate date) {
        return getAvailableSlots(date, null);
    }

    /** Same as above, but ignores one slot (the resident's current slot when rescheduling). */
    public List<TimeSlot> getAvailableSlots(LocalDate date, TimeSlot exclude) {
        List<TimeSlot> result = new ArrayList<>();
        for (TimeSlot s : timeSlots) {
            if (s != exclude && s.getDate().equals(date) && isBookableDate(date)
                    && s.isAvailable() && s.isInFuture()) {
                result.add(s);
            }
        }
        result.sort(Comparator.comparing(TimeSlot::getStartTime));
        return result;
    }

    /** Total places left on one date (all open sessions), ignoring one slot if given. */
    public int getRemainingOn(LocalDate date, TimeSlot exclude) {
        int total = 0;
        for (TimeSlot s : getAvailableSlots(date, exclude)) {
            total += s.getRemaining();
        }
        return total;
    }

    /**
     * One place for every slot-availability rule, used by booking and rescheduling.
     * The slot must exist, must not have started, must not already hold the maximum number
     * of appointments of the same resident, and must still have room.
     *
     * @param ignore the appointment being rescheduled (its own current slot does not count as a clash)
     */
    public void checkSlotAvailable(Resident resident, TimeSlot slot, Appointment ignore)
            throws SlotFullException, SlotUnavailableException {
        if (slot == null || !timeSlots.contains(slot)) {
            throw new SlotUnavailableException("That time slot does not exist.");
        }
        if (!isBookableDate(slot.getDate())) {
            throw new SlotUnavailableException("The " + slot.getLabel()
                    + " slot is not open for booking. Slots are open Monday to Friday, within one week.");
        }
        if (!slot.isInFuture()) {
            throw new SlotUnavailableException("The " + slot.getLabel()
                    + " slot has already started or passed. Please choose another slot.");
        }
        int mine = 0;
        for (Appointment a : appointments) {
            if (a != ignore && a.getResident() == resident && a.isActive() && a.getTimeSlot() == slot) {
                mine++;
            }
        }
        if (mine >= MAX_PER_PERSON_PER_SLOT) {
            throw new SlotUnavailableException("You already have " + mine + " appointments at "
                    + slot.getLabel() + " (maximum " + MAX_PER_PERSON_PER_SLOT
                    + " per time slot). Please choose a different time.");
        }
        if (!slot.isAvailable()) {
            throw new SlotFullException("Sorry, the " + slot.getLabel() + " slot is already full.");
        }
    }

    // ===================== residents & staff =====================

    public Resident registerResident(String name, String address, String contactNumber, int age,
                                     boolean seniorOrPWD, String password) {
        String contact = Resident.checkContact(contactNumber);
        for (Resident r : residents) {
            if (r.getContactNumber().equals(contact) && r.getName().equalsIgnoreCase(name.trim())) {
                throw new IllegalArgumentException(
                        "A resident with the same name and contact number is already registered ("
                                + r.getUserId() + ").");
            }
        }
        String id = String.format("R%03d", ++residentCounter);
        Resident resident = new Resident(id, name, password, address, contact, age, seniorOrPWD);
        residents.add(resident);
        return resident;
    }

    public Resident loginResident(String id, String password) throws ResidentNotFoundException {
        for (Resident r : residents) {
            if (r.login(id, password)) {
                return r;
            }
        }
        throw new ResidentNotFoundException("Invalid resident ID or password.");
    }

    /** Returns the staff member, or null when the credentials are wrong. */
    public BarangayStaff loginStaff(String id, String password) {
        for (BarangayStaff s : staffList) {
            if (s.login(id, password)) {
                return s;
            }
        }
        return null;
    }

    // ===================== documents =====================

    public Document createDocument(int choice, String purpose) {
        switch (choice) {
            case 1:
                return new BarangayClearance(purpose);
            case 2:
                return new CertificateOfIndigency(purpose);
            case 3:
                return new CertificateOfResidency(purpose);
            default:
                throw new IllegalArgumentException("Invalid document choice.");
        }
    }

    /** One sample object of every document type (used for listings and reports). */
    public List<Document> getDocumentCatalog() {
        List<Document> catalog = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            catalog.add(createDocument(i, "N/A"));
        }
        return catalog;
    }

    // ===================== appointments =====================

    /** Throws when the resident already has an active appointment for the same document. */
    public void checkNoDuplicate(Resident resident, Document document) throws DuplicateAppointmentException {
        for (Appointment a : appointments) {
            if (a.getResident() == resident && a.isActive()
                    && a.getDocument().getDocumentName().equals(document.getDocumentName())) {
                throw new DuplicateAppointmentException("You already have an active appointment for "
                        + document.getDocumentName() + " (" + a.getReferenceNo() + ", "
                        + a.getTimeSlot().getLabel() + "). Cancel or finish it first.");
            }
        }
    }

    public Appointment bookAppointment(Resident resident, Document document, TimeSlot slot)
            throws SlotFullException, SlotUnavailableException, DuplicateAppointmentException {
        checkNoDuplicate(resident, document);
        checkSlotAvailable(resident, slot, null);   // re-checked now, the slot may have filled up meanwhile
        slot.addBooking();
        String ref = String.format("A%03d", ++appointmentCounter);
        Appointment appointment = new Appointment(ref, resident, document, slot);
        appointments.add(appointment);
        return appointment;
    }

    /** Moves an appointment of the resident to a new slot. The old slot is freed only after the new one is reserved. */
    public void rescheduleAppointment(Resident resident, Appointment appointment, TimeSlot newSlot)
            throws SlotFullException, SlotUnavailableException {
        checkOwnership(resident, appointment);
        if (!appointment.canResidentModify(LocalDate.now())) {
            throw new IllegalStateException("This appointment can no longer be rescheduled "
                    + "(only Pending appointments, before the appointment date).");
        }
        if (newSlot == appointment.getTimeSlot()) {
            throw new IllegalArgumentException("That is already your current slot.");
        }
        checkSlotAvailable(resident, newSlot, appointment);
        appointment.reschedule(newSlot);
    }

    /** Cancels an appointment of the resident and frees its slot. */
    public void cancelAppointment(Resident resident, Appointment appointment) {
        checkOwnership(resident, appointment);
        appointment.cancel();
    }

    private void checkOwnership(Resident resident, Appointment appointment) {
        if (appointment == null || appointment.getResident() != resident || !appointments.contains(appointment)) {
            throw new IllegalArgumentException("That appointment does not belong to your account.");
        }
    }

    public Appointment searchByReference(String referenceNo) throws AppointmentNotFoundException {
        String ref = referenceNo == null ? "" : referenceNo.trim();
        for (Appointment a : appointments) {
            if (a.getReferenceNo().equalsIgnoreCase(ref)) {
                return a;
            }
        }
        throw new AppointmentNotFoundException("No appointment found with reference number '" + ref + "'.");
    }

    /** Finds an appointment by reference number, but only if it belongs to the given resident. */
    public Appointment searchResidentAppointment(String referenceNo, Resident resident)
            throws AppointmentNotFoundException {
        Appointment a = searchByReference(referenceNo);
        if (a.getResident() != resident) {
            throw new AppointmentNotFoundException(
                    "No appointment found with reference number '" + referenceNo.trim() + "' under your account.");
        }
        return a;
    }

    public void updateStatus(String referenceNo, AppointmentStatus newStatus)
            throws AppointmentNotFoundException {
        searchByReference(referenceNo).updateStatus(newStatus);
    }

    public List<Appointment> getAppointmentsOf(Resident resident) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getResident() == resident) {
                result.add(a);
            }
        }
        return result;
    }

    /** Appointments the resident may still reschedule or cancel. */
    public List<Appointment> getModifiableAppointments(Resident resident) {
        List<Appointment> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Appointment a : getAppointmentsOf(resident)) {
            if (a.canResidentModify(today)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Appointment> getAppointmentsOn(LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getTimeSlot().getDate().equals(date)) {
                result.add(a);
            }
        }
        result.sort(Comparator.comparing((Appointment a) -> a.getTimeSlot().getStartTime())
                .thenComparing(Appointment::getReferenceNo));
        return result;
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> result = new ArrayList<>(appointments);
        result.sort(Comparator.comparing((Appointment a) -> a.getTimeSlot().getDate())
                .thenComparing(a -> a.getTimeSlot().getStartTime())
                .thenComparing(Appointment::getReferenceNo));
        return result;
    }

    // ===================== reports =====================

    public String generateDailyReport(LocalDate date) {
        return buildReport("DAILY REPORT - " + TimeSlot.formatDate(date), getAppointmentsOn(date));
    }

    public String generateMonthlyReport(YearMonth month) {
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments) {
            if (YearMonth.from(a.getTimeSlot().getDate()).equals(month)) {
                list.add(a);
            }
        }
        String title = "MONTHLY REPORT - " + month.getMonth().toString().charAt(0)
                + month.getMonth().toString().substring(1).toLowerCase() + " " + month.getYear();
        return buildReport(title, list);
    }

    /** Short report: total, count per document type and count per status. */
    private String buildReport(String title, List<Appointment> list) {
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(Ui.heading(title)).append('\n');
        sb.append("Total appointments: ").append(list.size()).append('\n');

        sb.append("\nBy document\n");
        for (Document sample : getDocumentCatalog()) {
            int count = 0;
            for (Appointment a : list) {
                if (a.getDocument().getDocumentName().equals(sample.getDocumentName())) {
                    count++;
                }
            }
            sb.append(String.format("  %-26s %d%n", sample.getDocumentName(), count));
        }

        sb.append("\nBy status\n");
        Map<AppointmentStatus, Integer> byStatus = new LinkedHashMap<>();
        for (AppointmentStatus s : AppointmentStatus.values()) {
            byStatus.put(s, 0);
        }
        for (Appointment a : list) {
            byStatus.put(a.getStatus(), byStatus.get(a.getStatus()) + 1);
        }
        for (Map.Entry<AppointmentStatus, Integer> e : byStatus.entrySet()) {
            sb.append(String.format("  %-26s %d%n", e.getKey(), e.getValue()));
        }
        return sb.toString();
    }
}
