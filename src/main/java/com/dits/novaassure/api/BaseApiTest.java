package com.dits.novaassure.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.FileInputStream;
import java.util.Properties;

/**
 * Base class for all API tests.
 * Provides RestAssured setup, authentication, and common HTTP methods.
 */
public class BaseApiTest {

    protected static String BASE_URL;
    protected static String AUTH_TOKEN;
    protected static Properties apiProp;

    static {
        loadApiProperties();
    }

    private static void loadApiProperties() {
        apiProp = new Properties();
        try {
            FileInputStream fis = new FileInputStream("./src/test/resource/config/config.properties");
            apiProp.load(fis);
            BASE_URL = apiProp.getProperty("api.baseUrl", "https://fleet.dev.novaassure.com/api");
        } catch (Exception e) {
            System.out.println("Failed to load API properties: " + e.getMessage());
            BASE_URL = "https://fleet.dev.novaassure.com/api";
        }
    }

    /**
     * Create a base request with common headers.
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
     * Login via API and store the auth token.
     */
    protected void loginViaApi(String email, String password) {
        Response response = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Content-Type", "application/json")
                .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .post("/auth/login");

        if (response.getStatusCode() == 200) {
            AUTH_TOKEN = response.jsonPath().getString("token");
            System.out.println("✅ API Login successful. Token acquired.");
        } else {
            System.out.println("❌ API Login failed. Status: " + response.getStatusCode());
            System.out.println("Response: " + response.getBody().asString());
        }
    }

    // ===== Common HTTP Methods =====

    protected Response doGet(String endpoint) {
        return getBaseRequest().get(endpoint);
    }

    protected Response doPost(String endpoint, String body) {
        return getBaseRequest().body(body).post(endpoint);
    }

    protected Response doPut(String endpoint, String body) {
        return getBaseRequest().body(body).put(endpoint);
    }

    protected Response doDelete(String endpoint) {
        return getBaseRequest().delete(endpoint);
    }

    protected Response doPatch(String endpoint, String body) {
        return getBaseRequest().body(body).patch(endpoint);
    }

    /**
     * Log response details for debugging.
     */
    protected void logResponse(Response response) {
        System.out.println("═══════════════════════════════════");
        System.out.println("📡 Status Code: " + response.getStatusCode());
        System.out.println("📝 Response Time: " + response.getTime() + "ms");
        System.out.println("📦 Body: " + response.getBody().asString());
        System.out.println("═══════════════════════════════════");
    }
}
