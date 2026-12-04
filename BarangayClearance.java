import java.util.Arrays;
import java.util.List;

/** Barangay Clearance (sample fee and requirements). */
public class BarangayClearance extends Document {
    private static final long serialVersionUID = 1L;

    public BarangayClearance(String purpose) {
        super("Barangay Clearance", purpose);
    }

    @Override
    public double getFee() {
        return 100.00;
    }

    @Override
    public List<String> getRequirements() {
        return Arrays.asList(
                "Valid government-issued ID",
                "Proof of residency (e.g., cedula / community tax certificate)",
                "Recent 1x1 or 2x2 photo");
    }

    @Override
    public int getProcessingDays() {
        return 1;
    }
}
