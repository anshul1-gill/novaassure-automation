package com.dits.novaassure.xray;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.json.JSONObject;

import com.dits.novaassure.config.ConfigManager;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * REST API client for Jira Xray Cloud (v2 API).
 * Handles OAuth 2.0 authentication and automated TestNG execution results import.
 *
 * Security First: Credentials are never hardcoded and tokens are masked in logs.
 */
public class XrayCloudClient {

    public static final String XRAY_CLOUD_BASE_URL = "https://xray.cloud.getxray.app/api/v2";

    private final String clientId;
    private final String clientSecret;
    private final String projectKey;
    private String cachedToken;

    public XrayCloudClient() {
        Properties props = ConfigManager.loadProperties();
        this.clientId = getSetting("XRAY_CLIENT_ID", props.getProperty("xray.clientId"));
        this.clientSecret = getSetting("XRAY_CLIENT_SECRET", props.getProperty("xray.clientSecret"));
        this.projectKey = getSetting("XRAY_PROJECT_KEY", props.getProperty("xray.projectKey", "NOV"));
    }

    public XrayCloudClient(String clientId, String clientSecret, String projectKey) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.projectKey = projectKey != null ? projectKey : "NOV";
    }

    public boolean isConfigured() {
        return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
    }

    /**
     * Authenticates with Xray Cloud using OAuth 2.0 Client Credentials.
     * Returns a 24-hour scoped JWT bearer token.
     */
    public synchronized String authenticate() {
        if (!isConfigured()) {
            System.out.println("[Xray] Cannot authenticate: XRAY_CLIENT_ID or XRAY_CLIENT_SECRET is missing.");
            return null;
        }

        try {
            JSONObject authBody = new JSONObject();
            authBody.put("client_id", clientId.trim());
            authBody.put("client_secret", clientSecret.trim());

            Response response = RestAssured.given()
                    .baseUri(XRAY_CLOUD_BASE_URL)
                    .header("Content-Type", "application/json")
                    .body(authBody.toString())
                    .post("/authenticate");

            if (response.getStatusCode() == 200) {
                this.cachedToken = response.getBody().asString().replace("\"", "").trim();
                System.out.println("[Xray] Authentication successful. Token acquired.");
                return this.cachedToken;
            } else {
                System.err.println("[Xray] Authentication failed with status " + response.getStatusCode() + ": " + response.getBody().asString());
                return null;
            }
        } catch (Exception e) {
            System.err.println("[Xray] Error during authentication: " + e.getMessage());
            return null;
        }
    }

    /**
     * Uploads testng-results.xml to Xray Cloud to automatically create/update Test Execution,
     * map individual tests, and update test statuses in Jira.
     */
    public Response importTestNgResults(Path testngResultsPath, String testPlanKey, String fixVersion, String revision) {
        if (!isConfigured()) {
            System.out.println("[Xray] Upload skipped: Xray Cloud credentials not configured.");
            return null;
        }

        if (testngResultsPath == null || !Files.exists(testngResultsPath)) {
            System.err.println("[Xray] Test results file not found: " + testngResultsPath);
            return null;
        }

        String token = authenticate();
        if (token == null) {
            System.err.println("[Xray] Cannot import results: unable to acquire bearer token.");
            return null;
        }

        File resultsFile = testngResultsPath.toFile();
        System.out.println("[Xray] Uploading TestNG results from " + resultsFile.getAbsolutePath() + " to project " + projectKey);

        RequestSpecification request = RestAssured.given()
                .baseUri(XRAY_CLOUD_BASE_URL)
                .header("Authorization", "Bearer " + token)
                .queryParam("projectKey", projectKey);

        if (testPlanKey != null && !testPlanKey.isBlank()) {
            request.queryParam("testPlanKey", testPlanKey.trim());
        }
        if (fixVersion != null && !fixVersion.isBlank()) {
            request.queryParam("fixVersion", fixVersion.trim());
        }
        if (revision != null && !revision.isBlank()) {
            request.queryParam("revision", revision.trim());
        }

        Response response = request
                .header("Content-Type", "text/xml")
                .body(resultsFile)
                .post("/import/execution/testng");

        int status = response.getStatusCode();
        if (status == 200 || status == 201) {
            System.out.println("[Xray] Execution import succeeded! Response: " + response.getBody().asString());
        } else {
            System.err.println("[Xray] Execution import failed with HTTP " + status + ": " + response.getBody().asString());
        }

        return response;
    }

    private static String getSetting(String envName, String propValue) {
        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        String sysProp = System.getProperty(envName);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        return propValue != null ? propValue.trim() : null;
    }
}
