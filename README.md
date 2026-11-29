# Weekly Chore and Practice Tracker

A Java terminal checklist for chores and instrument practice goals that can repeat each week.

## Project Goal

I want one place to track chores and music practice. Chores can be checked off in one step, but I usually practice in several sessions. The tracker will let me build up practice time across sessions and bring back recurring tasks each week.

## MVP Scope

- Add chores and practice goals, with an option to repeat them weekly.
- View active tasks, including minutes logged toward each practice goal.
- Mark chores complete and hide them from the active list.
- Log practice minutes and hide a goal when its target is reached.
- Save and reload the checklist. On launch in a new week, reset completion and practice minutes for weekly tasks.

![System diagram showing the terminal menu, checklist logic, task data, local save file, and weekly reset](docs/diagram.png)

## Tech Stack

- Java and the JDK for a terminal-based app.
- `Scanner` for menu input and `ArrayList` for the checklist.
- `LocalDate` and `DayOfWeek` from `java.time` to detect when a new week starts.
- Java's built-in file I/O and a local text file for task data and the saved week-start date.

## Project Structure

- `src/` will contain the Java source files.
- `docs/` contains the [Eisenhower matrix](docs/eisenhower-matrix.md) and system diagram.

## Future Plans

- [ ] Add optional task descriptions and due dates.
- [ ] Add task categories.
- [ ] Attach useful links or files to tasks.
- [ ] Filter the checklist.
- [ ] Make the tracker usable across devices.
- [ ] Improve the interface.

## Project Status

The MVP is in the planning stage. Setup and usage steps will be added when the app runs.
