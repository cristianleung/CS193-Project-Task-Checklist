public class Task {
    private final String name;
    private final int targetMinutes;
    private int loggedMinutes;
    private boolean choreFinished;

    // A target of zero identifies a chore. Practice targets are positive.
    public Task(String name, int targetMinutes) {
        this.name = name;
        this.targetMinutes = targetMinutes;
    }

    public String getName() {
        return name;
    }

    public boolean isPracticeGoal() {
        return targetMinutes > 0;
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
        if (isPracticeGoal()) {
            return name + " (" + loggedMinutes + "/" + targetMinutes + " min)";
        }
        return name;
    }
}