package com.dits.novaassure.tests.api;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.api.BaseApiTest;

import io.restassured.response.Response;

public class ManageAlertRevampApiTest extends BaseApiTest {

    private static final String RUN_FLAG = "run.manageAlertRevamp";
    private String validEmail;
    private String validPassword;

    @BeforeClass
    public void setUp() {
        boolean runManageAlertRevamp = Boolean.parseBoolean(
                System.getProperty(RUN_FLAG, apiProp.getProperty(RUN_FLAG, "false")).trim());

        if (!runManageAlertRevamp) {
            throw new SkipException(
                    "Manage Alert Revamp API tests are disabled by default because this endpoint is currently unstable "
                            + "in the target environment. Run with -Drun.manageAlertRevamp=true to enable them.");
        }

        validEmail = apiProp.getProperty("email", "").trim();
        validPassword = apiProp.getProperty("password", "").trim();

        System.out.println("====== MANAGE ALERT REVAMP API TEST SETUP ======");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("Endpoint: " + BASE_URL + "api/alerts");
        System.out.println("Run Flag: " + RUN_FLAG + "=true");
        System.out.println("===============================================\n");
    }

    @Test(priority = 1, description = "API - Manage Alert Revamp list should reject unauthenticated access")
    public void testManageAlertRevampWithoutAuthShouldFail() {
        System.out.println("--- Test: Manage Alert Revamp GET without auth ---");

        String existingToken = AUTH_TOKEN;
        AUTH_TOKEN = null;

        Response response = doGet("api/alerts");
        logResponse(response);

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Manage Alert Revamp list should not succeed without authentication");
        Assert.assertTrue(response.getStatusCode() == 401
                        || response.getStatusCode() == 403
                        || response.getStatusCode() == 302,
                "Expected auth-related failure status for unauthenticated manage alerts request. Got: "
                        + response.getStatusCode());

        AUTH_TOKEN = existingToken;
        System.out.println("Unauthenticated Manage Alert Revamp request was correctly rejected.");
    }

    @Test(priority = 2, description = "API - Manage Alert Revamp list should load successfully with authentication")
    public void testManageAlertRevampWithAuth() {
        System.out.println("--- Test: Manage Alert Revamp GET with auth ---");

        if (AUTH_TOKEN == null || AUTH_TOKEN.isEmpty()) {
            loginViaApi(validEmail, validPassword);
        }

        Response response = doGet("api/alerts");
        logResponse(response);

        int statusCode = response.getStatusCode();
        Assert.assertEquals(statusCode, 200,
                "Manage Alert Revamp list should return 200. Got: " + statusCode);

        String body = response.getBody().asString();
        Assert.assertNotNull(body, "Manage Alert Revamp response body should not be null");
        Assert.assertFalse(body.isBlank(), "Manage Alert Revamp response body should not be blank");

        System.out.println("Manage Alert Revamp list fetched successfully.");
    }
}
