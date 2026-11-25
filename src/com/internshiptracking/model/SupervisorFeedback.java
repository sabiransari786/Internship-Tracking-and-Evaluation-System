package com.internshiptracking.model;

import com.internshiptracking.exceptions.ValidationException;

import java.time.LocalDateTime;

public final class SupervisorFeedback {

    private final String feedbackId;
    private final String internshipId;
    private final String supervisorId;
    private final int rating;
    private final String comments;
    private final LocalDateTime submittedAt;

    public SupervisorFeedback(String feedbackId, String internshipId, String supervisorId,
                              int rating, String comments, LocalDateTime submittedAt) {
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5.");
        }
        this.feedbackId = required(feedbackId, "Feedback ID");
        this.internshipId = required(internshipId, "Internship ID");
        this.supervisorId = required(supervisorId, "Supervisor ID");
        this.rating = rating;
        this.comments = required(comments, "Comments");
        this.submittedAt = submittedAt;
    }

    public String getFeedbackId() { return feedbackId; }
    public String getInternshipId() { return internshipId; }
    public String getSupervisorId() { return supervisorId; }
    public int getRating() { return rating; }
    public String getComments() { return comments; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
        return value.trim();
    }
}
