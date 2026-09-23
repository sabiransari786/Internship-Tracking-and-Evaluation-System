package com.internshiptracking.model;

import com.internshiptracking.exceptions.AuthenticationException;
import com.internshiptracking.exceptions.ValidationException;
import com.internshiptracking.interfaces.Authenticatable;
import com.internshiptracking.interfaces.RoleAware;

/**
 * Common account state and behavior for every system role.
 */
public abstract class User implements Authenticatable, RoleAware {

    private final String userId;
    private String fullName;
    private String email;
    private final String username;
    private final String password;

    protected User(
            String userId,
            String fullName,
            String email,
            String username,
            String password) {
        this.userId = requireText(userId, "User ID");
        this.fullName = requireText(fullName, "Full name");
        this.email = requireText(email, "Email");
        this.username = requireText(username, "Username");
        this.password = requireText(password, "Password");
    }

    @Override
    public void authenticate(String password) throws AuthenticationException {
        if (password == null || !this.password.equals(password)) {
            throw new AuthenticationException("Invalid username or password.");
        }
    }

    public abstract String getDashboardTitle();

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = requireText(email, "Email");
    }

    public String getUsername() {
        return username;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }
}

