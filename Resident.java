import java.util.List;

/** A barangay resident who books appointments. Extends User (INHERITANCE). */
public class Resident extends User {
    private static final long serialVersionUID = 1L;

    private String address;
    private String contactNumber;
    private int age;
    private boolean seniorOrPWD;

    public Resident(String userId, String name, String password, String address,
                    String contactNumber, int age, boolean seniorOrPWD) {
        super(userId, name, password);
        this.address = requireText(address, "Address");
        this.contactNumber = checkContact(contactNumber);
        this.age = checkAge(age);
        this.seniorOrPWD = seniorOrPWD;
    }

    // ---------- validation helpers ----------

    public static String checkContact(String value) {
        if (value == null || !value.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("Contact number must be exactly 11 digits (e.g., 09171234567).");
        }
        return value.trim();
    }

    public static int checkAge(int value) {
        if (value < 1 || value > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }
        return value;
    }

    // ---------- getters / setters (ENCAPSULATION) ----------

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = requireText(address, "Address");
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = checkContact(contactNumber);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = checkAge(age);
    }

    public boolean isSeniorOrPWD() {
        return seniorOrPWD;
    }

    public void setSeniorOrPWD(boolean seniorOrPWD) {
        this.seniorOrPWD = seniorOrPWD;
    }

    // ---------- behavior ----------

    /** Prints a short list of this resident's appointments (one line each). */
    public void viewAppointments(AppointmentManager manager) {
        List<Appointment> mine = manager.getAppointmentsOf(this);
        if (mine.isEmpty()) {
            System.out.println("  You have no appointments yet.");
            return;
        }
        for (Appointment a : mine) {
            System.out.println("  " + a);
        }
    }

    @Override
    public String getRole() {
        return "Resident";
    }

    @Override
    public void displayMenu() {
        System.out.println();
        System.out.println("=== RESIDENT MENU - " + getName() + " (" + getUserId() + ") ===");
        Ui.option(1, "View Documents, Requirements, & Fees");
        Ui.option(2, "Book a new appointment");
        Ui.option(3, "Manage my appointments");
        Ui.option(0, "Log out");
    }
}
