package com.example.GitHubFirestoreSync.sync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.IOException;
import java.util.*;

public class GitHubClient {

    private static final String GITHUB_API_TEMPLATE = "https://api.github.com/repos/%s/%s/issues?state=all&per_page=30&page=%d";

    public static List<Map<String, Object>> fetchIssues(String owner, String repo, int count, int maxRetries) throws IOException, InterruptedException {
        List<Map<String, Object>> allIssues = new ArrayList<>();
        int page = 1;

        while (allIssues.size() < count) {
            String url = String.format(GITHUB_API_TEMPLATE, owner, repo, page);
            List<Map<String, Object>> issues = fetchWithRetry(url, maxRetries);

            if (issues.isEmpty()) break;
            allIssues.addAll(issues);
            if (issues.size() < 30) break;
            page++;
        }

        return allIssues.subList(0, Math.min(count, allIssues.size()));
    }

    private static List<Map<String, Object>> fetchWithRetry(String url, int maxRetries) throws InterruptedException {
        int attempt = 0;
        while (attempt < maxRetries) {
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                HttpGet request = new HttpGet(url);
                request.addHeader("Accept", "application/vnd.github+json");

                var response = client.execute(request);
                int status = response.getCode();
                if (status == 200) {
                    String json = EntityUtils.toString(response.getEntity());
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode nodes = mapper.readTree(json);

                    List<Map<String, Object>> issues = new ArrayList<>();
                    for (JsonNode node : nodes) {
                        if (node.has("pull_request")) continue; // skip PRs
                        issues.add(Map.of(
                                "id", node.get("id").asLong(),
                                "title", node.get("title").asText(),
                                "state", node.get("state").asText(),
                                "created_at", node.get("created_at").asText(),
                                "html_url", node.get("html_url").asText()
                        ));
                    }
                    return issues;
                } else {
                    System.err.println("GitHub API returned: " + status);
                }
            } catch (IOException | ParseException e) {
                System.err.println("Attempt " + (attempt + 1) + " failed: " + e.getMessage());
            }
            attempt++;
            Thread.sleep((long) Math.pow(2, attempt) * 500); // exponential backoff
        }
        return Collections.emptyList();
    }
}

