package com.internshiptracking.model;

public class Faculty extends User {

    private String department;

    public Faculty(
            String userId,
            String fullName,
            String email,
            String username,
            String password,
            String department) {
        super(userId, fullName, email, username, password);
        this.department = department;
    }

    @Override
    public Role getRole() {
        return Role.FACULTY;
    }

    @Override
    public String getDashboardTitle() {
        return "Faculty Dashboard";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}

