package com.dits.novaassure.jira;

import java.util.Properties;

import com.dits.novaassure.config.ConfigManager;

public final class JiraConfig {

    private final boolean enabled;
    private final String baseUrl;
    private final String email;
    private final String apiToken;
    private final String issueKey;
    private final String projectKey;
    private final String jql;
    private final boolean attachReport;
    private final boolean attachScreenshotOnFailure;

    private JiraConfig(
            boolean enabled,
            String baseUrl,
            String email,
            String apiToken,
            String issueKey,
            String projectKey,
            String jql,
            boolean attachReport,
            boolean attachScreenshotOnFailure) {
        this.enabled = enabled;
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.email = trimToNull(email);
        this.apiToken = trimToNull(apiToken);
        this.issueKey = trimToNull(issueKey);
        this.projectKey = trimToNull(projectKey);
        this.jql = trimToNull(jql);
        this.attachReport = attachReport;
        this.attachScreenshotOnFailure = attachScreenshotOnFailure;
    }

    public static JiraConfig load() {
        Properties properties = ConfigManager.loadProperties();
        return new JiraConfig(
                Boolean.parseBoolean(properties.getProperty("jira.enabled", "false").trim()),
                properties.getProperty("jira.baseUrl"),
                properties.getProperty("jira.email"),
                properties.getProperty("jira.apiToken"),
                properties.getProperty("jira.issueKey"),
                properties.getProperty("jira.projectKey"),
                properties.getProperty("jira.jql"),
                Boolean.parseBoolean(properties.getProperty("jira.attachReport", "true").trim()),
                Boolean.parseBoolean(properties.getProperty("jira.attachScreenshotOnFailure", "true").trim()));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isReady() {
        return enabled && baseUrl != null && email != null && apiToken != null;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getEmail() {
        return email;
    }

    public String getApiToken() {
        return apiToken;
    }

    public String getIssueKey() {
        return issueKey;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public String getJql() {
        return jql;
    }

    public boolean shouldAttachReport() {
        return attachReport;
    }

    public boolean shouldAttachScreenshotOnFailure() {
        return attachScreenshotOnFailure;
    }

    private static String normalizeBaseUrl(String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return null;
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
