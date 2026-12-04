import java.util.Arrays;
import java.util.List;

/** Certificate of Indigency (sample fee and requirements). */
public class CertificateOfIndigency extends Document {
    private static final long serialVersionUID = 1L;

    public CertificateOfIndigency(String purpose) {
        super("Certificate of Indigency", purpose);
    }

    @Override
    public double getFee() {
        return 0.00;
    }

    @Override
    public List<String> getRequirements() {
        return Arrays.asList(
                "Valid government-issued ID",
                "Proof of residency",
                "Letter or supporting paper showing the purpose (e.g., medical, scholarship)");
    }

    @Override
    public int getProcessingDays() {
        return 2;
    }
}
