package com.example.GitHubFirestoreSync;

import com.example.GitHubFirestoreSync.sync.FirestoreInitializer;
import com.example.GitHubFirestoreSync.sync.FirestoreSync;

import com.example.GitHubFirestoreSync.sync.GitHubClient;
import com.google.cloud.firestore.Firestore;
import java.util.List;
import java.util.Map;
public class GitHubFirestoreSyncApplication {

	public static void main(String[] args) {

		try {
			String serviceAccount = "";
			String owner = "microsoft";
			String repo = "vscode";
			int numIssues = 3;

			Firestore db = FirestoreInitializer.initialize(serviceAccount);
			System.out.printf("Fetching %d issues from %s/%s...\n", numIssues, owner, repo);

			List<Map<String, Object>> issues = GitHubClient.fetchIssues(owner, repo, numIssues, 3);

			FirestoreSync sync = new FirestoreSync(db, "github_issues");
			sync.syncIssues(issues);
			System.out.println("issues - " + issues);
			System.out.println(" Sync completed successfully!");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
