package com.internshiptracking.model;

public class Administrator extends User {

    public Administrator(
            String userId,
            String fullName,
            String email,
            String username,
            String password) {
        super(userId, fullName, email, username, password);
    }

    @Override
    public Role getRole() {
        return Role.ADMINISTRATOR;
    }

    @Override
    public String getDashboardTitle() {
        return "Administrator Dashboard";
    }
}

