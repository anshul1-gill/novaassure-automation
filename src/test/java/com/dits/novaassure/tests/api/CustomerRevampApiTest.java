package com.dits.novaassure.tests.api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.api.BaseApiTest;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class CustomerRevampApiTest extends BaseApiTest {

    private String validEmail;
    private String validPassword;
    private static Integer newCustomerId;
    private String customerName;

    @BeforeClass
    public void setUp() {
        validEmail = apiProp.getProperty("email", "").trim();
        validPassword = apiProp.getProperty("password", "").trim();

        System.out.println("====== CUSTOMER REVAMP API TEST SETUP ======");
        System.out.println("Base URL: " + BASE_URL);
        
        // Ensure we are logged in
        loginViaApi(validEmail, validPassword);
        
        // Generate dynamic data
        customerName = "API_" + RandomDataGenerator.orgTitle();
        System.out.println("============================================\n");
    }

    @Test(priority = 1, description = "API - Get All Customers")
    public void testGetAllCustomers() {
        System.out.println("--- Test: Get All Customers ---");
        Response response = doGet("api/admin/customers");
        logResponse(response);
        
        Assert.assertEquals(response.getStatusCode(), 200, "Should return status 200");
        Assert.assertNotNull(response.jsonPath().get("data"), "Response should contain data");
    }

    @Test(priority = 2, description = "API - Add Customer")
    public void testAddCustomer() {
        System.out.println("--- Test: Add Customer ---");
        
        String payload = "{\n" +
                "    \"type\": \"Default\",\n" +
                "    \"name\": \"" + customerName + "\",\n" +
                "    \"customerProfileId\": 24,\n" +
                "    \"defaultAssetType\": \"\",\n" +
                "    \"status\": \"ACTIVE\",\n" +
                "    \"trial\": true,\n" +
                "    \"locale\": \"en_US\",\n" +
                "    \"isMetric\": true,\n" +
                "    \"timezone\": \"Asia/Kolkata\",\n" +
                "    \"is24HourFormat\": true,\n" +
                "    \"mapType\": \"ROADMAP\",\n" +
                "    \"latitude\": 28.6139,\n" +
                "    \"longitude\": 77.2090,\n" +
                "    \"zoomLevel\": 12,\n" +
                "    \"dataRetentionDays\": 90,\n" +
                "    \"mapRefreshIntervalSeconds\": 60,\n" +
                "    \"settings\": [\"ENABLE_ALERTS\", \"ALLOW_EXPORT\"],\n" +
                "    \"description\": \"Customer added via automated API test\"\n" +
                "  }";

        Response response = doPost("api/admin/customers/add", payload);
        logResponse(response);
        
        // Sometimes APIs return 201 Created or 200 OK
        int status = response.getStatusCode();
        Assert.assertTrue(status == 201 || status == 200, "Add Customer failed with status: " + status);
        
        // Capture the new customer ID for subsequent tests
        try {
            newCustomerId = response.jsonPath().getInt("data.id");
            System.out.println("Created Customer ID: " + newCustomerId);
        } catch (Exception e) {
            System.out.println("Could not extract customer ID from response.");
        }
    }

    @Test(priority = 3, dependsOnMethods = "testAddCustomer", description = "API - Get Customer Detail")
    public void testGetCustomerDetail() {
        if (newCustomerId == null) {
            Assert.fail("Skipping test: No customer ID available from testAddCustomer");
        }
        
        System.out.println("--- Test: Get Customer Detail for ID: " + newCustomerId + " ---");
        Response response = doGet("api/admin/customers/" + newCustomerId);
        logResponse(response);
        
        Assert.assertEquals(response.getStatusCode(), 200, "Should return status 200");
    }

    @Test(priority = 4, dependsOnMethods = "testAddCustomer", description = "API - Update Customer")
    public void testUpdateCustomer() {
        if (newCustomerId == null) {
            Assert.fail("Skipping test: No customer ID available from testAddCustomer");
        }
        
        System.out.println("--- Test: Update Customer for ID: " + newCustomerId + " ---");
        
        String updatePayload = "{\n" +
                "    \"type\": \"Default\",\n" +
                "    \"name\": \"" + customerName + "_Updated\",\n" +
                "    \"customerProfileId\": 24,\n" +
                "    \"status\": \"ACTIVE\",\n" +
                "    \"trial\": false,\n" +
                "    \"isMetric\": true,\n" +
                "    \"timezone\": \"UTC\",\n" +
                "    \"zoomLevel\": 10\n" +
                "  }";

        Response response = doPut("api/admin/customers/" + newCustomerId, updatePayload);
        logResponse(response);
        
        Assert.assertEquals(response.getStatusCode(), 200, "Update should return status 200");
    }

    @Test(priority = 5, dependsOnMethods = "testAddCustomer", description = "API - Delete Customer")
    public void testDeleteCustomer() {
        if (newCustomerId == null) {
            Assert.fail("Skipping test: No customer ID available from testAddCustomer");
        }
        
        System.out.println("--- Test: Delete Customer for ID: " + newCustomerId + " ---");
        Response response = doDelete("api/admin/customers/" + newCustomerId);
        logResponse(response);
        
        // Some APIs return 204 No Content for delete
        int status = response.getStatusCode();
        Assert.assertTrue(status == 200 || status == 204, "Delete failed with status: " + status);
        
        System.out.println("Customer deleted successfully!");
    }
}
