package com.dits.novaassure.tests.api;

import io.restassured.response.Response;	
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.api.BaseApiTest;

public class LoginApiTest extends BaseApiTest {

    private String validEmail;
    private String validPassword;

    @BeforeClass
    public void setUp() {
    
        validEmail = apiProp.getProperty("email", "").trim();
        validPassword = apiProp.getProperty("password", "").trim();

        System.out.println("====== API TEST SETUP ======");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("Test Email: " + validEmail);
        System.out.println("============================\n");
    }

    // ===================================================================
    // TEST 1: Login with valid credentials
    // ===================================================================
    // This is the equivalent of your Selenium test "verifyLoginWithValidCredentials"
    // but instead of opening Chrome and clicking, we just send a POST request.
    //
    // What we send:
    //   POST https://fleet.dev.novaassure.com/api/auth/login
    //   Body: {"email": "anshul.gil@ditstek.com", "password": "anshu@!gil"}
    //
    // What we expect back:
    //   Status: 200
    //   Body: {"accessToken": "eyJhbG...", ...}
    // ===================================================================
    @Test(priority = 1, description = "API - Login with valid credentials")
    public void testLoginWithValidCredentials() {
        System.out.println("--- Test: Login with valid credentials ---");

        // Step 1: Send the login request
        Response response = doPost("api/auth/login",
                "{\"email\":\"" + validEmail + "\",\"password\":\"" + validPassword + "\"}");

        // Step 2: Print what the server returned (for debugging)
        logResponse(response);

        // Step 3: Verify the response
        // 200 means "OK, successful"
        Assert.assertEquals(response.getStatusCode(), 200,
                "Login should return status 200. Got: " + response.getStatusCode());

        // Check that we got a token back
        String accessToken = response.jsonPath().getString("accessToken");
        Assert.assertNotNull(accessToken, "Response should contain an accessToken");
        Assert.assertFalse(accessToken.isEmpty(), "accessToken should not be empty");

        System.out.println("Login successful! Token received.");

        // Store the token so other tests can use it
        AUTH_TOKEN = accessToken;
    }

    // ===================================================================
    // TEST 2: Login with invalid email
    // ===================================================================
    // This is the equivalent of your Selenium test "verifyLoginWithInvalidEmail"
    // In Selenium: clear cookies, navigate to login, type wrong email, click login,
    //              wait for error message, check text
    // In API: one line — send request, check status code. Done!
    // ===================================================================
    @Test(priority = 2, description = "API - Login with invalid email should fail")
    public void testLoginWithInvalidEmail() {
        System.out.println("--- Test: Login with invalid email ---");

        Response response = doPost("api/auth/login",
                "{\"email\":\"fakeemail@doesnotexist.com\",\"password\":\"WrongPass123\"}");

        logResponse(response);

        // Should NOT return 200 — login should fail
        // Common failure codes: 401 (Unauthorized) or 400 (Bad Request)
        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Login with invalid email should NOT return 200");

        System.out.println("Correctly rejected invalid email. Status: " + response.getStatusCode());
    }

    // ===================================================================
    // TEST 3: Login with valid email but wrong password
    // ===================================================================
    @Test(priority = 3, description = "API - Login with wrong password should fail")
    public void testLoginWithWrongPassword() {
        System.out.println("--- Test: Login with wrong password ---");

        Response response = doPost("api/auth/login",
                "{\"email\":\"" + validEmail + "\",\"password\":\"CompletelyWrongPassword123!\"}");

        logResponse(response);

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Login with wrong password should NOT return 200");

        System.out.println("Correctly rejected wrong password. Status: " + response.getStatusCode());
    }

    // ===================================================================
    // TEST 4: Login with empty body
    // ===================================================================
    @Test(priority = 4, description = "API - Login with empty body should fail")
    public void testLoginWithEmptyBody() {
        System.out.println("--- Test: Login with empty body ---");

        Response response = doPost("api/auth/login", "{}");

        logResponse(response);

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Login with empty body should NOT return 200");

        System.out.println("Correctly rejected empty login. Status: " + response.getStatusCode());
    }

    // ===================================================================
    // TEST 5: Use the token to access a protected endpoint
    // ===================================================================
    // This test shows the REAL power of API testing:
    // After login, use the token to call another API.
    //
    // This is from your Postman collection:
    //   GET {{base_url}}api/global-reports/organization/list
    //   Header: Authorization: Bearer <token>
    //
    // In Selenium, getting the org list requires:
    //   Login → Switch to Admin → Click Org Management → Click Organizations → scrape table
    //   = ~30 seconds
    //
    // With API: ONE request, ~1 second. Same data.
    // ===================================================================
    @Test(priority = 5, description = "API - Get Organization List (authenticated)")
    public void testGetOrganizationList() {
        System.out.println("--- Test: Get Organization List ---");

        // Make sure we're logged in first (token from test 1)
        if (AUTH_TOKEN == null || AUTH_TOKEN.isEmpty()) {
            loginViaApi(validEmail, validPassword);
        }

        // Send GET request to the organization list endpoint
        Response response = doGet("api/global-reports/organization/list");

        logResponse(response);

        // Verify we got a successful response
        Assert.assertEquals(response.getStatusCode(), 200,
                "Organization list should return 200. Got: " + response.getStatusCode());

        // Verify the response is not empty
        String body = response.getBody().asString();
        Assert.assertFalse(body.isEmpty(), "Organization list response should not be empty");

        System.out.println("Organization list fetched successfully!");
    }
}
