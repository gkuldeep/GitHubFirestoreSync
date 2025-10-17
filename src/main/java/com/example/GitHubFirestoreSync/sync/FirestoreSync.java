package com.example.GitHubFirestoreSync.sync;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;

import java.util.List;
import java.util.Map;

public class FirestoreSync {

    private final Firestore firestore;
    private final String collectionName;

    public FirestoreSync(Firestore firestore, String collectionName) {
        this.firestore = firestore;
        this.collectionName = collectionName;
    }

    public void syncIssues(List<Map<String, Object>> issues) throws Exception {
        for (Map<String, Object> issue : issues) {
            Long issueId = (Long) issue.get("id");

            ApiFuture<QuerySnapshot> future = firestore.collection(collectionName)
                    .whereEqualTo("id", issueId)
                    .get();

            List<?> existing = future.get().getDocuments();
            if (existing.isEmpty()) {
                firestore.collection(collectionName)
                        .document(String.valueOf(issueId))
                        .set(issue);
                System.out.println("Added issue: " + issue.get("title"));
            } else {
                System.out.println("Skipped duplicate: " + issue.get("title"));
            }
        }
    }
}

