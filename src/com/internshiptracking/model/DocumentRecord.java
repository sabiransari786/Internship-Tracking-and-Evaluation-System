package com.internshiptracking.model;

import com.internshiptracking.exceptions.ValidationException;

import java.time.LocalDateTime;

public final class DocumentRecord {

    private final String documentId;
    private final String internshipId;
    private final String studentId;
    private final String name;
    private final String path;
    private final LocalDateTime uploadedAt;
    private boolean verified;

    public DocumentRecord(String documentId, String internshipId, String studentId,
                          String name, String path, LocalDateTime uploadedAt,
                          boolean verified) {
        this.documentId = required(documentId, "Document ID");
        this.internshipId = required(internshipId, "Internship ID");
        this.studentId = required(studentId, "Student ID");
        this.name = required(name, "Document name");
        this.path = required(path, "Document path");
        this.uploadedAt = uploadedAt;
        this.verified = verified;
    }

    public String getDocumentId() { return documentId; }
    public String getInternshipId() { return internshipId; }
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getPath() { return path; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public boolean isVerified() { return verified; }
    public void verify() { verified = true; }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
        return value.trim();
    }
}
