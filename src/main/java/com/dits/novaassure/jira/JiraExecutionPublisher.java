package com.dits.novaassure.jira;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.ITestResult;

public final class JiraExecutionPublisher {

    private static final JiraConfig CONFIG = JiraConfig.load();
    private static final JiraClient CLIENT = CONFIG.isReady() ? new JiraClient(CONFIG) : null;
    private static final Set<String> TOUCHED_ISSUES = ConcurrentHashMap.newKeySet();
    private static final Path EXTENT_REPORT_PATH = Paths.get(
            System.getProperty("user.dir"),
            "reports",
            "TestExecutionReport.html");
    private static volatile boolean configWarningPrinted;

    private JiraExecutionPublisher() {
    }

    public static void publishSuccess(ITestResult result) {
        publishResult(result, "PASSED", null, null);
    }

    public static void publishFailure(ITestResult result, String screenshotPath) {
        String failureReason = null;
        if (result != null && result.getThrowable() != null) {
            failureReason = result.getThrowable().getMessage();
        }
        publishResult(result, "FAILED", failureReason, screenshotPath);
    }

    public static void publishSkipped(ITestResult result) {
        String skipReason = null;
        if (result != null && result.getThrowable() != null) {
            skipReason = result.getThrowable().getMessage();
        }
        publishResult(result, "SKIPPED", skipReason, null);
    }

    public static void publishRunReport() {
        if (!isReadyForPublishing() || !CONFIG.shouldAttachReport()) {
            return;
        }

        if (TOUCHED_ISSUES.isEmpty()) {
            String defaultIssueKey = CONFIG.getIssueKey();
            if (defaultIssueKey != null) {
                TOUCHED_ISSUES.add(defaultIssueKey);
            }
        }

        for (String issueKey : TOUCHED_ISSUES) {
            CLIENT.addAttachment(issueKey, EXTENT_REPORT_PATH);
        }
    }

    private static void publishResult(ITestResult result, String status, String reason, String screenshotPath) {
        if (!isReadyForPublishing() || result == null) {
            return;
        }

        String issueKey = resolveIssueKey(result);
        if (issueKey == null) {
            return;
        }

        TOUCHED_ISSUES.add(issueKey);
        CLIENT.addComment(issueKey, buildComment(result, status, reason));

        if ("FAILED".equals(status) && CONFIG.shouldAttachScreenshotOnFailure() && screenshotPath != null) {
            CLIENT.addAttachment(issueKey, Paths.get(screenshotPath));
        }
    }

    private static boolean isReadyForPublishing() {
        if (!CONFIG.isEnabled()) {
            return false;
        }
        if (CLIENT != null) {
            return true;
        }
        if (!configWarningPrinted) {
            configWarningPrinted = true;
            System.out.println("[Jira] Jira publishing is enabled but configuration is incomplete."
                    + " Please provide jira.baseUrl, jira.email, and jira.apiToken.");
        }
        return false;
    }

    private static String resolveIssueKey(ITestResult result) {
        Method javaMethod = result.getMethod().getConstructorOrMethod().getMethod();
        if (javaMethod != null) {
            JiraIssue methodAnnotation = javaMethod.getAnnotation(JiraIssue.class);
            if (methodAnnotation != null && !methodAnnotation.value().trim().isEmpty()) {
                return methodAnnotation.value().trim();
            }
        }

        Class<?> realClass = result.getTestClass().getRealClass();
        if (realClass != null) {
            JiraIssue classAnnotation = realClass.getAnnotation(JiraIssue.class);
            if (classAnnotation != null && !classAnnotation.value().trim().isEmpty()) {
                return classAnnotation.value().trim();
            }
        }

        String defaultIssueKey = CONFIG.getIssueKey();
        if (defaultIssueKey != null && !defaultIssueKey.isBlank()) {
            return defaultIssueKey.trim();
        }

        return null;
    }

    private static String buildComment(ITestResult result, String status, String reason) {
        StringBuilder builder = new StringBuilder();
        builder.append("[Automation Execution]").append('\n')
                .append("Suite: ").append(result.getTestContext().getSuite().getName()).append('\n')
                .append("Test: ").append(result.getTestContext().getName()).append('\n')
                .append("Class: ").append(result.getTestClass().getName()).append('\n')
                .append("Method: ").append(result.getMethod().getMethodName()).append('\n')
                .append("Status: ").append(status).append('\n')
                .append("Started: ").append(formatTime(result.getStartMillis())).append('\n')
                .append("Finished: ").append(formatTime(result.getEndMillis())).append('\n')
                .append("DurationMs: ").append(Math.max(0, result.getEndMillis() - result.getStartMillis())).append('\n');

        if (reason != null && !reason.isBlank()) {
            builder.append("Reason: ").append(reason.trim()).append('\n');
        }

        builder.append("Report: reports/TestExecutionReport.html");
        return builder.toString();
    }

    private static String formatTime(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(millis));
    }
}
