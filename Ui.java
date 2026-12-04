/** Small helper so every console screen looks the same: plain numbered lists and a "Choose:" prompt. */
public final class Ui {
    /** Prompt used for every numbered choice. */
    public static final String PROMPT = "Choose: ";

    private Ui() {
    }

    /** Example: --- RESIDENT PORTAL --- */
    public static String heading(String title) {
        return "--- " + title.toUpperCase() + " ---";
    }

    /** Prints a blank line and then the heading. */
    public static void printHeading(String title) {
        System.out.println();
        System.out.println(heading(title));
    }

    /** Example:  1. Register */
    public static void option(int number, String text) {
        System.out.println(" " + number + ". " + text);
    }
}
