# Expense Tracker Application (JavaFX + SQLite)

Desktop expense tracker application implemented in Java 21 with JavaFX and SQLite.

## Features
- Username/password authentication (salted PBKDF2 hashes)
- Income and expense transaction CRUD
- Category management by transaction type
- Monthly category budgets and overspend status
- Dashboard with monthly summary + charts
- Filtered reports and CSV export
- SQLite persistence with constraints and indexes

## Tech Stack
- Java 21
- JavaFX
- Maven
- SQLite (via `sqlite-jdbc`)
- JUnit 5

## Project Structure
- `src/main/java/com/expense/tracker/config` - app/db configuration and dependency wiring
- `src/main/java/com/expense/tracker/domain` - entities and enums
- `src/main/java/com/expense/tracker/repository` - repository interfaces + JDBC implementations
- `src/main/java/com/expense/tracker/service` - service interfaces + business logic implementations
- `src/main/java/com/expense/tracker/security` - password hashing and session manager
- `src/main/java/com/expense/tracker/reporting` - report DTOs
- `src/main/java/com/expense/tracker/ui` - JavaFX app, controllers, and views
- `src/test/java/com/expense/tracker` - unit and integration tests

## Prerequisites
- Install JDK 21 and ensure `java` is on PATH
- Install Maven and ensure `mvn` is on PATH

## Build & Run
```powershell
mvn clean package
mvn javafx:run
```

## Test
```powershell
mvn test
```

## Data Location
Runtime data is stored under:
- `~/.expense-tracker/expense-tracker.db`
- CSV exports: `~/.expense-tracker/exports/`

## Documentation
Template-aligned project report is available at:
- `PROJECT_DOCUMENTATION.md`
