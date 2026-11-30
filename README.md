# Time Manager

A JavaFX desktop prototype for recording work days and absences and viewing them in a monthly calendar. The repository is named `budget_manager`, while the Maven project and application are called `time_manager`.

## What the application does

- Record a date and a start and end time for a work day.
- Record an absence, such as a holiday, vacation or sick day.
- View entries in a month-by-week table, including Sundays.
- Save each month's entries as a local JSON file and reload them when the application starts.

### Add a work day

Choose a date, enter times in `HH:mm` format and select **Confirm**. You can also use the time-picker buttons. To record an absence instead, choose its type from the dropdown and confirm.

![Add work day form with sample times](docs/screenshots/add-workday.png)

### Review a month

Choose **Table**, then select a month and year. The example below shows a work day and a vacation entry. Screenshots use fictional test data.

![Monthly calendar showing a sample work day and a vacation entry](docs/screenshots/monthly-table.png)

## Requirements and running locally

- JDK 21
- Maven

From the repository root:

```sh
mvn javafx:run
```

Run the automated tests with:

```sh
mvn test
```

The application was manually checked on Windows using JDK 21 and Maven. Dependencies are resolved by Maven.

## Data and current limitations

Data is stored as JSON under `files/<year>/<month>.json`, relative to the directory from which the application is run. New files under `files/` are ignored by Git, but files already tracked remain tracked: do not put personal records into those files.

This is a work in progress. Overnight shifts are not supported, and the settings screen is unfinished. The interface currently mixes English and German labels. The application does not yet provide a way to edit or delete entries through the interface.

## Project structure

- `src/main/java/com/recru1_t/logik`: work-day and month models and JSON persistence.
- `src/main/java/com/recru1_t/ui`: JavaFX screens and controls.
- `src/test`: automated tests.
- `files/`: an existing example data directory.
- `docs/screenshots/`: screenshots captured using sample data.
