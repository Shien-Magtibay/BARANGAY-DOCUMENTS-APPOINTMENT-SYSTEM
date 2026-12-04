import java.util.Arrays;
import java.util.List;

/** Certificate of Residency (sample fee and requirements). */
public class CertificateOfResidency extends Document {
    private static final long serialVersionUID = 1L;

    public CertificateOfResidency(String purpose) {
        super("Certificate of Residency", purpose);
    }

    @Override
    public double getFee() {
        return 50.00;
    }

    @Override
    public List<String> getRequirements() {
        return Arrays.asList(
                "Valid government-issued ID",
                "Proof of residency (e.g., utility bill or lease contract)");
    }

    @Override
    public int getProcessingDays() {
        return 1;
    }
}
