package com.internshiptracking.services;

import com.internshiptracking.model.Role;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MongoUserRepository {

    private final MongoCollection<Document> users;

    public MongoUserRepository(MongoDatabase database) {
        users = database.getCollection("users");
        users.createIndex(new Document("username", 1));
    }

    public Optional<Document> findByUsername(String username) {
        return Optional.ofNullable(users.find(new Document("username", username)).first());
    }

    public List<Document> findAll() {
        return users.find().into(new ArrayList<>());
    }

    public void save(Document user) {
        users.replaceOne(
                new Document("userId", user.getString("userId")),
                user,
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }

    public static Document user(
            String userId, String name, String email, String username,
            String password, Role role, String detailKey, String detailValue) {
        return new Document("userId", userId)
                .append("fullName", name)
                .append("email", email)
                .append("username", username)
                .append("passwordHash", PasswordHasher.hash(password))
                .append("role", role.name())
                .append(detailKey, detailValue)
                .append("active", true);
    }
}
