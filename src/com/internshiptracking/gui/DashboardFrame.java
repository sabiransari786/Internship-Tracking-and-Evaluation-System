package com.internshiptracking.gui;

import com.internshiptracking.model.Role;
import com.internshiptracking.model.Internship;
import com.internshiptracking.model.InternshipStatus;
import com.internshiptracking.model.DocumentRecord;
import com.internshiptracking.model.ProgressReport;
import com.internshiptracking.model.SupervisorFeedback;
import com.internshiptracking.model.Student;
import com.internshiptracking.model.User;
import com.internshiptracking.services.AuthenticationService;
import com.internshiptracking.services.InternshipService;
import com.internshiptracking.services.MongoActivityRepository;
import com.internshiptracking.services.MongoConnection;
import com.internshiptracking.services.MongoInternshipRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color SIDEBAR_COLOR = new Color(35, 52, 75);
    private static final Color PAGE_BG = new Color(245, 248, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(46, 125, 255);

    private final User user;
    private final JPanel mainContentPanel;
    private final MongoConnection connection;

    public DashboardFrame(User user) {
        this(user, null);
    }

    public DashboardFrame(User user, MongoConnection connection) {
        super(user.getDashboardTitle());
        this.user = user;
        this.connection = connection;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);

        mainContentPanel = createMainPanel(user);

        JPanel content = new JPanel(new BorderLayout());
        content.add(createSidebar(user), BorderLayout.WEST);
        content.add(mainContentPanel, BorderLayout.CENTER);
        setContentPane(content);
    }

    private JPanel createSidebar(User user) {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("INTERNSHIP SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(28));

        for (String item : navigationItems(user)) {
            JButton navigationButton = new JButton(item);
            navigationButton.setAlignmentX(LEFT_ALIGNMENT);
            navigationButton.setMaximumSize(new Dimension(190, 36));
            navigationButton.addActionListener(event -> {
                if (user.getRole() == Role.STUDENT) {
                    updateStudentModule(item);
                } else if (user.getRole() == Role.FACULTY
                        && item.equals("Student Internships")) {
                    showFacultyInternships();
                } else if (user.getRole() == Role.INDUSTRY_SUPERVISOR
                        && item.equals("Feedback") && connection != null) {
                    showSupervisorWorkspace();
                } else {
                    showPendingMessage(item);
                }
            });
            sidebar.add(navigationButton);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());
        JButton logoutButton = new JButton("Log out");
        logoutButton.setAlignmentX(LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(190, 36));
        logoutButton.addActionListener(event -> logout());
        sidebar.add(logoutButton);
        return sidebar;
    }

    private JPanel createMainPanel(User user) {
        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(PAGE_BG);
        main.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JLabel heading = new JLabel(
                "<html><h1>Welcome, " + user.getFullName() + "</h1>"
                        + "<p>" + user.getRole().getDisplayName() + "</p></html>");
        heading.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        main.add(heading, BorderLayout.NORTH);

        if (user.getRole() == Role.STUDENT) {
            main.add(connection == null
                    ? createFallbackStudentModule("My Internship")
                    : createStudentModulePanel(user, "My Internship"), BorderLayout.CENTER);
            return main;
        }

        if (user.getRole() == Role.FACULTY && connection != null) {
            main.add(createFacultyWorkspace(), BorderLayout.CENTER);
            return main;
        }

        if (user.getRole() == Role.INDUSTRY_SUPERVISOR && connection != null) {
            main.add(createSupervisorWorkspace(), BorderLayout.CENTER);
            return main;
        }

        JPanel overview = new JPanel(new BorderLayout(14, 14));
        JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
        for (Map.Entry<String, String> entry : sampleData(user).entrySet()) {
            addCard(cards, entry.getKey(), entry.getValue());
        }
        overview.add(cards, BorderLayout.CENTER);
        overview.add(new VisualSummaryPanel(user), BorderLayout.SOUTH);
        main.add(overview, BorderLayout.CENTER);

        JLabel status = new JLabel(
                "Sample data displayed for demonstration. Business workflows will be added later.");
        status.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        main.add(status, BorderLayout.SOUTH);
        return main;
    }

    private JPanel createFacultyWorkspace() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(PAGE_BG);
        JLabel title = new JLabel("Student internship approvals");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        root.add(title, BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(PAGE_BG);
        refreshFacultyInternships(list);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private void refreshFacultyInternships(JPanel list) {
        list.removeAll();
        InternshipService service = new InternshipService(
                new MongoInternshipRepository(connection.database()));
        for (Internship internship : service.listForFaculty()) {
            JPanel card = new JPanel(new BorderLayout(10, 8));
            card.setBackground(CARD_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 226, 235)),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            JLabel details = new JLabel("<html><b>" + internship.getStudentName() + "</b> - "
                    + internship.getTitle() + "<br>" + internship.getCompany()
                    + " &nbsp; | &nbsp; Status: " + internship.getStatus() + "</html>");
            card.add(details, BorderLayout.CENTER);
            if (internship.getStatus() == InternshipStatus.SUBMITTED) {
                JPanel actions = new JPanel();
                JButton approve = new JButton("Approve");
                JButton reject = new JButton("Reject");
                approve.addActionListener(event -> decideInternship(service, internship, true, list));
                reject.addActionListener(event -> decideInternship(service, internship, false, list));
                actions.add(approve);
                actions.add(reject);
                card.add(actions, BorderLayout.EAST);
            }
            JButton review = new JButton("Review submissions");
            review.addActionListener(event -> showInternshipSubmissions(internship));
            card.add(review, BorderLayout.SOUTH);
            list.add(card);
            list.add(Box.createVerticalStrut(10));
        }
        list.revalidate();
        list.repaint();
    }

    private void decideInternship(InternshipService service, Internship internship,
                                   boolean approved, JPanel list) {
        JTextArea feedback = new JTextArea(4, 28);
        int option = JOptionPane.showConfirmDialog(this, feedback,
                approved ? "Approval feedback" : "Rejection reason",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            service.decide(internship.getInternshipId(),
                    approved ? InternshipStatus.FACULTY_APPROVED : InternshipStatus.FACULTY_REJECTED,
                    feedback.getText());
            refreshFacultyInternships(list);
        }
    }

    private void showFacultyInternships() {
        mainContentPanel.removeAll();
        mainContentPanel.setLayout(new BorderLayout(18, 18));
        mainContentPanel.setBackground(PAGE_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        mainContentPanel.add(createFacultyWorkspace(), BorderLayout.CENTER);
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private void updateStudentModule(String module) {
        if (mainContentPanel == null) {
            return;
        }

        mainContentPanel.removeAll();
        mainContentPanel.setLayout(new BorderLayout(18, 18));
        mainContentPanel.setBackground(PAGE_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JLabel heading = new JLabel(
                "<html><h1>Welcome, " + user.getFullName() + "</h1>"
                        + "<p>" + user.getRole().getDisplayName() + "</p></html>");
        heading.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        mainContentPanel.add(heading, BorderLayout.NORTH);
        mainContentPanel.add(connection == null
                ? createFallbackStudentModule(module)
                : createStudentModulePanel(user, module), BorderLayout.CENTER);

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private JPanel createFallbackStudentModule(String moduleName) {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(PAGE_BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));
        JLabel heading = new JLabel(moduleName);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        root.add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(PAGE_BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        String[] entries;
        if ("My Documents".equals(moduleName)) {
            entries = new String[]{
                    "Offer Letter | Verified",
                    "Joining Report | Pending review",
                    "Identity Proof | Verified"
            };
        } else if ("Progress Logs".equals(moduleName)) {
            entries = new String[]{
                    "Week 1 | Orientation and project setup | Submitted",
                    "Week 2 | Core implementation work | Submitted",
                    "Week 3 | Testing and documentation | Pending review"
            };
        } else if ("My Internship".equals(moduleName)) {
            entries = new String[]{
                    "Software Engineering Intern",
                    "Example Technologies",
                    "01 Jun 2026 to 31 Aug 2026",
                    "Status: SUBMITTED"
            };
        } else {
            entries = new String[]{
                    "Mohd Sabir",
                    "student@example.com",
                    "Enrollment: ENR001"
            };
        }
        for (String entry : entries) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(CARD_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 230)),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)));
            card.add(new JLabel(entry), BorderLayout.CENTER);
            content.add(card);
            content.add(Box.createVerticalStrut(10));
        }
        JLabel notice = new JLabel(
                "Demo mode: run with Maven to enable MongoDB persistence and submit new records.");
        notice.setForeground(new Color(100, 107, 120));
        content.add(notice);
        root.add(new JScrollPane(content), BorderLayout.CENTER);
        return root;
    }

    private JPanel createStudentModulePanel(User user, String moduleName) {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(PAGE_BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));

        JLabel heading = new JLabel(moduleName);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        root.add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(PAGE_BG);

        if (moduleName.equals("My Profile")) {
            body.add(createStudentSummaryRow(user));
            body.add(createProfileGrid(user));
        } else if (moduleName.equals("My Internship")) {
            body.add(createStudentSummaryRow(user));
            body.add(createInternshipOverview(user));
            body.add(createTaskChecklistPanel());
        } else if (moduleName.equals("My Documents")) {
            body.add(createStudentSummaryRow(user));
            body.add(createDocumentListPanel(user));
        } else if (moduleName.equals("Progress Logs")) {
            body.add(createStudentSummaryRow(user));
            body.add(createProgressLogPanel(user));
        } else {
            body.add(createStudentSummaryRow(user));
            body.add(createPlaceholderPanel(moduleName));
        }

        JScrollPane scrollPane = new JScrollPane(body);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scrollPane, BorderLayout.CENTER);
        return root;
    }

    private JPanel createStudentSummaryRow(User user) {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 12));
        row.setOpaque(false);
        row.add(createStatCard("Status", "Active", "Internship in progress"));
        row.add(createStatCard("Completion", "72%", "Current milestone"));
        row.add(createStatCard("Documents", "4/5", "Uploaded and verified"));
        row.add(createStatCard("Supervisor", "Mr. Arjun", "Mentor assigned"));
        return row;
    }

    private JPanel createStatCard(String label, String value, String hint) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        labelText.setForeground(new Color(100, 107, 120));

        JLabel valueText = new JLabel(value);
        valueText.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        valueText.setForeground(new Color(32, 44, 62));

        JLabel hintText = new JLabel(hint);
        hintText.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        hintText.setForeground(new Color(110, 118, 128));

        card.add(labelText, BorderLayout.NORTH);
        card.add(valueText, BorderLayout.CENTER);
        card.add(hintText, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createProfileGrid(User user) {
        JPanel info = new JPanel(new GridLayout(0, 2, 16, 16));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        info.add(createFieldCard("Full Name", user.getFullName()));
        info.add(createFieldCard("Username", user.getUsername()));
        info.add(createFieldCard("Email", user.getEmail()));
        if (user instanceof Student) {
            info.add(createFieldCard("Enrollment No.", ((Student) user).getEnrollmentNumber()));
        }
        info.add(createFieldCard("Course", "B.Tech Computer Science"));
        info.add(createFieldCard("Department", "Computer Science & Engineering"));
        return info;
    }

    private JPanel createFieldCard(String label, String value) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        fieldLabel.setForeground(new Color(100, 107, 120));

        JLabel fieldValue = new JLabel(value);
        fieldValue.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        fieldValue.setForeground(new Color(31, 46, 64));

        card.add(fieldLabel, BorderLayout.NORTH);
        card.add(fieldValue, BorderLayout.CENTER);
        return card;
    }

    private JPanel createInternshipOverview(User user) {
        JPanel internship = new JPanel(new BorderLayout(16, 16));
        internship.setOpaque(false);
        internship.setBorder(BorderFactory.createEmptyBorder(18, 0, 6, 0));

        MongoInternshipRepository repository = new MongoInternshipRepository(connection.database());
        List<Internship> records = repository.findByStudent(user.getUserId());
        JButton register = new JButton("Register new internship");
        register.addActionListener(event -> registerInternship(repository, user));
        internship.add(register, BorderLayout.NORTH);
        JPanel recordsPanel = new JPanel();
        recordsPanel.setOpaque(false);
        recordsPanel.setLayout(new BoxLayout(recordsPanel, BoxLayout.Y_AXIS));
        for (Internship record : records) {
            recordsPanel.add(createInternshipCard(record));
            recordsPanel.add(Box.createVerticalStrut(10));
        }
        internship.add(recordsPanel, BorderLayout.CENTER);
        return internship;
    }

    private JPanel createInternshipCard(Internship record) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        card.add(new JLabel("<html><b>" + record.getTitle() + "</b><br>"
                + record.getCompany() + "<br>" + record.getStartDate() + " to "
                + record.getEndDate() + "<br>Status: " + record.getStatus()
                + (record.getFacultyFeedback().isEmpty() ? ""
                : "<br>Faculty feedback: " + record.getFacultyFeedback()) + "</html>"),
                BorderLayout.CENTER);
        return card;
    }

    private void registerInternship(MongoInternshipRepository repository, User user) {
        JTextField company = new JTextField(22);
        JTextField title = new JTextField(22);
        JTextField start = new JTextField("2026-06-01", 12);
        JTextField end = new JTextField("2026-08-31", 12);
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Company:"));
        form.add(company);
        form.add(new JLabel("Internship title:"));
        form.add(title);
        form.add(new JLabel("Start date (YYYY-MM-DD):"));
        form.add(start);
        form.add(new JLabel("End date (YYYY-MM-DD):"));
        form.add(end);
        if (JOptionPane.showConfirmDialog(this, form, "Register internship",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                repository.save(new Internship(UUID.randomUUID().toString(), user.getUserId(),
                        user.getFullName(), company.getText(), title.getText(),
                        LocalDate.parse(start.getText()), LocalDate.parse(end.getText()),
                        InternshipStatus.SUBMITTED, ""));
                updateStudentModule("My Internship");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(),
                        "Could not register internship", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showInternshipSubmissions(Internship internship) {
        MongoActivityRepository repository = new MongoActivityRepository(connection.database());
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(new JLabel("Documents"));
        for (DocumentRecord document : repository.documentsForInternship(internship.getInternshipId())) {
            JPanel row = new JPanel(new BorderLayout(8, 8));
            row.add(new JLabel(document.getName() + " - " + document.getPath()),
                    BorderLayout.CENTER);
            if (!document.isVerified()) {
                JButton verify = new JButton("Verify");
                verify.addActionListener(event -> {
                    repository.verifyDocument(document.getDocumentId());
                    verify.setEnabled(false);
                    verify.setText("Verified");
                });
                row.add(verify, BorderLayout.EAST);
            }
            content.add(row);
        }
        content.add(Box.createVerticalStrut(12));
        content.add(new JLabel("Progress reports"));
        for (ProgressReport report : repository.reportsForInternship(internship.getInternshipId())) {
            content.add(new JLabel("<html><b>" + report.getTitle() + "</b>: "
                    + report.getContent() + "</html>"));
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(content),
                "Submissions for " + internship.getStudentName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createTaskChecklistPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel sectionTitle = new JLabel("Assigned Work Items");
        sectionTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        panel.add(sectionTitle);
        panel.add(Box.createVerticalStrut(10));

        String[] tasks = {
                "Complete Java OOP training module",
                "Assist team with UI testing",
                "Prepare weekly summary report",
                "Submit internship document set"
        };

        for (String task : tasks) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CARD_BG);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 230)),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));

            JLabel tick = new JLabel("✓");
            tick.setForeground(new Color(28, 132, 84));
            tick.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

            JLabel label = new JLabel(task);
            label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));

            row.add(tick, BorderLayout.WEST);
            row.add(label, BorderLayout.CENTER);
            panel.add(row);
            panel.add(Box.createVerticalStrut(8));
        }
        return panel;
    }

    private void submitReport(MongoActivityRepository repository, User user) {
        JTextField title = new JTextField(24);
        JTextArea content = new JTextArea(5, 24);
        JPanel form = new JPanel(new BorderLayout(6, 6));
        form.add(title, BorderLayout.NORTH);
        form.add(new JScrollPane(content), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, form, "Submit progress report",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                repository.save(new ProgressReport(UUID.randomUUID().toString(),
                        studentInternshipId(user), user.getUserId(), title.getText(),
                        content.getText(), LocalDateTime.now()));
                updateStudentModule("Progress Logs");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(),
                        "Could not submit report", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String studentInternshipId(User user) {
        List<Internship> internships = new MongoInternshipRepository(
                connection.database()).findByStudent(user.getUserId());
        if (internships.isEmpty()) {
            throw new IllegalStateException("Register an internship before submitting activity.");
        }
        return internships.get(0).getInternshipId();
    }

    private JPanel createSupervisorWorkspace() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(PAGE_BG);
        JLabel title = new JLabel("Assigned intern feedback");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        root.add(title);
        MongoInternshipRepository internships = new MongoInternshipRepository(connection.database());
        MongoActivityRepository activities = new MongoActivityRepository(connection.database());
        for (Internship internship : internships.findAll()) {
            JPanel card = new JPanel(new BorderLayout(10, 8));
            card.setBackground(CARD_BG);
            card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            card.add(new JLabel(internship.getStudentName() + " - " + internship.getTitle()),
                    BorderLayout.CENTER);
            JButton feedback = new JButton("Submit feedback");
            feedback.addActionListener(event -> submitFeedback(activities, internship));
            card.add(feedback, BorderLayout.EAST);
            root.add(card);
            root.add(Box.createVerticalStrut(10));
        }
        return root;
    }

    private void showSupervisorWorkspace() {
        mainContentPanel.removeAll();
        mainContentPanel.setLayout(new BorderLayout(18, 18));
        mainContentPanel.setBackground(PAGE_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        mainContentPanel.add(createSupervisorWorkspace(), BorderLayout.CENTER);
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    private void submitFeedback(MongoActivityRepository repository, Internship internship) {
        JTextField rating = new JTextField("5", 4);
        JTextArea comments = new JTextArea(5, 24);
        JPanel form = new JPanel(new BorderLayout(6, 6));
        JPanel top = new JPanel();
        top.add(new JLabel("Rating (1-5):"));
        top.add(rating);
        form.add(top, BorderLayout.NORTH);
        form.add(new JScrollPane(comments), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, form, "Supervisor feedback",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                repository.save(new SupervisorFeedback(UUID.randomUUID().toString(),
                        internship.getInternshipId(), user.getUserId(),
                        Integer.parseInt(rating.getText()), comments.getText(), LocalDateTime.now()));
                JOptionPane.showMessageDialog(this, "Feedback saved.");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(),
                        "Could not save feedback", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createDocumentListPanel(User user) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        MongoActivityRepository repository = new MongoActivityRepository(connection.database());
        JButton upload = new JButton("Register document");
        upload.addActionListener(event -> registerDocument(repository, user, panel));
        panel.add(upload);
        panel.add(Box.createVerticalStrut(10));
        for (DocumentRecord document : repository.documentsFor(user.getUserId())) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CARD_BG);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 230)),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)));

            JLabel text = new JLabel(document.getName() + " | " + document.getPath());
            text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            row.add(text, BorderLayout.CENTER);

            JLabel badge = new JLabel(document.isVerified() ? "Verified" : "Pending review");
            badge.setOpaque(true);
            badge.setBackground(!document.isVerified()
                    ? new Color(255, 245, 204)
                    : new Color(220, 255, 236));
            badge.setForeground(!document.isVerified()
                    ? new Color(142, 92, 0)
                    : new Color(12, 96, 60));
            badge.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            row.add(badge, BorderLayout.EAST);
            panel.add(row);
            panel.add(Box.createVerticalStrut(10));
        }
        return panel;
    }

    private void registerDocument(MongoActivityRepository repository, User user, JPanel panel) {
        JTextField name = new JTextField(22);
        JTextField path = new JTextField(22);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Document name:"));
        form.add(name);
        form.add(new JLabel("File path or URL:"));
        form.add(path);
        if (JOptionPane.showConfirmDialog(this, form, "Register document",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                repository.save(new DocumentRecord(UUID.randomUUID().toString(),
                        studentInternshipId(user), user.getUserId(), name.getText(),
                        path.getText(), LocalDateTime.now(), false));
                updateStudentModule("My Documents");
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage(),
                        "Could not register document", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createProgressLogPanel(User user) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        MongoActivityRepository repository = new MongoActivityRepository(connection.database());
        JButton submit = new JButton("Submit progress report");
        submit.addActionListener(event -> submitReport(repository, user));
        panel.add(submit);
        panel.add(Box.createVerticalStrut(10));
        for (ProgressReport report : repository.reportsFor(user.getUserId())) {
            JPanel row = new JPanel(new BorderLayout(12, 12));
            row.setBackground(CARD_BG);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 230)),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)));

            JLabel title = new JLabel(report.getTitle());
            title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            row.add(title, BorderLayout.NORTH);

            JProgressBar progress = new JProgressBar(0, 100);
            progress.setValue(100);
            progress.setStringPainted(true);
            progress.setForeground(ACCENT_COLOR);
            row.add(progress, BorderLayout.CENTER);

            JLabel summary = new JLabel(report.getContent());
            summary.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            summary.setForeground(new Color(80, 94, 108));
            row.add(summary, BorderLayout.SOUTH);
            panel.add(row);
            panel.add(Box.createVerticalStrut(10));
        }
        return panel;
    }

    private JPanel createPlaceholderPanel(String moduleName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JLabel msg = new JLabel(moduleName + " is planned for a later implementation phase.");
        msg.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        panel.add(msg, BorderLayout.CENTER);
        return panel;
    }

    private void addCard(JPanel container, String title, String description) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JLabel cardTitle = new JLabel(title);
        cardTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        card.add(cardTitle, BorderLayout.NORTH);
        card.add(new JLabel("<html>" + description + "</html>"), BorderLayout.CENTER);
        container.add(card);
    }

    private static final class VisualSummaryPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final User user;

        private VisualSummaryPanel(User user) {
            this.user = user;
            setPreferredSize(new Dimension(0, 145));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 210, 210)),
                    BorderFactory.createEmptyBorder(10, 14, 8, 14)));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D canvas = (Graphics2D) graphics.create();
            canvas.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            canvas.setColor(new Color(45, 55, 72));
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            canvas.drawString("Visual overview", 14, 22);

            int[] values = chartValues();
            String[] labels = chartLabels();
            int chartLeft = 24;
            int chartBottom = getHeight() - 28;
            int chartHeight = 78;
            int barWidth = Math.max(28, (getWidth() - 80) / values.length - 18);
            for (int index = 0; index < values.length; index++) {
                int x = chartLeft + index * (barWidth + 18);
                int barHeight = chartHeight * values[index] / 100;
                int y = chartBottom - barHeight;
                canvas.setColor(new Color(66, 133, 244));
                canvas.fillRoundRect(x, y, barWidth, barHeight, 8, 8);
                canvas.setColor(new Color(70, 70, 70));
                canvas.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
                canvas.drawString(values[index] + "%", x + 4, y - 5);
                canvas.drawString(labels[index], x, chartBottom + 17);
            }
            canvas.dispose();
        }

        private int[] chartValues() {
            switch (user.getRole()) {
                case STUDENT:
                    return new int[]{60, 75, 50, 80};
                case FACULTY:
                    return new int[]{75, 66, 82, 55};
                case INDUSTRY_SUPERVISOR:
                    return new int[]{75, 83, 60, 70};
                case ADMINISTRATOR:
                    return new int[]{94, 75, 88, 96};
                default:
                    return new int[]{0, 0, 0, 0};
            }
        }

        private String[] chartLabels() {
            return new String[]{"Progress", "Docs", "Reviews", "Tasks"};
        }
    }

    private Map<String, String> sampleData(User user) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("Profile", "Name: " + user.getFullName()
                + "<br>User ID: " + user.getUserId()
                + "<br>Email: " + user.getEmail());

        switch (user.getRole()) {
            case STUDENT:
                data.put("Internship", "Company: TechNova Solutions<br>"
                        + "Position: Java Intern<br>Status: Active");
                data.put("Documents", "Uploaded: Offer Letter, ID Proof<br>"
                        + "Pending: Joining Report");
                data.put("Progress", "Reports submitted: 3<br>"
                        + "Current completion: 60%");
                break;
            case FACULTY:
                data.put("Students", "Assigned students: 12<br>"
                        + "Active internships: 9");
                data.put("Pending Reviews", "Progress reports: 4<br>"
                        + "Evaluations: 2");
                data.put("Reports", "Monthly summary: Ready<br>"
                        + "Last updated: Today");
                break;
            case INDUSTRY_SUPERVISOR:
                data.put("Assigned Interns", "Interns assigned: 3<br>"
                        + "Active projects: 3");
                data.put("Feedback", "Pending feedback: 1<br>"
                        + "Submitted feedback: 5");
                data.put("Current Cycle", "Review period: Mid-term<br>"
                        + "Next review: 15 Oct 2026");
                break;
            case ADMINISTRATOR:
                data.put("Users", "Total users: 48<br>"
                        + "Active accounts: 45");
                data.put("System Records", "Internships: 18<br>"
                        + "Documents: 64");
                data.put("Reports", "System status: Operational<br>"
                        + "Last backup: Today");
                break;
            default:
                throw new IllegalStateException("Unsupported user role.");
        }
        return data;
    }

    private String[] navigationItems(User user) {
        switch (user.getRole()) {
            case STUDENT:
                return new String[]{"My Profile", "My Internship", "My Documents", "Progress Logs"};
            case FACULTY:
                return new String[]{"My Profile", "Student Internships", "Reports"};
            case INDUSTRY_SUPERVISOR:
                return new String[]{"My Profile", "Assigned Interns", "Feedback"};
            case ADMINISTRATOR:
                return new String[]{"User Management", "System Records", "Reports"};
            default:
                throw new IllegalStateException("Unsupported user role.");
        }
    }

    private void showPendingMessage(String module) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                module + " is planned for a later implementation phase.",
                "Module placeholder",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        dispose();
        if (connection == null) {
            new LoginFrame(new AuthenticationService()).setVisible(true);
        } else {
            new LoginFrame(new AuthenticationService(connection), connection).setVisible(true);
        }
    }
}
