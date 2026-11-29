import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChoreTracker {
    public static void main(String[] args) {
        List<Task> tasks = new ArrayList<>();

        try (Scanner input = new Scanner(System.in)) {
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
                        viewActiveTasks(tasks);
                        break;
                    case "3":
                        finishChore(input, tasks);
                        break;
                    case "4":
                        logPractice(input, tasks);
                        break;
                    case "5":
                        return;
                    default:
                        System.out.println("Choose an option from 1 to 5.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Chore and Practice Tracker ===\n");
        System.out.println("1. Create task");
        System.out.println("2. View active tasks");
        System.out.println("3. Finish chore");
        System.out.println("4. Log practice minutes");
        System.out.println("5. Exit");
        System.out.print("\nChoose an option: ");
    }

    private static void clearScreen() {
        String terminal = System.getenv("TERM");
        boolean supportsAnsi = (terminal != null && !terminal.equals("dumb")) || System.getenv("WT_SESSION") != null;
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

    private static void chooseTaskType(Scanner input, List<Task> tasks) {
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

    private static void addTask(Scanner input, List<Task> tasks, boolean practiceGoal) {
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

        tasks.add(new Task(name, targetMinutes));
        System.out.println("Added: " + name);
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

    private static void viewActiveTasks(List<Task> tasks) {
        System.out.println("=== Active tasks ===\n");
        List<Task> active = activeTasks(tasks);
        if (active.isEmpty()) {
            System.out.println("No active tasks.");
            return;
        }
        printTasks(active);
    }

    private static void printTasks(List<Task> tasks) {
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
    }

    private static void finishChore(Scanner input, List<Task> tasks) {
        System.out.println("=== Finish chore ===\n");
        Task chore = chooseTask(input, tasks, false);
        if (chore != null) {
            chore.finishChore();
            System.out.println("Finished: " + chore.getName());
        }
    }

    private static void logPractice(Scanner input, List<Task> tasks) {
        System.out.println("=== Log practice minutes ===\n");
        Task goal = chooseTask(input, tasks, true);
        if (goal == null) {
            return;
        }

        int minutes = readPositiveNumber(input, "Minutes practiced: ");
        if (minutes == 0) {
            return;
        }

        goal.logMinutes(minutes);
        System.out.println("Progress: " + goal);
        if (goal.isComplete()) {
            System.out.println("Goal complete: " + goal.getName());
        }
    }

    private static Task chooseTask(Scanner input, List<Task> tasks, boolean practiceGoal) {
        // Show only the task type this action can change.
        List<Task> choices = new ArrayList<>();
        for (Task task : activeTasks(tasks)) {
            if (task.isPracticeGoal() == practiceGoal) {
                choices.add(task);
            }
        }

        if (choices.isEmpty()) {
            System.out.println(practiceGoal ? "No active practice goals." : "No active chores.");
            return null;
        }

        printTasks(choices);
        System.out.println();
        int number = readPositiveNumber(input, practiceGoal ? "Goal number: " : "Chore number: ");
        if (number == 0) {
            return null;
        }
        if (number > choices.size()) {
            System.out.println("Choose one of the listed numbers.");
            return null;
        }
        return choices.get(number - 1);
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