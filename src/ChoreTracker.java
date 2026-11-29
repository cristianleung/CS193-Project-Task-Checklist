import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChoreTracker {
    public static void main(String[] args) {
        List<Task> tasks = new ArrayList<>();

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                printMenu();
                if (!input.hasNextLine()) {
                    return;
                }

                String choice = input.nextLine().trim();
                switch (choice) {
                    case "1":
                        addTask(input, tasks, false);
                        break;
                    case "2":
                        viewActiveTasks(tasks);
                        break;
                    case "3":
                        finishChore(input, tasks);
                        break;
                    case "4":
                        return;
                    case "5":
                        addTask(input, tasks, true);
                        break;
                    case "6":
                        logPractice(input, tasks);
                        break;
                    default:
                        System.out.println("Choose an option from 1 to 6.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Add chore");
        System.out.println("2. View active tasks");
        System.out.println("3. Finish chore");
        System.out.println("4. Exit");
        System.out.println("5. Add practice goal");
        System.out.println("6. Log practice minutes");
        System.out.print("Choose an option: ");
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
        List<Task> active = new ArrayList<>();
        for (Task task : tasks) {
            if (!task.isComplete()) {
                active.add(task);
            }
        }
        return active;
    }

    private static void viewActiveTasks(List<Task> tasks) {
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
        Task chore = chooseTask(input, tasks, false);
        if (chore != null) {
            chore.finishChore();
            System.out.println("Finished: " + chore.getName());
        }
    }

    private static void logPractice(Scanner input, List<Task> tasks) {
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