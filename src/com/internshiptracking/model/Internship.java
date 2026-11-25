package com.internshiptracking.model;

import com.internshiptracking.exceptions.ValidationException;

import java.time.LocalDate;

public final class Internship {

    private final String internshipId;
    private final String studentId;
    private final String studentName;
    private final String company;
    private final String title;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private InternshipStatus status;
    private String facultyFeedback;

    public Internship(String internshipId, String studentId, String studentName,
                      String company, String title, LocalDate startDate,
                      LocalDate endDate, InternshipStatus status, String facultyFeedback) {
        this.internshipId = required(internshipId, "Internship ID");
        this.studentId = required(studentId, "Student ID");
        this.studentName = required(studentName, "Student name");
        this.company = required(company, "Company");
        this.title = required(title, "Title");
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("End date cannot be before start date.");
        }
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.facultyFeedback = facultyFeedback == null ? "" : facultyFeedback.trim();
    }

    public String getInternshipId() { return internshipId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getCompany() { return company; }
    public String getTitle() { return title; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public InternshipStatus getStatus() { return status; }
    public String getFacultyFeedback() { return facultyFeedback; }

    public void updateFacultyDecision(InternshipStatus newStatus, String feedback) {
        if (newStatus != InternshipStatus.FACULTY_APPROVED
                && newStatus != InternshipStatus.FACULTY_REJECTED) {
            throw new ValidationException("Invalid faculty decision.");
        }
        status = newStatus;
        facultyFeedback = feedback == null ? "" : feedback.trim();
    }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
        return value.trim();
    }
}
