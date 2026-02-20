package com.bwgjoseph.springbootdebeziummongodbes.test;

import com.bwgjoseph.springbootdebeziummongodbes.AbstractBaseIntegrationTest;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import io.debezium.config.Configuration;
import io.debezium.engine.ChangeEvent;
import io.debezium.engine.DebeziumEngine;
import io.debezium.engine.RecordChangeEvent;
import org.bson.Document;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestInstance(Lifecycle.PER_CLASS)
class MongoDebeziumIntegrationTest2 {

	private static DebeziumEngine<ChangeEvent<String, String>> engine;
    private static ExecutorService executor;

    private static final List<String> EVENTS = new CopyOnWriteArrayList<>();
    
    @Value("${spring.data.mongodb.uri}")
    public String mongoUri;

    @Test
    void shouldCaptureMongoChanges() throws Exception {

        // Connect to Testcontainer MongoDB
        try (MongoClient client = MongoClients.create(mongoUri)) {

            MongoDatabase db = client.getDatabase("test");
            MongoCollection<Document> users = db.getCollection("users");

            // --- Perform operations ---
            users.insertOne(new Document("name", "Alice"));
            users.updateOne(eq("name", "Alice"), set("name", "Bob"));
       

            
			System.out.println(users.countDocuments());

			// --- Wait for Debezium to capture events ---
			Awaitility.await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> assertThat(EVENTS).isNotEmpty());

			// --- Verify CDC payload ---
			System.out.println("Captured events:");
			EVENTS.forEach(System.out::println);

			assertThat(EVENTS.stream().anyMatch(e -> e.contains("\"op\":\"c\""))).isTrue(); // insert
			assertThat(EVENTS.stream().anyMatch(e -> e.contains("\"op\":\"u\""))).isTrue(); // update


        }
    }
}
