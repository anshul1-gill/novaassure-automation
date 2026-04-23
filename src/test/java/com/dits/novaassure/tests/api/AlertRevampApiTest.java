package com.dits.novaassure.tests.api;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.api.BaseApiTest;

import io.restassured.response.Response;

public class AlertRevampApiTest extends BaseApiTest {

    private String validEmail;
    private String validPassword;

    @BeforeClass
    public void setUp() {
        validEmail = apiProp.getProperty("email", "").trim();
        validPassword = apiProp.getProperty("password", "").trim();

        System.out.println("====== ALERT REVAMP API TEST SETUP ======");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("Endpoint: " + BASE_URL + "api/alerts");
        System.out.println("=========================================\n");
    }

    @Test(priority = 1, description = "API - Alert Revamp POST without payload currently returns method not allowed")
    public void testAlertRevampWithoutAuthReturnsMethodNotAllowed() {
        System.out.println("--- Test: Alert Revamp POST without auth and without payload ---");

        String existingToken = AUTH_TOKEN;
        AUTH_TOKEN = null;

        Response response = doPost("api/alerts");
        logResponse(response);

        Assert.assertEquals(response.getStatusCode(), 405,
                "Current Alert Revamp POST without payload is expected to return 405");

        AUTH_TOKEN = existingToken;
        System.out.println("Alert Revamp POST without payload returned expected status: 405");
    }

    @Test(priority = 2, description = "API - Alert Revamp POST with authentication currently returns method not allowed")
    public void testAlertRevampWithAuthReturnsMethodNotAllowed() {
        System.out.println("--- Test: Alert Revamp POST with auth and without payload ---");

        if (AUTH_TOKEN == null || AUTH_TOKEN.isEmpty()) {
            loginViaApi(validEmail, validPassword);
        }

        Response response = doPost("api/alerts");
        logResponse(response);

        int statusCode = response.getStatusCode();

        Assert.assertEquals(statusCode, 405,
                "Current Alert Revamp POST without payload is expected to return 405 even with auth");

        String body = response.getBody().asString();
        Assert.assertNotNull(body, "Response body should not be null");
        Assert.assertFalse(body.isBlank(), "Response body should not be blank");

        System.out.println("Authenticated Alert Revamp POST without payload returned expected status: " + statusCode);
    }
}
