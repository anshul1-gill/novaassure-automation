package com.dits.novaassure.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Centralized configuration loader for UI and API automation.
 *
 * Lookup order:
 * 1. -Dconfig.file=/absolute/or/relative/path/to/config.properties
 * 2. NOVAASSURE_CONFIG_FILE environment variable
 * 3. src/test/resources/config/config.properties
 * 4. src/test/resource/config/config.properties (legacy location)
 * 5. classpath resource: config/config.properties
 *
 * After the file is loaded, system properties and environment variables
 * override individual keys so the suite can be run in a single Maven command.
 */
public final class ConfigManager {

    private static final String CONFIG_FILE_PROPERTY = "config.file";
    private static final String CONFIG_FILE_ENV = "NOVAASSURE_CONFIG_FILE";

    private static final String STANDARD_CONFIG_PATH = "src/test/resources/config/config.properties";
    private static final String LEGACY_CONFIG_PATH = "src/test/resource/config/config.properties";

    private static final Map<String, String> ENV_MAPPING = new LinkedHashMap<>();

    static {
        ENV_MAPPING.put("browser", "NOVAASSURE_BROWSER");
        ENV_MAPPING.put("url", "NOVAASSURE_URL");
        ENV_MAPPING.put("email", "NOVAASSURE_EMAIL");
        ENV_MAPPING.put("password", "NOVAASSURE_PASSWORD");
        ENV_MAPPING.put("api.baseUrl", "NOVAASSURE_API_BASE_URL");
        ENV_MAPPING.put("headless", "NOVAASSURE_HEADLESS");
        ENV_MAPPING.put("smtp.password", "NOVAASSURE_SMTP_PASSWORD");
        // When set, UI tests will use RemoteWebDriver (Selenium Grid/Standalone container)
        ENV_MAPPING.put("selenium.remoteUrl", "NOVAASSURE_SELENIUM_REMOTE_URL");
        ENV_MAPPING.put("jira.enabled", "NOVAASSURE_JIRA_ENABLED");
        ENV_MAPPING.put("jira.baseUrl", "NOVAASSURE_JIRA_BASE_URL");
        ENV_MAPPING.put("jira.email", "NOVAASSURE_JIRA_EMAIL");
        ENV_MAPPING.put("jira.apiToken", "NOVAASSURE_JIRA_API_TOKEN");
        ENV_MAPPING.put("jira.issueKey", "NOVAASSURE_JIRA_ISSUE_KEY");
        ENV_MAPPING.put("jira.projectKey", "NOVAASSURE_JIRA_PROJECT_KEY");
        ENV_MAPPING.put("jira.jql", "NOVAASSURE_JIRA_JQL");
        ENV_MAPPING.put("jira.attachReport", "NOVAASSURE_JIRA_ATTACH_REPORT");
        ENV_MAPPING.put("jira.attachScreenshotOnFailure", "NOVAASSURE_JIRA_ATTACH_SCREENSHOT_ON_FAILURE");
    }

    private ConfigManager() {
    }

    public static Properties loadProperties() {
        Properties properties = new Properties();

        Path activeConfigPath = getActiveConfigPath();
        if (activeConfigPath != null) {
            try (InputStream inputStream = Files.newInputStream(activeConfigPath)) {
                properties.load(inputStream);
            } catch (IOException e) {
                throw new IllegalStateException("Unable to load config file: " + activeConfigPath, e);
            }
        } else {
            try (InputStream inputStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream("config/config.properties")) {
                if (inputStream != null) {
                    properties.load(inputStream);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Unable to load config from classpath", e);
            }
        }

        applyOverrides(properties);
        applyDefaults(properties);
        return properties;
    }

    public static Path getActiveConfigPath() {
        String configuredPath = firstNonBlank(
                System.getProperty(CONFIG_FILE_PROPERTY),
                System.getenv(CONFIG_FILE_ENV));

        if (configuredPath != null) {
            Path customPath = Paths.get(configuredPath).toAbsolutePath().normalize();
            if (Files.exists(customPath)) {
                return customPath;
            }
            throw new IllegalStateException("Config file not found: " + customPath);
        }

        Path standardPath = Paths.get(STANDARD_CONFIG_PATH).toAbsolutePath().normalize();
        if (Files.exists(standardPath)) {
            return standardPath;
        }

        Path legacyPath = Paths.get(LEGACY_CONFIG_PATH).toAbsolutePath().normalize();
        if (Files.exists(legacyPath)) {
            return legacyPath;
        }

        return null;
    }

    public static Path getDefaultWritableConfigPath() {
        return Paths.get(STANDARD_CONFIG_PATH).toAbsolutePath().normalize();
    }

    private static void applyOverrides(Properties properties) {
        for (Map.Entry<String, String> entry : ENV_MAPPING.entrySet()) {
            String key = entry.getKey();
            String overrideValue = firstNonBlank(System.getProperty(key), System.getenv(entry.getValue()));
            if (overrideValue != null) {
                properties.setProperty(key, overrideValue.trim());
            }
        }
    }

    private static void applyDefaults(Properties properties) {
        properties.putIfAbsent("browser", "chrome");
        properties.putIfAbsent("headless", "false");
        properties.putIfAbsent("jira.enabled", "false");
        properties.putIfAbsent("jira.attachReport", "true");
        properties.putIfAbsent("jira.attachScreenshotOnFailure", "true");
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
