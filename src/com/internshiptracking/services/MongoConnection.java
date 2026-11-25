package com.internshiptracking.services;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public final class MongoConnection implements AutoCloseable {

    private final MongoClient client;
    private final MongoDatabase database;

    public MongoConnection() {
        String uri = System.getenv().getOrDefault(
                "MONGODB_URI",
                "mongodb://localhost:27017/?serverSelectionTimeoutMS=5000&connectTimeoutMS=5000");
        String databaseName = System.getenv().getOrDefault(
                "MONGODB_DATABASE", "internship_tracking");
        client = MongoClients.create(uri);
        database = client.getDatabase(databaseName);
    }

    public MongoDatabase database() {
        return database;
    }

    @Override
    public void close() {
        client.close();
    }
}
