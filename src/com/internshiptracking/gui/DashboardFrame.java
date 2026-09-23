package com.internshiptracking.gui;

import com.internshiptracking.model.User;
import com.internshiptracking.services.AuthenticationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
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

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color SIDEBAR_COLOR = new Color(35, 52, 75);

    public DashboardFrame(User user) {
        super(user.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout());
        content.add(createSidebar(user), BorderLayout.WEST);
        content.add(createMainPanel(user), BorderLayout.CENTER);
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
            navigationButton.addActionListener(event ->
                    showPendingMessage(item));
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
        main.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JLabel heading = new JLabel(
                "<html><h1>Welcome, " + user.getFullName() + "</h1>"
                        + "<p>" + user.getRole().getDisplayName() + "</p></html>");
        heading.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        main.add(heading, BorderLayout.NORTH);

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
        new LoginFrame(new AuthenticationService()).setVisible(true);
    }
}
