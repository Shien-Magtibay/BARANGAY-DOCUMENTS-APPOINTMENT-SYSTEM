import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Saves and loads the whole system to/from one file using Java serialization. */
public class FileHandler {
    private final Path path;

    public FileHandler(String filePath) {
        this.path = Paths.get(filePath);
    }

    /** Writes to a temporary file first, so a crash cannot corrupt the old data. */
    public void saveData(AppointmentManager manager) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Paths.get(path.toString() + ".tmp");
        try (OutputStream out = Files.newOutputStream(temp);
             ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(manager);
        }
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Returns the saved system, or null when there is no (readable) save file. */
    public AppointmentManager loadData() {
        if (!Files.exists(path)) {
            return null;
        }
        try (InputStream in = Files.newInputStream(path);
             ObjectInputStream ois = new ObjectInputStream(in)) {
            return (AppointmentManager) ois.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Warning: could not read the save file (" + e.getMessage()
                    + "). Starting with empty data.");
            keepBackup();
            return null;
        }
    }

    /** Keeps an unreadable file as .bak so a new save does not overwrite it. */
    private void keepBackup() {
        try {
            Path backup = Paths.get(path.toString() + ".bak");
            Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("The old file was kept as " + backup + ".");
        } catch (IOException ignored) {
            // nothing more can be done; the program continues with empty data
        }
    }
}
