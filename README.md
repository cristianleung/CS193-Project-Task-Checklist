# Weekly Chore and Practice Tracker

A Java terminal app for tracking chores and logging practice minutes toward instrument goals.

## The Problem

I wanted one place to keep track of my chores and music practice. I can check off a chore in one step, but I usually practice in shorter sessions across the week. This app lets me add up those sessions and brings back recurring tasks each week.

## How It Works

### MVP Scope

- Add chores and practice goals, with an option to repeat them weekly.
- View active tasks, including minutes logged toward each practice goal.
- Mark chores complete and hide them from the active list.
- Log practice minutes and hide a goal when its target is reached.
- Save and reload the checklist. On launch in a new week, reset completion and practice minutes for weekly tasks.

Choose **Finish task** to check off a chore or log minutes toward a practice goal. The app saves after each change. When it starts in a new week, it brings back finished weekly chores, resets weekly practice minutes to zero, and moves past weekly due dates to the same weekday in the new week. One-time tasks keep their progress.

Tasks can also have an optional due date and description. The active list shows `[OVERDUE]` for tasks past their due date and displays descriptions under task names. You can filter the list to show all active tasks, just chores, or just practice goals.

![System diagram showing the terminal menu, checklist, local save file, and weekly reset](docs/diagram.png)

The [Eisenhower matrix](docs/eisenhower-matrix.md) shows the original MVP and roadmap.

## Tech Stack

- Java and JDK 21.
- `Scanner` and `ArrayList` for terminal input and the task list.
- `java.time` for due dates and week calculations.
- `java.nio.file` for saving and loading a local `tasks.txt` file.

## Project Structure

- `src/ChoreTracker.java` handles the terminal menus.
- `src/Task.java` stores each task and its progress.
- `src/TaskStore.java` handles saving, loading, and weekly resets.
- `docs/` contains the system diagram and Eisenhower matrix.

## Setup

Install Git and a JDK such as JDK 21. Check that `git --version`, `java -version`, and `javac -version` work in your terminal. Then run the following commands.

```sh
git clone https://github.com/cristianleung/CS193-Project-Task-Checklist.git
cd CS193-Project-Task-Checklist
javac src/Task.java src/TaskStore.java src/ChoreTracker.java
java -cp src ChoreTracker
```

Run the app from the repo folder so it uses the same `tasks.txt` each time.

## Usage Example

1. With a fresh checklist, choose `1` for **Create task**, then `2` for **Practice goal**.
2. Enter `Piano practice`, set the target to `60` minutes, and enter `y` to repeat weekly.
3. Press Enter to skip the due date. Enter `Practice scales and chord changes` for the description.
4. Choose `3` for **Finish task**, select task `1`, and enter `20` minutes.

After you log the session, the app shows your progress.

```text
Progress: Piano practice (20/60 min) [Weekly]
```

Exit with `4`, run `java -cp src ChoreTracker` again, and choose `2` for **View active tasks**, then `3` for **Practice**. The app shows your saved minutes and description.

```text
1. Piano practice (20/60 min) [Weekly]
   Practice scales and chord changes
```

## Roadmap

- [x] Add optional task descriptions and due dates.
- [ ] Add task categories.
- [ ] Attach useful links or files to tasks.
- [x] Filter the checklist.
- [ ] Make the tracker usable across devices.
- [ ] Improve the interface.

## Demo

[Watch the CS 193 video walkthrough](https://youtu.be/563xa4TOi94)