package com.internshiptracking.gui;

import com.internshiptracking.exceptions.AuthenticationException;
import com.internshiptracking.model.User;
import com.internshiptracking.services.AuthenticationService;
import com.internshiptracking.services.MongoConnection;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AuthenticationService authenticationService;
    private final MongoConnection connection;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame(AuthenticationService authenticationService) {
        this(authenticationService, null);
    }

    public LoginFrame(AuthenticationService authenticationService, MongoConnection connection) {
        super("Internship Tracking and Evaluation System - Login");
        this.authenticationService = authenticationService;
        this.connection = connection;
        buildInterface();
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new BorderLayout(12, 18));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel(
                "<html><h1>Internship Tracking</h1>"
                        + "<p>Sign in to continue</p></html>");
        heading.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        content.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        addComponent(fields, new JLabel("Username:"), 0, 0);
        addComponent(fields, usernameField, 1, 0);
        addComponent(fields, new JLabel("Password:"), 0, 1);
        addComponent(fields, passwordField, 1, 1);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(event -> login());
        addComponent(fields, loginButton, 1, 2);
        content.add(fields, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private void addComponent(
            JPanel panel, java.awt.Component component, int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.insets = new Insets(6, 6, 6, 6);
        constraints.anchor = GridBagConstraints.WEST;
        panel.add(component, constraints);
    }

    private void login() {
        try {
            User user = authenticationService.login(
                    usernameField.getText(),
                    new String(passwordField.getPassword()));
            dispose();
            new DashboardFrame(user, connection).setVisible(true);
        } catch (AuthenticationException exception) {
            JOptionPane.showMessageDialog(
                    this, exception.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
