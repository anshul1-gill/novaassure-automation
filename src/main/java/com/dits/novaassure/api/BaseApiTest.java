package com.dits.novaassure.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Properties;

import com.dits.novaassure.config.ConfigManager;

/**
 * Base class for all API tests.
 * Provides RestAssured setup, authentication, and common HTTP methods.
 *
 * HOW IT WORKS:
 * ─────────────
 * 1. loadApiProperties() reads config.properties to get the base URL and credentials
 * 2. loginViaApi() sends POST to /api/auth/login → gets back an accessToken (JWT)
 * 3. getBaseRequest() automatically attaches that token to every request
 * 4. doGet(), doPost(), doPut(), doDelete() are shortcuts for HTTP methods
 *
 * EVERY API test class extends this, so auth is handled automatically.
 */
public class BaseApiTest {

    // Base URL for API requests (e.g., "https://fleet.dev.novaassure.com/")
    protected static String BASE_URL;

    // JWT token — stored after login, attached to all subsequent requests
    protected static String AUTH_TOKEN;

    // Properties loaded from config.properties
    protected static Properties apiProp;

    // Static block runs ONCE when class is loaded — loads config immediately
    static {
        loadApiProperties();
    }

    private static void loadApiProperties() {
        apiProp = ConfigManager.loadProperties();
        String configuredBaseUrl = firstNonBlank(
                apiProp.getProperty("api.baseUrl"),
                apiProp.getProperty("url"),
                "https://fleet.dev.novaassure.com/");
        BASE_URL = normalizeBaseUrl(configuredBaseUrl);
    }

    /**
     * Create a base request with:
     * - Base URL already set
     * - Content-Type: application/json
     * - Authorization: Bearer <token> (if logged in)
     *
     * Every doGet/doPost/etc. uses this, so you never have to set headers manually.
     */
    protected RequestSpecification getBaseRequest() {
        RequestSpecification request = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        if (AUTH_TOKEN != null && !AUTH_TOKEN.isEmpty()) {
            request.header("Authorization", "Bearer " + AUTH_TOKEN);
        }

        return request;
    }

    /**
     * Login via API and store the JWT access token.
     *
     * Matches Postman collection:
     *   POST {{base_url}}api/auth/login
     *   Body: {"email": "...", "password": "..."}
     *   Response: {"accessToken": "eyJhbG...", ...}
     */
    protected void loginViaApi(String email, String password) {
        System.out.println("\n====== API LOGIN ======");
        System.out.println("URL: " + BASE_URL + "api/auth/login");
        System.out.println("Email: " + email);

        Response response = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json")
                .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .post("api/auth/login");

        System.out.println("Status Code: " + response.getStatusCode());

        if (response.getStatusCode() == 200) {
            // Postman collection shows the response field is "accessToken"
            AUTH_TOKEN = response.jsonPath().getString("accessToken");
            System.out.println("API Login successful. Token acquired.");
            // SECURITY: Never log the actual token — it can be stolen from CI/CD logs
        } else {
            System.out.println("API Login failed. Status: " + response.getStatusCode());
            System.out.println("Response: " + response.getBody().asString());
        }
        System.out.println("========================\n");
    }

    // ===== Common HTTP Methods =====
    // These are shortcuts so you don't have to write RestAssured.given()... every time

    /** GET request — used to READ/FETCH data */
    protected Response doGet(String endpoint) {
        return getBaseRequest().get(endpoint);
    }

    /** POST request — used to CREATE new data */
    protected Response doPost(String endpoint, String body) {
        return getBaseRequest().body(body).post(endpoint);
    }

    /** POST request with no request body */
    protected Response doPost(String endpoint) {
        return getBaseRequest().post(endpoint);
    }

    /** PUT request — used to UPDATE/REPLACE data */
    protected Response doPut(String endpoint, String body) {
        return getBaseRequest().body(body).put(endpoint);
    }

    /** DELETE request — used to REMOVE data */
    protected Response doDelete(String endpoint) {
        return getBaseRequest().delete(endpoint);
    }

    /** PATCH request — used to PARTIALLY UPDATE data */
    protected Response doPatch(String endpoint, String body) {
        return getBaseRequest().body(body).patch(endpoint);
    }

    /**
     * Print response details for debugging.
     * Call this after any request to see what the server returned.
     */
    protected void logResponse(Response response) {
        System.out.println("====== API RESPONSE ======");
        System.out.println("Status Code  : " + response.getStatusCode());
        System.out.println("Response Time: " + response.getTime() + "ms");
        String body = maskSensitiveData(response.getBody().asString());
        if (body.length() > 500) {
            System.out.println("Body (first 500 chars): " + body.substring(0, 500) + "...");
        } else {
            System.out.println("Body: " + body);
        }
        System.out.println("==========================");
    }

    /**
     * Mask sensitive fields in response body before logging.
     *
     * WHY: If someone reads your Jenkins/CI logs, they should NOT see:
     *   - accessToken (can impersonate a user)
     *   - refreshToken (can generate new access tokens)
     *   - password (obvious)
     *
     * BEFORE: {"accessToken":"eyJhbGciOiJIUzM4NCJ9.abc123..."}
     * AFTER:  {"accessToken":"[MASKED]"}
     */
    private String maskSensitiveData(String body) {
        if (body == null || body.isEmpty()) return body;
        return body
                .replaceAll("(\"accessToken\":\")(.*?)(\")", "$1[MASKED]$3")
                .replaceAll("(\"refreshToken\":\")(.*?)(\")", "$1[MASKED]$3")
                .replaceAll("(\"password\":\")(.*?)(\")", "$1[MASKED]$3")
                .replaceAll("(\"token\":\")(.*?)(\")", "$1[MASKED]$3");
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String normalized = baseUrl.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("/api")) {
            normalized = normalized.substring(0, normalized.length() - 4);
        }
        return normalized + "/";
    }
}
