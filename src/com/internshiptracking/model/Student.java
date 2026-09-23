package com.internshiptracking.model;

public class Student extends User {

    private String enrollmentNumber;

    public Student(
            String userId,
            String fullName,
            String email,
            String username,
            String password,
            String enrollmentNumber) {
        super(userId, fullName, email, username, password);
        this.enrollmentNumber = enrollmentNumber;
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    @Override
    public String getDashboardTitle() {
        return "Student Dashboard";
    }

    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }

    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }
}

