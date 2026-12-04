import java.time.LocalDate;
import java.util.List;

/** Barangay staff who manage appointments. Extends User (INHERITANCE). */
public class BarangayStaff extends User {
    private static final long serialVersionUID = 1L;

    private String position;

    public BarangayStaff(String userId, String name, String password, String position) {
        super(userId, name, password);
        this.position = requireText(position, "Position");
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = requireText(position, "Position");
    }

    /** Updates the status of one appointment, found by reference number. */
    public void updateStatus(AppointmentManager manager, String referenceNo, AppointmentStatus newStatus)
            throws AppointmentNotFoundException {
        manager.updateStatus(referenceNo, newStatus);
    }

    /** Prints the appointment list of one day. */
    public void viewDailyList(AppointmentManager manager, LocalDate date) {
        List<Appointment> list = manager.getAppointmentsOn(date);
        System.out.println();
        System.out.println("Appointments on " + TimeSlot.formatDate(date) + " (" + list.size() + ")");
        printTable(list);
    }

    /** Prints every appointment in the system. */
    public void viewAll(AppointmentManager manager) {
        List<Appointment> list = manager.getAllAppointments();
        System.out.println();
        System.out.println("All appointments (" + list.size() + ")");
        printTable(list);
    }

    /** One table layout for every staff list. Senior citizens / PWD are flagged as priority. */
    private static void printTable(List<Appointment> list) {
        if (list.isEmpty()) {
            System.out.println("  None.");
            return;
        }
        System.out.printf("  %-14s %-10s %-6s %-20s %-26s %-18s %s%n",
                "Date", "Session", "Ref", "Resident", "Document", "Status", "Priority");
        for (Appointment a : list) {
            System.out.printf("  %-14s %-10s %-6s %-20s %-26s %-18s %s%n",
                    TimeSlot.formatDate(a.getTimeSlot().getDate()),
                    a.getTimeSlot().getName(),
                    a.getReferenceNo(),
                    shorten(a.getResident().getName(), 20),
                    a.getDocument().getDocumentName(),
                    a.getStatus(),
                    a.getResident().isSeniorOrPWD() ? "Senior/PWD" : "-");
        }
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }

    @Override
    public String getRole() {
        return "Staff";
    }

    @Override
    public void displayMenu() {
        System.out.println();
        System.out.println("=== ADMIN MENU - " + getName() + " ===");
        Ui.option(1, "Today's Appointment Queue");
        Ui.option(2, "All Appointments");
        Ui.option(3, "Reports and Summary");
        Ui.option(0, "Log out");
    }
}
