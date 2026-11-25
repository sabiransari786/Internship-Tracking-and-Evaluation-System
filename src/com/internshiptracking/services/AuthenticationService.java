package com.internshiptracking.services;

import com.internshiptracking.exceptions.AuthenticationException;
import com.internshiptracking.model.Administrator;
import com.internshiptracking.model.Faculty;
import com.internshiptracking.model.IndustrySupervisor;
import com.internshiptracking.model.Student;
import com.internshiptracking.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.bson.Document;

/**
 * Authentication facade. The no-argument constructor remains available for
 * the lightweight command-line checks; the application uses MongoDB.
 */
public class AuthenticationService {

    private final Map<String, User> usersByUsername;
    private final MongoUserRepository repository;

    public AuthenticationService() {
        Map<String, User> users = new HashMap<>();
        addDemoUsers(users);
        usersByUsername = users;
        repository = null;
    }

    public AuthenticationService(MongoConnection connection) {
        usersByUsername = null;
        repository = new MongoUserRepository(connection.database());
        seed(repository);
    }

    public User login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username is required.");
        }
        if (repository != null) {
            return loginFromDatabase(username.trim(), password);
        }
        User user = usersByUsername.get(username.trim());
        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }
        user.authenticate(password);
        return user;
    }

    private User loginFromDatabase(String username, String password)
            throws AuthenticationException {
        Optional<Document> result = repository.findByUsername(username);
        if (!result.isPresent()
                || !result.get().getBoolean("active", true)
                || !PasswordHasher.matches(password, result.get().getString("passwordHash"))) {
            throw new AuthenticationException("Invalid username or password.");
        }
        return toUser(result.get());
    }

    private User toUser(Document document) {
        String role = document.getString("role");
        String commonPassword = document.getString("passwordHash");
        if ("STUDENT".equals(role)) {
            return new Student(document.getString("userId"), document.getString("fullName"),
                    document.getString("email"), document.getString("username"), commonPassword,
                    document.getString("enrollmentNumber"));
        }
        if ("FACULTY".equals(role)) {
            return new Faculty(document.getString("userId"), document.getString("fullName"),
                    document.getString("email"), document.getString("username"), commonPassword,
                    document.getString("department"));
        }
        if ("INDUSTRY_SUPERVISOR".equals(role)) {
            return new IndustrySupervisor(document.getString("userId"),
                    document.getString("fullName"), document.getString("email"),
                    document.getString("username"), commonPassword,
                    document.getString("organization"));
        }
        return new Administrator(document.getString("userId"), document.getString("fullName"),
                document.getString("email"), document.getString("username"), commonPassword);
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

    private void seed(MongoUserRepository users) {
        if (users.findAll().isEmpty()) {
            users.save(MongoUserRepository.user("S001", "Mohd Sabir",
                    "student@example.com", "student1", "student123",
                    com.internshiptracking.model.Role.STUDENT, "enrollmentNumber", "ENR001"));
            users.save(MongoUserRepository.user("F001", "Dr. Faculty Coordinator",
                    "faculty@example.com", "faculty1", "faculty123",
                    com.internshiptracking.model.Role.FACULTY, "department",
                    "Computer Engineering"));
            users.save(MongoUserRepository.user("I001", "Industry Mentor",
                    "mentor@example.com", "supervisor1", "supervisor123",
                    com.internshiptracking.model.Role.INDUSTRY_SUPERVISOR,
                    "organization", "Example Technologies"));
            users.save(MongoUserRepository.user("A001", "System Administrator",
                    "admin@example.com", "admin1", "admin123",
                    com.internshiptracking.model.Role.ADMINISTRATOR, "profile", "system"));
        }
    }
}
