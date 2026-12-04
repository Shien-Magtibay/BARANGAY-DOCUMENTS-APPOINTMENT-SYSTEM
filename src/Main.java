import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Barangay Document Appointment System - OOP101 project.
 * Program entry point and console menus.
 * Every menu uses numbered choices and the same layout (see Ui).
 */
public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final FileHandler FILE_HANDLER = new FileHandler("data/barangay_data.ser");
    // Dates are typed like the ones shown on screen (30/NOV/26); 30/11/26 is accepted too.
    private static final DateTimeFormatter DATE_INPUT = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("dd/[MMM][MM]/yy").toFormatter(Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_INPUT = new DateTimeFormatterBuilder()
            .parseCaseInsensitive().appendPattern("[MMM][MM]/yy").toFormatter(Locale.ENGLISH);
    private static AppointmentManager manager;

    public static void main(String[] args) {
        manager = FILE_HANDLER.loadData();
        if (manager == null) {
            manager = new AppointmentManager();
        } else {
            manager.ensureSlots();   // add slots for the coming days
            manager.ensureDefaultStaff();
        }
        save();

        try {
            mainMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
        save();
        System.out.println("\nSaved. Thank you for using the Barangay Document Appointment System!");
    }

    // =========================================================
    //  MAIN MENU
    // =========================================================

    private static void mainMenu() {
        while (true) {
            System.out.println();
            System.out.println("==============================================");
            System.out.println("   BARANGAY DOCUMENT APPOINTMENT SYSTEM");
            System.out.println("==============================================");
            Ui.option(1, "Resident");
            Ui.option(2, "Barangay Staff");
            Ui.option(0, "Exit");
            int choice = choose(2);
            if (choice == 0) {
                return;
            } else if (choice == 1) {
                residentPortal();
            } else {
                staffPortal();
            }
        }
    }

    // =========================================================
    //  RESIDENT SIDE
    // =========================================================

    private static void residentPortal() {
        while (true) {
            Ui.printHeading("Resident Portal");
            Ui.option(1, "Register (new resident)");
            Ui.option(2, "Log in");
            Ui.option(0, "Back");
            int choice = choose(2);
            if (choice == 0) {
                return;
            }
            if (choice == 1) {
                registerResident();
            } else {
                Resident resident = loginResident();
                if (resident != null) {
                    residentMenu(resident);
                }
            }
        }
    }

    private static void registerResident() {
        Ui.printHeading("Registration");
        String name = readValidated("Full name: ", v -> User.requireText(v, "Name"));
        String address = readValidated("Address: ", v -> User.requireText(v, "Address"));
        String contact = readValidated("Contact number (11 digits): ", Resident::checkContact);
        int age = readInt("Age: ", 1, 120);
        boolean priority = readYesNo("Are you a senior citizen or PWD? (y/n): ");
        String password = readValidated("Password (at least 4 characters): ", User::checkPassword);
        try {
            Resident r = manager.registerResident(name, address, contact, age, priority, password);
            save();
            System.out.println("\nRegistration successful!");
            System.out.println("Your Resident ID is: " + r.getUserId() + "  (keep it, you need it to log in)");
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static Resident loginResident() {
        Ui.printHeading("Resident Log In");
        String id = readNonEmpty("Resident ID: ");
        String password = readLine("Password: ");
        try {
            Resident r = manager.loginResident(id, password);
            System.out.println("\nWelcome, " + r.getName() + "!");
            return r;
        } catch (ResidentNotFoundException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    private static void residentMenu(Resident resident) {
        while (true) {
            resident.displayMenu();
            int choice = choose(3);
            switch (choice) {
                case 1:
                    showDocumentCatalog();
                    break;
                case 2:
                    bookAppointment(resident);
                    break;
                case 3:
                    manageAppointments(resident);
                    break;
                default:
                    System.out.println("Logged out.");
                    return;
            }
        }
    }

    private static void showDocumentCatalog() {
        Ui.printHeading("Available Documents");
        for (Document d : manager.getDocumentCatalog()) {
            System.out.println();
            d.displayInfo();
        }
    }

    private static void bookAppointment(Resident resident) {
        Ui.printHeading("Book a New Appointment");
        List<Document> catalog = manager.getDocumentCatalog();
        for (int i = 0; i < catalog.size(); i++) {
            Document d = catalog.get(i);
            Ui.option(i + 1, String.format("%-26s %s", d.getDocumentName(),
                    d.getFee() == 0 ? "FREE" : String.format("PHP %.2f", d.getFee())));
        }
        Ui.option(0, "Back");
        int choice = readInt("Which document do you need? ", 0, catalog.size());
        if (choice == 0) {
            return;
        }

        System.out.println();
        catalog.get(choice - 1).displayInfo();
        String purpose = readValidated("\nPurpose of the document (e.g., employment): ",
                v -> User.requireText(v, "Purpose"));
        Document document = manager.createDocument(choice, purpose);

        try {
            manager.checkNoDuplicate(resident, document);
        } catch (DuplicateAppointmentException e) {
            System.out.println(e.getMessage());
            return;
        }

        TimeSlot slot = pickSlot(null);
        if (slot == null) {
            return;
        }
        try {
            manager.checkSlotAvailable(resident, slot, null);   // early warning, before asking to confirm
        } catch (SlotFullException | SlotUnavailableException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.println("\nYou chose: " + document.getDocumentName() + " on " + slot.getLabel());
        if (!readYesNo("Confirm booking? (y/n): ")) {
            System.out.println("Booking cancelled.");
            return;
        }
        try {
            Appointment a = manager.bookAppointment(resident, document, slot);
            save();
            System.out.println("\nAppointment booked!");
            a.displayInfo();
            System.out.println("\nKeep your reference number. Please bring the required documents"
                    + " and pay the fee (if any) at the barangay hall.");
        } catch (SlotFullException | SlotUnavailableException | DuplicateAppointmentException e) {
            System.out.println(e.getMessage());
            System.out.println("Nothing was booked. Please try again and choose another slot.");
        }
    }

    /**
     * Lets the user choose a date (Monday to Friday, within one week), then Morning or Afternoon.
     * Returns null when the user goes back.
     * @param exclude a slot to leave out of the lists (the current slot when rescheduling), or null
     */
    private static TimeSlot pickSlot(TimeSlot exclude) {
        List<LocalDate> dates = manager.getAvailableDates(exclude);
        if (dates.isEmpty()) {
            System.out.println("Sorry, there are no available slots right now.");
            return null;
        }
        System.out.println("\nAvailable dates:");
        for (int i = 0; i < dates.size(); i++) {
            Ui.option(i + 1, TimeSlot.formatDate(dates.get(i)) + " - "
                    + slotCount(manager.getRemainingOn(dates.get(i), exclude)));
        }
        Ui.option(0, "Back");
        System.out.println();
        int d = readInt("Choose a date: ", 0, dates.size());
        if (d == 0) {
            return null;
        }

        LocalDate date = dates.get(d - 1);
        List<TimeSlot> slots = manager.getAvailableSlots(date, exclude);
        System.out.println("\nAvailable Timeslot on " + TimeSlot.formatShortDate(date));
        for (int i = 0; i < slots.size(); i++) {
            Ui.option(i + 1, slots.get(i).getSessionLabel() + " - " + slotCount(slots.get(i).getRemaining()));
        }
        Ui.option(0, "Back");
        System.out.println();
        int t = readInt("Choose a timeslot: ", 0, slots.size());
        return t == 0 ? null : slots.get(t - 1);
    }

    /** Example: 3 slots (places left). */
    private static String slotCount(int left) {
        return left + (left == 1 ? " slot" : " slots");
    }

    /** One screen for everything a resident does with an existing appointment. */
    private static void manageAppointments(Resident resident) {
        while (true) {
            System.out.println("\n-----My Appointments-----");
            if (manager.getAppointmentsOf(resident).isEmpty()) {
                System.out.println("You have no appointments yet.");
                return;
            }
            resident.viewAppointments(manager);
            System.out.println("\nActions: 1. Track  2. Reschedule  3. Cancel  0. Back\n");
            int action = choose(3);
            if (action == 0) {
                return;
            }
            Appointment a = askAppointment(resident);
            if (a == null) {
                continue;
            }
            if (action == 1) {
                System.out.println();
                a.displayInfo();
            } else if (action == 2) {
                rescheduleAppointment(resident, a);
            } else {
                cancelAppointment(resident, a);
            }
        }
    }

    /** Asks for a reference number and returns the resident's own appointment, or null. */
    private static Appointment askAppointment(Resident resident) {
        String ref = readNonEmpty("Reference number: ");
        try {
            return manager.searchResidentAppointment(ref, resident);
        } catch (AppointmentNotFoundException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    private static void rescheduleAppointment(Resident resident, Appointment a) {
        if (!a.canResidentModify(LocalDate.now())) {
            System.out.println(a.getReferenceNo() + " can no longer be rescheduled"
                    + " (only Pending appointments, before their date).");
            return;
        }
        System.out.println("\nCurrent schedule: " + a.getTimeSlot().getLabel());
        TimeSlot slot = pickSlot(a.getTimeSlot());
        if (slot == null) {
            return;
        }
        try {
            manager.rescheduleAppointment(resident, a, slot);
            save();
            System.out.println("\nRescheduled! New schedule: " + slot.getLabel());
        } catch (SlotFullException | SlotUnavailableException | IllegalStateException
                 | IllegalArgumentException e) {
            System.out.println(e.getMessage());
            System.out.println("Your appointment was not changed (still " + a.getTimeSlot().getLabel() + ").");
        }
    }

    private static void cancelAppointment(Resident resident, Appointment a) {
        if (!a.canResidentModify(LocalDate.now())) {
            System.out.println(a.getReferenceNo() + " can no longer be cancelled"
                    + " (only Pending appointments, before their date).");
            return;
        }
        if (!readYesNo("Cancel " + a.getReferenceNo() + "? (y/n): ")) {
            System.out.println("Nothing was cancelled.");
            return;
        }
        try {
            manager.cancelAppointment(resident, a);
            save();
            System.out.println("Appointment " + a.getReferenceNo() + " was cancelled. Its slot is open again.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // =========================================================
    //  STAFF SIDE
    // =========================================================

    private static void staffPortal() {
        Ui.printHeading("Staff Log In");
        String id = readNonEmpty("Staff ID: ");
        String password = readLine("Password: ");
        BarangayStaff staff = manager.loginStaff(id, password);
        if (staff == null) {
            System.out.println("Invalid staff ID or password.");
            return;
        }
        System.out.println("\nWelcome, " + staff.getName() + "!");

        while (true) {
            staff.displayMenu();
            int choice = choose(3);
            switch (choice) {
                case 1:
                    appointmentList(staff, true);
                    break;
                case 2:
                    appointmentList(staff, false);
                    break;
                case 3:
                    reportsMenu();
                    break;
                default:
                    System.out.println("Logged out.");
                    return;
            }
        }
    }

    /** Shows today's queue or all appointments, with the same actions on both screens. */
    private static void appointmentList(BarangayStaff staff, boolean todayOnly) {
        while (true) {
            if (todayOnly) {
                staff.viewDailyList(manager, LocalDate.now());
            } else {
                staff.viewAll(manager);
            }
            System.out.println("\nActions: 1. Search  2. Update status  0. Back\n");
            int action = choose(2);
            if (action == 0) {
                return;
            }
            if (action == 1) {
                searchAppointment();
            } else {
                updateStatus(staff);
            }
        }
    }

    private static void searchAppointment() {
        String ref = readNonEmpty("Reference number: ");
        try {
            System.out.println();
            manager.searchByReference(ref).displayInfo();
        } catch (AppointmentNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void updateStatus(BarangayStaff staff) {
        String ref = readNonEmpty("Reference number: ");
        try {
            Appointment a = manager.searchByReference(ref);
            System.out.println();
            a.displayInfo();

            AppointmentStatus[] choices = AppointmentStatus.staffChoices();
            System.out.println("\nSet the new status:");
            for (int i = 0; i < choices.length; i++) {
                Ui.option(i + 1, choices[i].toString());
            }
            Ui.option(0, "Back");
            int c = choose(choices.length);
            if (c == 0) {
                return;
            }
            staff.updateStatus(manager, ref, choices[c - 1]);
            save();
            System.out.println("Status updated to: " + a.getStatus());
        } catch (AppointmentNotFoundException | IllegalStateException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void reportsMenu() {
        while (true) {
            Ui.printHeading("Reports and Summary");
            Ui.option(1, "Daily report");
            Ui.option(2, "Monthly report");
            Ui.option(0, "Back");
            int choice = choose(2);
            if (choice == 0) {
                return;
            }
            if (choice == 1) {
                System.out.println(manager.generateDailyReport(
                        readDate("Report date (e.g., 30/NOV/26, Enter = today): ")));
            } else {
                System.out.println(manager.generateMonthlyReport(
                        readMonth("Month (e.g., NOV/26, Enter = this month): ")));
            }
        }
    }

    // =========================================================
    //  INPUT HELPERS
    // =========================================================

    /** Asks for a number from 0 to max. */
    private static int choose(int max) {
        return readInt(Ui.PROMPT, 0, max);
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  Input cannot be blank.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int value = Integer.parseInt(s);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt).toLowerCase();
            if (s.equals("y") || s.equals("yes")) {
                return true;
            }
            if (s.equals("n") || s.equals("no")) {
                return false;
            }
            System.out.println("  Please type y or n.");
        }
    }

    /** Keeps asking until the checker accepts the input (the checker throws IllegalArgumentException). */
    private static String readValidated(String prompt, Function<String, String> checker) {
        while (true) {
            String s = readLine(prompt);
            try {
                return checker.apply(s);
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(s, DATE_INPUT);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date. Use the format dd/MMM/yy (e.g., 30/NOV/26).");
            }
        }
    }

    private static YearMonth readMonth(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(s, MONTH_INPUT);
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid month. Use the format MMM/yy (e.g., NOV/26).");
            }
        }
    }

    private static void save() {
        try {
            FILE_HANDLER.saveData(manager);
        } catch (IOException e) {
            System.out.println("Warning: could not save data (" + e.getMessage() + ")");
        }
    }
}
