import calculator.Storage;
import calculator.Task;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;

public class SecurityValidationTest {
    public static void main(String[] args) throws Exception {
        Path home = Files.createTempDirectory("todoapp-security-test");
        System.setProperty("user.home", home.toString());
        Storage storage = new Storage();
        ArrayList<Task> original = new ArrayList<>();
        original.add(new Task("Test task", "Test description", "Study",
                LocalDate.of(2026, 12, 20), Task.Priority.HIGH));
        storage.save(original);
        ArrayList<Task> loaded = storage.load();
        if (loaded.size() != 1 || !"Test task".equals(loaded.get(0).getTitle())) {
            throw new AssertionError("Valid task data did not round-trip.");
        }
        System.out.println("PASS: valid task data saves and loads.");

        boolean rejected = false;
        try {
            new Task("x".repeat(Task.MAX_TITLE_LENGTH + 1), "", "General",
                    LocalDate.now(), Task.Priority.LOW);
        } catch (IllegalArgumentException expected) { rejected = true; }
        if (!rejected) throw new AssertionError("Oversized title was accepted.");
        System.out.println("PASS: oversized title is rejected.");

        Path data = home.resolve(".todoapp_task.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(data))) {
            out.writeObject(new java.util.Date());
        }
        if (!storage.load().isEmpty()) throw new AssertionError("Unexpected serialized class was accepted.");
        System.out.println("PASS: unexpected serialized class is rejected.");
        Files.deleteIfExists(data);
        Files.deleteIfExists(home);
        System.out.println("All security validation tests passed.");
    }
}
