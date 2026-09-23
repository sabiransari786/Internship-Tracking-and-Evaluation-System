# Internship Tracking and Evaluation System

Phase 1 establishes the foundation of the Java/OOT project:

- abstract `User` model with `Student`, `Faculty`, `IndustrySupervisor`, and
  `Administrator` subclasses
- role-aware authentication using an in-memory credential store
- Swing login screen
- role-specific dashboard placeholders
- validation and authentication exceptions

Later phases will add internship registration, documents, progress reports,
feedback, evaluation, administration, reporting, and the remaining syllabus
concepts. Those modules are intentionally not implemented in Phase 1.

## Project structure

```text
src/
└── com/internshiptracking/
    ├── exceptions/
    ├── gui/
    ├── interfaces/
    ├── main/
    ├── model/
    └── services/
test/
└── com/internshiptracking/
    └── services/
```

## Requirements

- Java 11 or newer

## Compile

```bash
mkdir -p out
javac -d out $(find src test -name '*.java')
```

## Run

```bash
java -cp out com.internshiptracking.main.Application
```

The application opens the Swing login screen. Phase 1 demo credentials are:

| Role | Username | Password |
| --- | --- | --- |
| Student | `student1` | `student123` |
| Faculty | `faculty1` | `faculty123` |
| Industry Supervisor | `supervisor1` | `supervisor123` |
| Administrator | `admin1` | `admin123` |

These credentials are demonstration data only. Persistence and secure password
storage are intentionally deferred to a later phase.

## Run the Phase 1 checks

```bash
java -cp out com.internshiptracking.services.AuthenticationServiceTest
```

## Frontend explanation

The frontend is a desktop GUI built with Java Swing. It is intentionally
implemented without a web framework or external UI library because the PBL
project is demonstrating Java/OOT concepts.

### Frontend entry point

[Application.java](src/com/internshiptracking/main/Application.java) starts the
GUI on Swing's Event Dispatch Thread:

1. It creates an `AuthenticationService`.
2. It creates a `LoginFrame`.
3. It displays the login window.

Using `SwingUtilities.invokeLater` keeps Swing UI work on the correct GUI
thread.

### Login screen

[LoginFrame.java](src/com/internshiptracking/gui/LoginFrame.java) extends
`JFrame`, which makes it the application's login window.

The screen is composed from standard Swing components:

- `JFrame` — top-level application window
- `JPanel` — groups and organizes controls
- `JLabel` — headings and field labels
- `JTextField` — username input
- `JPasswordField` — password input
- `JButton` — login action
- `JOptionPane` — authentication error dialog

`BorderLayout` creates the main content area, while `GridBagLayout` aligns the
username, password, and login controls. The login button uses an action
listener. When clicked, it sends the entered credentials to
`AuthenticationService`.

On successful authentication:

1. The login frame is closed.
2. The returned polymorphic `User` object is passed to `DashboardFrame`.
3. The dashboard title and contents are selected from the user's role.

On failure, an `AuthenticationException` is caught and shown to the user
instead of allowing the application to fail silently.

### Dashboard screen

[DashboardFrame.java](src/com/internshiptracking/gui/DashboardFrame.java) is
the main role-aware application window. It receives a `User` object rather
than a specific role class, so the same GUI can work with `Student`, `Faculty`,
`IndustrySupervisor`, and `Administrator` objects.

The dashboard has four visual areas:

1. **Sidebar**
   - Uses `BoxLayout` for vertical navigation.
   - Shows different navigation labels for each role.
   - Includes a logout button.
   - Current navigation items are placeholders and display an informational
     dialog because the related business modules belong to later phases.

2. **Welcome header**
   - Displays the signed-in user's name.
   - Displays the role name.
   - For the demo student account, the header displays `Welcome, Mohd Sabir`.

3. **Information cards**
   - Uses `GridLayout` to create a 2x2 dashboard area.
   - Cards are generated from role-specific sample data.
   - Student cards show profile, internship, documents, and progress details.
   - Other roles receive their own sample summaries.

4. **Visual overview**
   - `VisualSummaryPanel` is a custom Swing `JPanel`.
   - It overrides `paintComponent(Graphics)` and draws rounded bar-chart
     columns using `Graphics2D`.
   - Anti-aliasing is enabled through `RenderingHints` for smoother graphics.
   - The chart uses role-specific demonstration percentages for progress,
     documents, reviews, and tasks.
   - This is pictorial demonstration data, not a persistent analytics module.

### Role-based frontend behavior

The dashboard uses the `Role` enum to select:

- The dashboard title
- Sidebar navigation options
- Summary-card content
- Chart percentages

The role decision is kept in the GUI presentation layer. Actual login
verification remains in `AuthenticationService`, and user identity remains in
the model classes. This separation keeps authentication, domain objects, and
visual presentation from being placed in one large class.

### Logout flow

When the user selects **Log out**:

1. The current dashboard frame is disposed.
2. A fresh login frame is opened.
3. The user can authenticate again with another demo account.

### Current frontend boundary

The current GUI is a Phase 1/initial frontend foundation. It includes layout,
navigation placeholders, role detection, sample data, and a pictorial chart.
It does not yet include:

- Database-backed data
- Real internship registration forms
- Document upload screens
- Progress-report submission
- Feedback or evaluation forms
- Complete administrator management screens
- Reports generated from persistent records

Those screens should be connected to future services and repositories in later
phases rather than replacing the current role and authentication structure.
