package com.internshiptracking.services;

import com.internshiptracking.model.Internship;
import com.internshiptracking.model.InternshipStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public final class MongoInternshipRepository {

    private final MongoCollection<Document> internships;

    public MongoInternshipRepository(MongoDatabase database) {
        internships = database.getCollection("internships");
        internships.createIndex(new Document("status", 1));
    }

    public List<Internship> findAll() {
        List<Internship> result = new ArrayList<>();
        for (Document document : internships.find()) {
            result.add(fromDocument(document));
        }
        return result;
    }

    public List<Internship> findByStudent(String studentId) {
        List<Internship> result = new ArrayList<>();
        for (Document document : internships.find(new Document("studentId", studentId))) {
            result.add(fromDocument(document));
        }
        return result;
    }

    public void save(Internship internship) {
        Document document = new Document("internshipId", internship.getInternshipId())
                .append("studentId", internship.getStudentId())
                .append("studentName", internship.getStudentName())
                .append("company", internship.getCompany())
                .append("title", internship.getTitle())
                .append("startDate", internship.getStartDate().toString())
                .append("endDate", internship.getEndDate().toString())
                .append("status", internship.getStatus().name())
                .append("facultyFeedback", internship.getFacultyFeedback());
        internships.replaceOne(new Document("internshipId", internship.getInternshipId()),
                document, new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }

    public void seedDemoData() {
        if (internships.countDocuments() == 0) {
            save(new Internship("IN001", "S001", "Mohd Sabir",
                    "Example Technologies", "Software Engineering Intern",
                    LocalDate.of(2026, 6, 1), LocalDate.of(2026, 8, 31),
                    InternshipStatus.SUBMITTED, ""));
        }
    }

    private static Internship fromDocument(Document document) {
        return new Internship(
                document.getString("internshipId"),
                document.getString("studentId"),
                document.getString("studentName"),
                document.getString("company"),
                document.getString("title"),
                LocalDate.parse(document.getString("startDate")),
                LocalDate.parse(document.getString("endDate")),
                InternshipStatus.valueOf(document.getString("status")),
                document.getString("facultyFeedback"));
    }
}
