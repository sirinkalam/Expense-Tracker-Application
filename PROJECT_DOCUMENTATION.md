# PROJECT DOCUMENTATION

## Table of Contents (TOC)
1. Introduction
2. Objectives
3. System Analysis
   - Identification of Needs
   - Preliminary Investigation
   - Feasibility Study
   - Project Planning
   - Project Scheduling
   - System Requirement Specifications (SRS)
   - Software Engineering Paradigm Applied
   - Data Flow Diagrams
4. System Design
5. Modularization Details
6. Data Integrity and constraints + Database design
   - Coding
7. Complete Project Coding
8. Comments and Description
   - Testing
9. Testing techniques and Testing strategies used along with test case designs and test reports
10. Debugging and code improvements
    - System Security Measures
11. Database/data security
12. Creation of User profiles and access rights
    - Cost Estimation of the Project
13. Reports
14. Future Scope & Further Enhancement
15. Bibliography
16. Operation Guide

## Introduction
This project is a desktop Expense Tracker Application developed in Java using JavaFX for the interface and SQLite for persistent local storage. The application enables a single local user to record income and expenses, organize entries by category, assign monthly budgets, monitor overspending, view dashboards with charts, and export filtered reports in CSV format.

## Objectives
- Build a clean, modular Java desktop application for personal finance tracking.
- Provide secure local authentication using username and password.
- Track both income and expenses with category-based organization.
- Offer monthly budgeting and overspend detection.
- Deliver visual analytics with chart-based dashboards.
- Export reports in CSV for offline record keeping.

## System Analysis
### Identification of Needs
Users need a local, easy-to-use, and offline-friendly expense manager that supports:
- Transaction recording (income and expense).
- Categorization and filtering.
- Monthly summary and chart visualizations.
- Budget planning and overspend alerts.
- Exportable report generation.

### Preliminary Investigation
A desktop-first approach was selected to avoid dependency on internet connectivity. JavaFX provides a native desktop experience, while SQLite provides lightweight persistent storage without server setup.

### Feasibility Study
- Technical Feasibility: High. JavaFX + SQLite is stable and suitable for local finance tools.
- Economic Feasibility: High. Open-source stack with near-zero licensing cost.
- Operational Feasibility: High. Workflow matches daily personal expense tracking.
- Schedule Feasibility: Achievable in iterative phases (core CRUD, then budgets and reporting).

### Project Planning
The project was planned in layers:
- Data layer (schema + repositories).
- Business layer (auth, transaction, budget, report services).
- Presentation layer (JavaFX screens/controllers).
- Verification layer (unit + integration tests).

### Project Scheduling
- Phase 1: Project scaffolding and schema initialization.
- Phase 2: Authentication and category setup.
- Phase 3: Transaction management and filters.
- Phase 4: Budget module and overspend evaluation.
- Phase 5: Reporting, CSV export, and dashboard charts.
- Phase 6: Testing, documentation, and operational guide.

### System Requirement Specifications (SRS)
Functional requirements:
- User registration/login with password hashing.
- Income and expense CRUD.
- Category management by transaction type.
- Monthly budget set/update for expense categories.
- Dashboard summary (income, expense, net).
- Category-wise and budget-vs-actual charts.
- Filtered report table and CSV export.

Non-functional requirements:
- Local persistence and fast response times.
- Data integrity via DB constraints.
- Session-gated access to all modules.
- Maintainable layered architecture.

### Software Engineering Paradigm Applied
The project follows modular layered architecture with service-oriented separation:
- UI layer for presentation.
- Service layer for business logic.
- Repository layer for persistence.
- Config/security/util layers for cross-cutting concerns.

### Data Flow Diagrams
Level 0 (Context):
- User -> Expense Tracker System -> SQLite Database

Level 1:
- Login/Register -> Auth Service -> Users table
- Add/Edit/Delete Transaction -> Transaction Service -> Transactions/Categories tables
- Set Budget -> Budget Service -> Budgets table
- Generate Dashboard/Reports -> Report Service -> Transactions/Budgets/Categories tables -> UI/CSV

## System Design
High-level design:
- JavaFX UI with tabs: Dashboard, Transactions, Budgets, Reports, Settings.
- Controllers call interfaces (`AuthService`, `TransactionService`, `BudgetService`, `ReportService`).
- Services enforce validation, session checks, and business rules.
- JDBC repositories isolate SQL from business logic.
- SQLite schema contains integrity constraints and indexes for efficient retrieval.

## Modularization Details
Major modules:
- `config`: app constants, DB URL, schema initialization, dependency wiring.
- `domain`: entities and enums (`UserProfile`, `Category`, `Transaction`, `Budget`, `MonthlySummary`, `BudgetEvaluation`).
- `repository`: persistence contracts and JDBC implementations.
- `service`: business interfaces and implementations.
- `security`: password hashing and session management.
- `reporting`: report DTOs for UI and export.
- `ui`: JavaFX app, controllers, views, and alerts.
- `util`: validation and formatting helpers.

## Data Integrity and constraints + Database design
Database: SQLite (`users`, `categories`, `transactions`, `budgets`).

Constraints implemented:
- Unique username in `users`.
- Positive amounts in `transactions.amount` and `budgets.limit_amount`.
- Foreign keys for user/category linkage.
- Unique monthly budget per user-category-month.
- Type validation (`INCOME`/`EXPENSE`).

Indexes implemented:
- Transactions by user/date.
- Transactions by user/category.
- Budgets by user/month.
- Categories by user/type.

### Coding
The coding approach prioritizes:
- Interface-first service contracts.
- Repository abstraction to separate SQL.
- Validation before persistence.
- Centralized session checks in service layer.

## Complete Project Coding
Complete coding includes:
- Maven project setup with JavaFX, SQLite JDBC, JUnit.
- Full schema bootstrap and DB manager.
- Repositories for users, categories, transactions, budgets.
- Service implementations for auth, transaction, budget, reporting.
- UI screens/controllers for all planned modules.
- CSV export generation.
- Unit and integration tests for core flows.

## Comments and Description
Code includes descriptive naming and clear separation of responsibilities. Complex logic (hashing, budget status evaluation, report aggregation) is isolated in focused classes to improve readability and maintainability.

### Testing
Implemented tests:
- Validation utility tests.
- Password hasher behavior tests.
- Budget service evaluation tests.
- JDBC integration tests for CRUD and constraints.

## Testing techniques and Testing strategies used along with test case designs and test reports
Techniques used:
- Unit testing for deterministic business logic and validation rules.
- Integration testing with temporary SQLite database for persistence behavior.

Representative test cases:
- Valid/invalid amount and date validation.
- Password hash verification for correct and incorrect passwords.
- Budget status transitions (near limit and over limit).
- DB constraint checks (unique username, FK integrity, positive amount).
- Repository CRUD and filtering correctness.

Expected test report outcomes:
- All critical flows pass.
- Constraint violations are rejected.
- Aggregated totals match inserted data.

## Debugging and code improvements
Debugging focus areas:
- SQL filter correctness.
- Category/type consistency.
- Budget vs actual calculations.
- UI state refresh after CRUD operations.

Improvements made:
- Enforced foreign keys on every DB connection.
- Added schema indexes for faster queries.
- Added default category seeding for first-time user convenience.

### System Security Measures
- Passwords are never stored in plain text.
- PBKDF2 with salt is used for password hashes.
- Session guard prevents access to modules when unauthenticated.
- Input validation protects against invalid data reaching persistence layer.

## Database/data security
- Database stored locally under user profile app directory.
- Foreign keys and checks protect referential and numeric integrity.
- User ownership in queries ensures data isolation per authenticated profile.

## Creation of User profiles and access rights
- One local user profile model (username + password).
- Registration creates user account and default categories.
- Successful login activates session.
- Logout destroys session and returns to login screen.
- Access rights are session-based for all functional screens.

### Cost Estimation of the Project
Indicative effort estimate:
- Analysis and planning: 8-12 hours
- Architecture and DB design: 10-14 hours
- Core coding and UI development: 30-45 hours
- Testing and bug fixes: 10-16 hours
- Documentation and final packaging: 6-10 hours

Estimated total: 64-97 hours depending on polish level.

## Reports
Available reports in v1:
- Filtered transaction table by date/type/category.
- Monthly summary totals (income, expense, net).
- Category-wise expense distribution chart.
- Budget vs actual chart.
- CSV export with report rows.

## Future Scope & Further Enhancement
- Multi-user support with role-based permissions.
- Recurring transaction automation.
- PDF report export.
- Backup/sync support (cloud or encrypted local backup).
- Custom dashboard widgets and goals tracking.
- Internationalization for currency and locale selection.

## Bibliography
- Java SE Documentation
- JavaFX Documentation (OpenJFX)
- SQLite Documentation
- JDBC API Documentation
- JUnit 5 User Guide
- OWASP Password Storage Cheat Sheet

## Operation Guide
1. Install Java 21 and Maven.
2. Open terminal in project folder.
3. Build project: `mvn clean package`
4. Run application: `mvn javafx:run`
5. Register a new user (first run) or login.
6. Use tabs:
   - Transactions: add/edit/delete entries and categories.
   - Budgets: set monthly expense budgets and monitor status.
   - Dashboard: view monthly charts and totals.
   - Reports: filter transactions and export CSV.
   - Settings: review active user and configuration defaults.
7. Use Logout to end session securely.
