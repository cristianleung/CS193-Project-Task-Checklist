import java.time.LocalDate;

public class Task {
    private final String name;
    private final int targetMinutes;
    private final boolean weekly;
    private final LocalDate dueDate;
    private int loggedMinutes;
    private boolean choreFinished;

    public Task(String name, int targetMinutes) {
        this(name, targetMinutes, false);
    }

    // A target of zero identifies a chore. Practice targets are positive.
    public Task(String name, int targetMinutes, boolean weekly) {
        this(name, targetMinutes, weekly, null);
    }

    public Task(String name, int targetMinutes, boolean weekly, LocalDate dueDate) {
        this.name = name;
        this.targetMinutes = targetMinutes;
        this.weekly = weekly;
        this.dueDate = dueDate;
    }

    public String getName() {
        return name;
    }

    public int getTargetMinutes() {
        return targetMinutes;
    }

    public int getLoggedMinutes() {
        return loggedMinutes;
    }

    public boolean isPracticeGoal() {
        return targetMinutes > 0;
    }

    public boolean isWeekly() {
        return weekly;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isComplete() {
        if (isPracticeGoal()) {
            return loggedMinutes >= targetMinutes;
        }
        return choreFinished;
    }

    public void finishChore() {
        choreFinished = true;
    }

    public void logMinutes(int minutes) {
        loggedMinutes += Math.min(minutes, targetMinutes - loggedMinutes);
    }

    @Override
    public String toString() {
        String label = name;
        if (isPracticeGoal()) {
            label += " (" + loggedMinutes + "/" + targetMinutes + " min)";
        }
        return isWeekly() ? label + " [Weekly]" : label;
    }
}