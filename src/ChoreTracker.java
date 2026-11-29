import java.util.ArrayList;
import java.util.Scanner;

public class ChoreTracker {
    public static void main(String[] args) {
        ArrayList<String> chores = new ArrayList<>();

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                printMenu();
                if (!input.hasNextLine()) {
                    return;
                }

                String choice = input.nextLine().trim();
                switch (choice) {
                    case "1":
                        addChore(input, chores);
                        break;
                    case "2":
                        printChores(chores);
                        break;
                    case "3":
                        finishChore(input, chores);
                        break;
                    case "4":
                        return;
                    default:
                        System.out.println("Choose an option from 1 to 4.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Add chore");
        System.out.println("2. View active chores");
        System.out.println("3. Finish chore");
        System.out.println("4. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addChore(Scanner input, ArrayList<String> chores) {
        System.out.print("Chore name: ");
        if (!input.hasNextLine()) {
            return;
        }

        String name = input.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Enter a chore name.");
            return;
        }

        chores.add(name);
        System.out.println("Added: " + name);
    }

    private static void printChores(ArrayList<String> chores) {
        if (chores.isEmpty()) {
            System.out.println("No active chores.");
            return;
        }

        for (int i = 0; i < chores.size(); i++) {
            System.out.println((i + 1) + ". " + chores.get(i));
        }
    }

    private static void finishChore(Scanner input, ArrayList<String> chores) {
        printChores(chores);
        if (chores.isEmpty()) {
            return;
        }

        System.out.print("Chore number: ");
        if (!input.hasNextLine()) {
            return;
        }

        int number;
        try {
            number = Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Enter a whole number.");
            return;
        }

        if (number < 1 || number > chores.size()) {
            System.out.println("Choose one of the listed chore numbers.");
            return;
        }

        String finished = chores.remove(number - 1);
        System.out.println("Finished: " + finished);
    }
}