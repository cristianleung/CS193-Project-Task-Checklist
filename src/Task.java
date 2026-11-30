import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public class Task {
    private final String name;
    private final String description;
    private final int targetMinutes;
    private final boolean weekly;
    private LocalDate dueDate;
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
        this(name, targetMinutes, weekly, dueDate, "");
    }

    public Task(String name, int targetMinutes, boolean weekly, LocalDate dueDate, String description) {
        this.name = name;
        this.targetMinutes = targetMinutes;
        this.weekly = weekly;
        this.dueDate = dueDate;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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

    public void resetForWeek(LocalDate weekStart) {
        if (!isWeekly()) {
            return;
        }

        choreFinished = false;
        loggedMinutes = 0;

        // Move past due dates to the same weekday in the new week.
        if (dueDate != null && dueDate.isBefore(weekStart)) {
            LocalDate dueWeek = dueDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            dueDate = dueDate.plusWeeks(ChronoUnit.WEEKS.between(dueWeek, weekStart));
        }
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