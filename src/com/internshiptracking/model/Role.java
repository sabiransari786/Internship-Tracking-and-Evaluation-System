package com.internshiptracking.model;

public enum Role {
    STUDENT("Student"),
    FACULTY("Faculty/Coordinator"),
    INDUSTRY_SUPERVISOR("Industry Supervisor/Mentor"),
    ADMINISTRATOR("Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

