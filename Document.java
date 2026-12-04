import java.io.Serializable;
import java.util.List;

/**
 * Abstract parent class of every document the barangay issues.
 * Subclasses override fee, requirements and processing time (POLYMORPHISM).
 *
 * NOTE: the fees, requirements and processing days in the subclasses are
 * SAMPLE values. Change them to match your barangay's real policy.
 */
public abstract class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String documentName;
    private String purpose;

    protected Document(String documentName, String purpose) {
        this.documentName = User.requireText(documentName, "Document name");
        setPurpose(purpose);
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getPurpose() {
        return purpose;
    }

    public final void setPurpose(String purpose) {
        this.purpose = User.requireText(purpose, "Purpose");
    }

    public abstract double getFee();

    public abstract List<String> getRequirements();

    public abstract int getProcessingDays();

    /** Prints the document details, requirements and fee. */
    public void displayInfo() {
        System.out.println("  Document        : " + documentName);
        System.out.println("  Fee             : " + (getFee() == 0 ? "FREE" : String.format("PHP %.2f", getFee())));
        System.out.println("  Processing time : " + getProcessingDays()
                + (getProcessingDays() == 1 ? " working day" : " working days"));
        System.out.println("  Requirements    :");
        for (String r : getRequirements()) {
            System.out.println("     - " + r);
        }
    }

    @Override
    public String toString() {
        return documentName;
    }
}
