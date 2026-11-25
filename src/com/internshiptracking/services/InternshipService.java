package com.internshiptracking.services;

import com.internshiptracking.exceptions.ValidationException;
import com.internshiptracking.model.Internship;
import com.internshiptracking.model.InternshipStatus;

import java.util.List;

public final class InternshipService {

    private final MongoInternshipRepository repository;

    public InternshipService(MongoInternshipRepository repository) {
        this.repository = repository;
    }

    public List<Internship> listForFaculty() {
        return repository.findAll();
    }

    public void decide(String internshipId, InternshipStatus status, String feedback) {
        for (Internship internship : repository.findAll()) {
            if (internship.getInternshipId().equals(internshipId)) {
                internship.updateFacultyDecision(status, feedback);
                repository.save(internship);
                return;
            }
        }
        throw new ValidationException("Internship was not found.");
    }
}
