package com.internshiptracking.model;

import com.internshiptracking.exceptions.ValidationException;

import java.time.LocalDateTime;

public final class ProgressReport {

    private final String reportId;
    private final String internshipId;
    private final String studentId;
    private final String title;
    private final String content;
    private final LocalDateTime submittedAt;

    public ProgressReport(String reportId, String internshipId, String studentId,
                          String title, String content, LocalDateTime submittedAt) {
        this.reportId = required(reportId, "Report ID");
        this.internshipId = required(internshipId, "Internship ID");
        this.studentId = required(studentId, "Student ID");
        this.title = required(title, "Report title");
        this.content = required(content, "Report content");
        this.submittedAt = submittedAt;
    }

    public String getReportId() { return reportId; }
    public String getInternshipId() { return internshipId; }
    public String getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
        return value.trim();
    }
}
