import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TaskStore {
    private static final Path SAVE_FILE = Paths.get("tasks.txt").toAbsolutePath();
    private static final String FORMAT_HEADER = "# ChoreTracker tasks v1";

    public static List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        List<String> lines;
        try {
            lines = Files.readAllLines(SAVE_FILE);
        } catch (NoSuchFileException e) {
            return tasks;
        }

        // Earlier saves had no header, weekly setting, or due date.
        boolean hasHeader = !lines.isEmpty() && lines.get(0).equals(FORMAT_HEADER);
        for (int i = hasHeader ? 1 : 0; i < lines.size(); i++) {
            try {
                tasks.add(readTask(lines.get(i), hasHeader));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException("Invalid task on line " + (i + 1) + ".", e);
            }
        }
        return tasks;
    }

    private static Task readTask(String line, boolean hasHeader) {
        // Keeping the name last lets it contain tabs without breaking the other fields.
        int fieldCount = hasHeader ? 6 : 4;
        String[] fields = line.split("\t", fieldCount);
        if (fields.length != fieldCount || fields[fieldCount - 1].trim().isEmpty()) {
            throw new IllegalArgumentException();
        }

        int target = Integer.parseInt(fields[0]);
        int logged = Integer.parseInt(fields[1]);
        boolean complete = readBoolean(fields[2]);
        if (target < 0 || logged < 0 || logged > target || (target > 0 && complete != (logged == target))) {
            throw new IllegalArgumentException();
        }

        boolean weekly = hasHeader && readBoolean(fields[3]);
        LocalDate dueDate = hasHeader && !fields[4].isEmpty() ? LocalDate.parse(fields[4]) : null;
        Task task = new Task(fields[fieldCount - 1], target, weekly, dueDate);
        if (task.isPracticeGoal()) {
            task.logMinutes(logged);
        } else if (complete) {
            task.finishChore();
        }
        return task;
    }

    private static boolean readBoolean(String value) {
        if (!value.equals("true") && !value.equals("false")) {
            throw new IllegalArgumentException();
        }
        return Boolean.parseBoolean(value);
    }

    public static void save(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(FORMAT_HEADER);
        for (Task task : tasks) {
            LocalDate dueDate = task.getDueDate();
            String date = dueDate == null ? "" : dueDate.toString();
            lines.add(task.getTargetMinutes() + "\t" + task.getLoggedMinutes() + "\t" + task.isComplete() + "\t" + task.isWeekly() + "\t" + date + "\t" + task.getName());
        }

        // Write a temporary file first so a failed write leaves the last save intact.
        Path tempFile = Files.createTempFile(SAVE_FILE.getParent(), "tasks-", ".tmp");
        try {
            Files.write(tempFile, lines);
            try {
                Files.move(tempFile, SAVE_FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}