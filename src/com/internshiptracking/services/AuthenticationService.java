package com.internshiptracking.services;

import com.internshiptracking.exceptions.AuthenticationException;
import com.internshiptracking.model.Administrator;
import com.internshiptracking.model.Faculty;
import com.internshiptracking.model.IndustrySupervisor;
import com.internshiptracking.model.Student;
import com.internshiptracking.model.User;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Phase 1 in-memory authentication foundation.
 * A persistent repository and password hashing can be added without changing
 * the GUI contract in a later phase.
 */
public class AuthenticationService {

    private final Map<String, User> usersByUsername;

    public AuthenticationService() {
        Map<String, User> users = new HashMap<>();
        addDemoUsers(users);
        usersByUsername = Collections.unmodifiableMap(users);
    }

    public User login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username is required.");
        }
        User user = usersByUsername.get(username.trim());
        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }
        user.authenticate(password);
        return user;
    }

    private void addDemoUsers(Map<String, User> users) {
        users.put("student1", new Student(
                "S001", "Mohd Sabir", "student@example.com",
                "student1", "student123", "ENR001"));
        users.put("faculty1", new Faculty(
                "F001", "Dr. Faculty Coordinator", "faculty@example.com",
                "faculty1", "faculty123", "Computer Engineering"));
        users.put("supervisor1", new IndustrySupervisor(
                "I001", "Industry Mentor", "mentor@example.com",
                "supervisor1", "supervisor123", "Example Technologies"));
        users.put("admin1", new Administrator(
                "A001", "System Administrator", "admin@example.com",
                "admin1", "admin123"));
    }
}
