import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class TaskStore {
    private static final Path SAVE_FILE = Paths.get("tasks.txt").toAbsolutePath();
    private static final String PREVIOUS_HEADER = "# ChoreTracker tasks v1";
    private static final String PREVIOUS_WEEK_HEADER = "# ChoreTracker tasks v2\t";
    private static final String WEEK_HEADER = "# ChoreTracker tasks v3\t";

    // Capture the week at launch so it stays consistent until the next restart.
    private static final LocalDate CURRENT_WEEK =
            LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    public static List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        List<String> lines;
        try {
            lines = Files.readAllLines(SAVE_FILE);
        } catch (NoSuchFileException e) {
            return tasks;
        }

        String firstLine = lines.isEmpty() ? "" : lines.get(0);
        boolean hasDescription = firstLine.startsWith(WEEK_HEADER);
        boolean hasSavedWeek = hasDescription || firstLine.startsWith(PREVIOUS_WEEK_HEADER);
        boolean hasHeader = hasSavedWeek || firstLine.equals(PREVIOUS_HEADER);
        LocalDate savedWeek = hasSavedWeek ? readSavedWeek(firstLine) : CURRENT_WEEK;

        for (int i = hasHeader ? 1 : 0; i < lines.size(); i++) {
            try {
                tasks.add(readTask(lines.get(i), hasHeader, hasDescription));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException("Invalid task on line " + (i + 1) + ".", e);
            }
        }

        if (savedWeek.isBefore(CURRENT_WEEK)) {
            for (Task task : tasks) {
                task.resetForWeek(CURRENT_WEEK);
            }
            // Save the new week immediately so the reset happens once.
            save(tasks);
        } else if (!hasSavedWeek && !tasks.isEmpty()) {
            // Start tracking the week for older saves without changing their progress.
            save(tasks);
        }
        return tasks;
    }

    private static LocalDate readSavedWeek(String header) throws IOException {
        LocalDate weekStart;
        try {
            weekStart = LocalDate.parse(header.substring(header.indexOf('\t') + 1));
        } catch (DateTimeParseException e) {
            throw new IOException("Invalid week-start date on line 1.", e);
        }
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IOException("The saved week must start on a Monday.");
        }
        return weekStart;
    }

    private static Task readTask(String line, boolean hasHeader, boolean hasDescription) {
        // Keeping the name last lets it contain tabs without breaking the other fields.
        int fieldCount = hasHeader ? 6 : 4;
        if (hasDescription) {
            fieldCount++;
        }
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
        String description = hasDescription
                ? new String(Base64.getDecoder().decode(fields[5]), StandardCharsets.UTF_8)
                : "";
        Task task = new Task(fields[fieldCount - 1], target, weekly, dueDate, description);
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
        lines.add(WEEK_HEADER + CURRENT_WEEK);
        for (Task task : tasks) {
            LocalDate dueDate = task.getDueDate();
            String date = dueDate == null ? "" : dueDate.toString();
            // Encoding keeps tabs in descriptions from being read as field separators.
            String description = Base64.getEncoder()
                    .encodeToString(task.getDescription().getBytes(StandardCharsets.UTF_8));
            lines.add(task.getTargetMinutes() + "\t" + task.getLoggedMinutes() + "\t"
                    + task.isComplete() + "\t" + task.isWeekly() + "\t" + date + "\t"
                    + description + "\t" + task.getName());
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