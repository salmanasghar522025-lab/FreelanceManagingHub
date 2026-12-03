# Freelance Project & Invoice Management System (Java Swing)

A desktop Java Swing application for managing freelance clients, projects (Hourly, Fixed-Price, and Milestone), invoices, and payment statuses with persistent file storage.

## How to Run in VS Code
1. Install the **Extension Pack for Java** in VS Code (if not already installed).
2. Open the `FreelanceProjectManager` folder in VS Code (`File -> Open Folder...`).
3. Open `src/com/freelance/Main.java` and click **Run** above `main()`, or press **F5** (uses `.vscode/launch.json`).

### Alternative: Run from Terminal
- **Windows:** Double-click `run.bat` or run `.\run.bat` in PowerShell/CMD.
- **macOS / Linux:** Run `chmod +x run.sh && ./run.sh`.

## Mandatory OOP Concepts Implemented
1. **Classes & Objects:** `Client`, `Freelancer`, `HourlyProject`, `FixedPriceProject`, `MilestoneProject`, `FreelanceService`, `InputValidator`, `MainFrame`.
2. **Encapsulation:** Private fields with validated getters/setters across all model classes.
3. **Inheritance:** `Person` -> `Client`, `Freelancer`; `Project` -> `HourlyProject`, `FixedPriceProject`, `MilestoneProject`.
4. **Polymorphism:** `calculateInvoiceAmount()`, `getProjectType()`, `getBillingDetails()`, and `getRoleDescription()` are overridden across subclasses and invoked polymorphically in `FreelanceService` and `MainFrame`.
5. **Abstraction:** Abstract classes `Person` and `Project` define shared contracts and abstract methods.
6. **Interfaces:** `Billable`, `Searchable`, and `Manageable<T>`.
7. **Exception Handling:** Custom checked exceptions (`InvalidInputException`, `DuplicateRecordException`, `RecordNotFoundException`) with `try/catch/throw/throws` and GUI error dialogs.

## Project Structure
- `src/com/freelance/model/` — Domain entities (`Person`, `Client`, `Freelancer`, `Project`, `HourlyProject`, `FixedPriceProject`, `MilestoneProject`)
- `src/com/freelance/service/` — Interfaces (`Billable`, `Searchable`, `Manageable`) & `FreelanceService` (CRUD + File I/O)
- `src/com/freelance/exception/` — Custom exception classes
- `src/com/freelance/util/` — `InputValidator`
- `src/com/freelance/ui/` — `MainFrame` (Java Swing GUI)
- `src/com/freelance/Main.java` — Application entry point
