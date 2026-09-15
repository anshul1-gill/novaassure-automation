package com.dits.novaassure.jira;

import java.nio.file.Files;
import java.nio.file.Path;

import org.json.JSONObject;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class JiraClient {

    private final JiraConfig config;

    public JiraClient(JiraConfig config) {
        this.config = config;
    }

    public boolean addComment(String issueKey, String commentBody) {
        if (!config.isReady() || isBlank(issueKey) || isBlank(commentBody)) {
            return false;
        }

        JSONObject requestBody = new JSONObject();
        requestBody.put("body", commentBody);

        Response response = baseRequest()
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .post("/rest/api/2/issue/{issueKey}/comment", issueKey.trim());

        return isSuccess(response, "add comment", issueKey);
    }

    public boolean addAttachment(String issueKey, Path filePath) {
        if (!config.isReady() || isBlank(issueKey) || filePath == null || !Files.exists(filePath)) {
            return false;
        }

        Response response = baseRequest()
                .header("X-Atlassian-Token", "no-check")
                .multiPart("file", filePath.toFile())
                .post("/rest/api/2/issue/{issueKey}/attachments", issueKey.trim());

        return isSuccess(response, "add attachment", issueKey);
    }

    public Response searchIssues(String jql, int maxResults) {
        if (!config.isReady() || isBlank(jql)) {
            return null;
        }

        return baseRequest()
                .queryParam("jql", jql.trim())
                .queryParam("maxResults", Math.max(1, maxResults))
                .get("/rest/api/2/search");
    }

    private RequestSpecification baseRequest() {
        return RestAssured.given()
                .baseUri(config.getBaseUrl())
                .auth().preemptive().basic(config.getEmail(), config.getApiToken())
                .header("Accept", "application/json");
    }

    private boolean isSuccess(Response response, String operation, String issueKey) {
        if (response == null) {
            System.out.println("[Jira] Unable to " + operation + " for issue " + issueKey + ": no response.");
            return false;
        }

        int statusCode = response.getStatusCode();
        if (statusCode >= 200 && statusCode < 300) {
            return true;
        }

        String responseBody;
        try {
            responseBody = response.getBody().asString();
        } catch (Exception ignored) {
            responseBody = "<unavailable>";
        }

        System.out.println("[Jira] Failed to " + operation + " for issue " + issueKey
                + ". Status: " + statusCode + ". Response: " + responseBody);
        return false;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
