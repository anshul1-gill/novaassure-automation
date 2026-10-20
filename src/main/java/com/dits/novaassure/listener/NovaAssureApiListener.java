package com.dits.novaassure.listener;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class NovaAssureApiListener implements ITestListener {
    private static final String API_URL = "http://localhost:8000/api/events/";
    private final HttpClient httpClient;
    private String runIdStr;

    public NovaAssureApiListener() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.runIdStr = System.getenv("NOVAASSURE_RUN_ID");
        if (this.runIdStr == null || this.runIdStr.isEmpty()) {
            System.out.println("[NovaAssureApiListener] NOVAASSURE_RUN_ID is missing. Live events will NOT be posted to the Control Center.");
        }
    }

    private void postEvent(String phase, String status, String details) {
        if (runIdStr == null || runIdStr.isEmpty()) {
            return;
        }

        try {
            int runId = Integer.parseInt(runIdStr);
            // Escape details for JSON
            String safeDetails = details.replace("\"", "\\\"").replace("\n", "\\n");
            String jsonPayload = String.format(
                "{\"run_id\": %d, \"agent_name\": \"NovaAssure Automation\", \"phase\": \"%s\", \"status\": \"%s\", \"message\": \"%s\"}",
                runId, phase, status, safeDetails
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() != 200) {
                            System.err.println("[NovaAssureApiListener] Failed to post event. Status code: " + response.statusCode());
                        }
                    });
        } catch (Exception e) {
            System.err.println("[NovaAssureApiListener] Exception while posting event: " + e.getMessage());
        }
    }

    @Override
    public void onStart(ITestContext context) {
        postEvent("TEST_SUITE", "STARTED", "Starting test suite: " + context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        postEvent("TEST_EXECUTION", "RUNNING", "Running test: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        postEvent("TEST_EXECUTION", "PASSED", "Test passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String errorMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error";
        postEvent("TEST_EXECUTION", "FAILED", "Test failed: " + result.getName() + " | Error: " + errorMsg);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        postEvent("TEST_EXECUTION", "SKIPPED", "Test skipped: " + result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        String summary = String.format("Suite finished. Passed: %d, Failed: %d, Skipped: %d", passed, failed, skipped);
        
        postEvent("TEST_SUITE", "COMPLETED", summary);
    }
}
