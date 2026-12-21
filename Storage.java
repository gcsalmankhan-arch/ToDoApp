package calculator;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Set;

/** Local persistence with a restrictive deserialization allowlist. */
public class Storage {
    private static final long MAX_FILE_BYTES = 1_048_576L;
    private static final long MAX_OBJECT_REFERENCES = 10_000L;
    private static final long MAX_ARRAY_LENGTH = 10_000L;
    private final Path file;

    public Storage() {
        String home = System.getProperty("user.home");
        file = Path.of(home, ".todoapp_task.dat");
    }

    public ArrayList<Task> load() {
        if (!Files.exists(file)) return new ArrayList<>();
        try {
            long size = Files.size(file);
            if (size <= 0 || size > MAX_FILE_BYTES) {
                throw new IOException("Task data file has an invalid size.");
            }
            try (InputStream input = Files.newInputStream(file);
                 ObjectInputStream objects = new ObjectInputStream(input)) {
                objects.setObjectInputFilter(Storage::filterSerializedClass);
                Object value = objects.readObject();
                if (!(value instanceof ArrayList<?>)) {
                    throw new IOException("Unexpected task data format.");
                }
                ArrayList<Task> result = new ArrayList<>();
                for (Object item : (ArrayList<?>) value) {
                    if (!(item instanceof Task)) throw new IOException("Unexpected object in task data.");
                    Task task = (Task) item;
                    if (!task.hasValidData()) throw new IOException("Invalid task data found.");
                    result.add(task);
                }
                return result;
            }
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            System.err.println("Unable to load saved tasks: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    private static ObjectInputFilter.Status filterSerializedClass(ObjectInputFilter.FilterInfo info) {
        if (info.depth() > 10 || info.references() > MAX_OBJECT_REFERENCES
                || info.streamBytes() > MAX_FILE_BYTES || info.arrayLength() > MAX_ARRAY_LENGTH) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> type = info.serialClass();
        if (type == null) return ObjectInputFilter.Status.UNDECIDED;
        if (type.isArray()) {
            Class<?> component = type.getComponentType();
            return (component.isPrimitive() || component == Object.class)
                    ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
        }
        String name = type.getName();
        if (name.equals("calculator.Task") || name.equals("calculator.Task$Priority")
                || name.equals("java.util.ArrayList") || name.equals("java.time.Ser") || name.equals("java.time.LocalDate")
                || name.equals("java.lang.Enum")) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }

    public void save(ArrayList<Task> tasks) {
        if (tasks == null || tasks.size() > MAX_ARRAY_LENGTH) {
            System.err.println("Unable to save tasks: invalid task list.");
            return;
        }
        for (Task task : tasks) {
            if (task == null || !task.hasValidData()) {
                System.err.println("Unable to save tasks: invalid task data.");
                return;
            }
        }

        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream objects = new ObjectOutputStream(Files.newOutputStream(temp))) {
                objects.writeObject(tasks);
            }
            restrictFilePermissions(temp);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            restrictFilePermissions(file);
        } catch (IOException ex) {
            System.err.println("Unable to save tasks: " + ex.getMessage());
            try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }

    private static void restrictFilePermissions(Path path) {
        try {
            Set<PosixFilePermission> permissions = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(path, permissions);
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows and filesystems without POSIX permissions use their platform defaults.
        }
    }
}
