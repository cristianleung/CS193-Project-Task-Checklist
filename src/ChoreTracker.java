import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChoreTracker {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            List<Task> tasks = TaskStore.load();

            // Show the menu again after each action.
            while (true) {
                printMenu();
                if (!input.hasNextLine()) {
                    return;
                }

                String choice = input.nextLine().trim();
                clearScreen();
                switch (choice) {
                    case "1":
                        chooseTaskType(input, tasks);
                        break;
                    case "2":
                        viewActiveTasks(input, tasks);
                        break;
                    case "3":
                        finishTask(input, tasks);
                        break;
                    case "4":
                        return;
                    default:
                        System.out.println("Choose an option from 1 to 4.");
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load or save tasks.txt: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Chore and Practice Tracker ===\n");
        System.out.println("1. Create task");
        System.out.println("2. View active tasks");
        System.out.println("3. Finish task");
        System.out.println("4. Exit");
        System.out.print("\nChoose an option: ");
    }

    private static void clearScreen() {
        String terminal = System.getenv("TERM");
        boolean supportsAnsi = (terminal != null && !terminal.equals("dumb"))
                || System.getenv("WT_SESSION") != null;
        if (System.console() != null && supportsAnsi) {
            System.out.print("\033[2J\033[H");
            System.out.flush();
        } else {
            // Clears the screen with spaces.
            for (int i = 0; i < 40; i++) {
                System.out.println();
            }
        }
    }

    private static void chooseTaskType(Scanner input, List<Task> tasks) throws IOException {
        System.out.println("=== Create task ===\n");
        System.out.println("1. Chore");
        System.out.println("2. Practice goal");
        System.out.println("0. Back");
        System.out.print("\nChoose a task type: ");
        if (!input.hasNextLine()) {
            return;
        }

        String choice = input.nextLine().trim();
        clearScreen();
        switch (choice) {
            case "1":
                System.out.println("=== New chore ===\n");
                addTask(input, tasks, false);
                break;
            case "2":
                System.out.println("=== New practice goal ===\n");
                addTask(input, tasks, true);
                break;
            case "0":
                break;
            default:
                System.out.println("Choose 1 or 2 to create a task, or 0 to go back.");
        }
    }

    private static void addTask(Scanner input, List<Task> tasks, boolean practiceGoal) throws IOException {
        System.out.print(practiceGoal ? "Practice goal name: " : "Chore name: ");
        if (!input.hasNextLine()) {
            return;
        }

        String name = input.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Enter a task name.");
            return;
        }

        // Chores use zero because only practice goals have a time target.
        int targetMinutes = 0;
        if (practiceGoal) {
            targetMinutes = readPositiveNumber(input, "Target minutes: ");
            if (targetMinutes == 0) {
                return;
            }
        }

        Boolean weekly = askWeeklyRepeat(input);
        if (weekly == null) {
            return;
        }

        // A blank response leaves the task without a due date.
        LocalDate dueDate = null;
        while (true) {
            System.out.print("Due date (YYYY-MM-DD, or Enter to skip): ");
            if (!input.hasNextLine()) {
                return;
            }

            String date = input.nextLine().trim();
            if (date.isEmpty()) {
                break;
            }

            try {
                dueDate = LocalDate.parse(date);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Enter a valid date like 2026-12-01, or press Enter to skip.");
            }
        }

        System.out.print("Description (or Enter to skip): ");
        if (!input.hasNextLine()) {
            return;
        }
        String description = input.nextLine().trim();

        tasks.add(new Task(name, targetMinutes, weekly, dueDate, description));
        TaskStore.save(tasks);
        System.out.println("Added: " + name);
    }

    private static Boolean askWeeklyRepeat(Scanner input) {
        while (true) {
            System.out.print("Repeat weekly? (y/n): ");
            if (!input.hasNextLine()) {
                // Cancel creation if input ends before the user chooses.
                return null;
            }

            String answer = input.nextLine().trim();
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Enter y for yes or n for no.");
        }
    }

    private static List<Task> activeTasks(List<Task> tasks) {
        // Keep finished tasks in memory and show only unfinished ones.
        List<Task> active = new ArrayList<>();
        for (Task task : tasks) {
            if (!task.isComplete()) {
                active.add(task);
            }
        }
        return active;
    }

    private static void viewActiveTasks(Scanner input, List<Task> tasks) {
        System.out.println("=== View active tasks ===\n");
        System.out.println("1. All");
        System.out.println("2. Chores");
        System.out.println("3. Practice");
        System.out.println("0. Back");
        System.out.print("\nChoose a view: ");
        if (!input.hasNextLine()) {
            return;
        }

        String choice = input.nextLine().trim();
        clearScreen();

        // Filter a separate list so Finish task can still show all active tasks.
        List<Task> active = activeTasks(tasks);
        switch (choice) {
            case "1":
                break;
            case "2":
                active.removeIf(Task::isPracticeGoal);
                break;
            case "3":
                active.removeIf(task -> !task.isPracticeGoal());
                break;
            case "0":
                return;
            default:
                System.out.println("Choose 1, 2, or 3 to view tasks, or 0 to go back.");
                return;
        }

        System.out.println("=== Active tasks ===\n");
        if (active.isEmpty()) {
            System.out.println("No active tasks in this view.");
            return;
        }
        printTasks(active);
    }

    private static void printTasks(List<Task> tasks) {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            LocalDate dueDate = task.getDueDate();
            String label = task.toString();
            if (dueDate != null) {
                label += " | Due " + dueDate;
                // A task can still be finished on its due date.
                if (dueDate.isBefore(today)) {
                    label += " [OVERDUE]";
                }
            }
            System.out.println((i + 1) + ". " + label);
            if (!task.getDescription().isEmpty()) {
                System.out.println("   " + task.getDescription());
            }
        }
    }

    private static void finishTask(Scanner input, List<Task> tasks) throws IOException {
        System.out.println("=== Finish task ===\n");
        List<Task> choices = activeTasks(tasks);
        if (choices.isEmpty()) {
            System.out.println("No active tasks.");
            return;
        }

        printTasks(choices);
        System.out.println();
        int number = readPositiveNumber(input, "Task number: ");
        if (number == 0) {
            return;
        }
        if (number > choices.size()) {
            System.out.println("Choose one of the listed numbers.");
            return;
        }

        Task task = choices.get(number - 1);
        // Practice goals finish only after enough minutes are logged.
        if (task.isPracticeGoal()) {
            logPractice(input, task, tasks);
        } else {
            task.finishChore();
            TaskStore.save(tasks);
            System.out.println("Finished: " + task.getName());
        }
    }

    private static void logPractice(Scanner input, Task goal, List<Task> tasks) throws IOException {
        int minutes = readPositiveNumber(input, "Minutes practiced: ");
        if (minutes == 0) {
            return;
        }

        goal.logMinutes(minutes);
        TaskStore.save(tasks);
        System.out.println("Progress: " + goal);
        if (goal.isComplete()) {
            System.out.println("Goal complete: " + goal.getName());
        }
    }

    private static int readPositiveNumber(Scanner input, String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            return 0;
        }

        // Return zero when the input is invalid or missing.
        int number;
        try {
            number = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            number = 0;
        }

        if (number < 1) {
            System.out.println("Enter a positive whole number.");
            return 0;
        }
        return number;
    }
}