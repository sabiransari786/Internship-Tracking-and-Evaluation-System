package com.internshiptracking.services;

import com.internshiptracking.model.DocumentRecord;
import com.internshiptracking.model.ProgressReport;
import com.internshiptracking.model.SupervisorFeedback;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class MongoActivityRepository {

    private final MongoCollection<Document> documents;
    private final MongoCollection<Document> reports;
    private final MongoCollection<Document> feedback;

    public MongoActivityRepository(MongoDatabase database) {
        documents = database.getCollection("documents");
        reports = database.getCollection("progress_reports");
        feedback = database.getCollection("supervisor_feedback");
    }

    public List<DocumentRecord> documentsFor(String studentId) {
        List<DocumentRecord> result = new ArrayList<>();
        for (Document value : documents.find(new Document("studentId", studentId))) {
            result.add(new DocumentRecord(value.getString("documentId"),
                    value.getString("internshipId"), value.getString("studentId"),
                    value.getString("name"), value.getString("path"),
                    LocalDateTime.parse(value.getString("uploadedAt")),
                    value.getBoolean("verified", false)));
        }
        return result;
    }

    public List<DocumentRecord> documentsForInternship(String internshipId) {
        List<DocumentRecord> result = new ArrayList<>();
        for (Document value : documents.find(new Document("internshipId", internshipId))) {
            result.add(new DocumentRecord(value.getString("documentId"),
                    value.getString("internshipId"), value.getString("studentId"),
                    value.getString("name"), value.getString("path"),
                    LocalDateTime.parse(value.getString("uploadedAt")),
                    value.getBoolean("verified", false)));
        }
        return result;
    }

    public void save(DocumentRecord value) {
        documents.replaceOne(new Document("documentId", value.getDocumentId()),
                new Document("documentId", value.getDocumentId())
                        .append("internshipId", value.getInternshipId())
                        .append("studentId", value.getStudentId())
                        .append("name", value.getName()).append("path", value.getPath())
                        .append("uploadedAt", value.getUploadedAt().toString())
                        .append("verified", value.isVerified()),
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }

    public void verifyDocument(String documentId) {
        documents.updateOne(new Document("documentId", documentId),
                new Document("$set", new Document("verified", true)));
    }

    public List<ProgressReport> reportsFor(String studentId) {
        List<ProgressReport> result = new ArrayList<>();
        for (Document value : reports.find(new Document("studentId", studentId))) {
            result.add(new ProgressReport(value.getString("reportId"),
                    value.getString("internshipId"), value.getString("studentId"),
                    value.getString("title"), value.getString("content"),
                    LocalDateTime.parse(value.getString("submittedAt"))));
        }
        return result;
    }

    public List<ProgressReport> reportsForInternship(String internshipId) {
        List<ProgressReport> result = new ArrayList<>();
        for (Document value : reports.find(new Document("internshipId", internshipId))) {
            result.add(new ProgressReport(value.getString("reportId"),
                    value.getString("internshipId"), value.getString("studentId"),
                    value.getString("title"), value.getString("content"),
                    LocalDateTime.parse(value.getString("submittedAt"))));
        }
        return result;
    }

    public void save(ProgressReport value) {
        reports.insertOne(new Document("reportId", value.getReportId())
                .append("internshipId", value.getInternshipId())
                .append("studentId", value.getStudentId())
                .append("title", value.getTitle()).append("content", value.getContent())
                .append("submittedAt", value.getSubmittedAt().toString()));
    }

    public void save(SupervisorFeedback value) {
        feedback.replaceOne(new Document("feedbackId", value.getFeedbackId()),
                new Document("feedbackId", value.getFeedbackId())
                        .append("internshipId", value.getInternshipId())
                        .append("supervisorId", value.getSupervisorId())
                        .append("rating", value.getRating()).append("comments", value.getComments())
                        .append("submittedAt", value.getSubmittedAt().toString()),
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }
}
