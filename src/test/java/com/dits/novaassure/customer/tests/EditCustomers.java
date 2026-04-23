package com.dits.novaassure.customer.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerDetailPage;
import com.dits.novaassure.pages.CustomerRevamp;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class EditCustomers extends BaseTest {

    private CustomerRevamp customerRevamp;
    private CustomerDetailPage customerDetailPage;

    private String customerName;
    private String updatedCustomerName;
    private String selectedTimezone;
    private final String updatedTrial = "True";
    private final String[] preferredTimezones = {
            "Asia/Kolkata",
            "Los Angeles",
            "America/Los_Angeles",
            "UTC"
    };
    private final String updatedLatitude = "28";
    private final String updatedLongitude = "77";
    private final String updatedZoom = "10";
    private final String updatedGraceSpeed = "9";
    private final String updatedMapRefresh = "45";

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

        dashboardPage.switchToAdmin();
        Thread.sleep(2000);

        customerRevamp = new CustomerRevamp(driver);
    }

    @Test(priority = 1, description = "Navigate to Customers Revamping page for edit flow")
    public void verifyNavigateToCustomersRevamp() throws InterruptedException {
        customerRevamp.navigateToCustomersRevamp();
        Assert.assertTrue(driver.getCurrentUrl().contains("customer"),
                "Should navigate to customer revamp page. URL: " + driver.getCurrentUrl());
    }

    @Test(priority = 2, dependsOnMethods = "verifyNavigateToCustomersRevamp",
            description = "Edit the top customer from the Customer Revamp list")
    public void verifyEditCustomer() throws InterruptedException {
        customerName = customerRevamp.getTopCustomerName();
        updatedCustomerName = RandomDataGenerator.customerName();

        System.out.println("======= EDIT TEST DATA =======");
        System.out.println("Original Customer Name : " + customerName);
        System.out.println("Updated Customer Name  : " + updatedCustomerName);
        System.out.println("Updated Trial          : " + updatedTrial);
        System.out.println("Preferred Timezones    : " + String.join(", ", preferredTimezones));
        System.out.println("Updated Latitude       : " + updatedLatitude);
        System.out.println("Updated Longitude      : " + updatedLongitude);
        System.out.println("Updated Zoom           : " + updatedZoom);
        System.out.println("Updated Grace Speed    : " + updatedGraceSpeed);
        System.out.println("Updated Map Refresh    : " + updatedMapRefresh);
        System.out.println("==============================");

        customerRevamp.openTopCustomer();
        customerRevamp.clickEditCustomer();
        customerRevamp.enterName(updatedCustomerName);
        customerRevamp.selectTrial(updatedTrial);
        customerRevamp.enterLatitude(updatedLatitude);
        customerRevamp.enterLongitude(updatedLongitude);
        customerRevamp.enterZoom(updatedZoom);
        selectedTimezone = customerRevamp.selectFirstAvailableTimezone(preferredTimezones);
        System.out.println("Selected Timezone      : " + (selectedTimezone == null ? "No change" : selectedTimezone));
        customerRevamp.enterGraceSpeed(updatedGraceSpeed);
        customerRevamp.enterMapRefresh(updatedMapRefresh);
        customerRevamp.clickUpdateButton();

        customerRevamp.navigateToCustomersRevamp();
        customerRevamp.openCustomerByName(updatedCustomerName);

        customerDetailPage = new CustomerDetailPage(driver);
        customerDetailPage.waitForLoaded(updatedCustomerName);

        Assert.assertTrue(customerDetailPage.containsExactVisibleText(updatedCustomerName),
                "Updated customer name should be visible on detail page");
        Assert.assertFalse(customerDetailPage.containsExactVisibleText(customerName),
                "Old customer name should not be visible on updated detail page");

        if (selectedTimezone != null) {
            Assert.assertTrue(customerDetailPage.containsAnyText(getExpectedTimezoneTexts(selectedTimezone)),
                    "Updated timezone should be visible on detail page");
        } else {
            System.out.println("Skipping timezone assertion because no preferred timezone was available.");
        }

    }

    private String[] getExpectedTimezoneTexts(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return new String[0];
        }

        if ("Los Angeles".equalsIgnoreCase(timezone) || "America/Los_Angeles".equalsIgnoreCase(timezone)) {
            return new String[] { "Los Angeles", "America/Los_Angeles", "Los_Angeles" };
        }

        if ("Asia/Kolkata".equalsIgnoreCase(timezone)) {
            return new String[] { "Asia/Kolkata", "Kolkata" };
        }

        if ("UTC".equalsIgnoreCase(timezone)) {
            return new String[] { "UTC" };
        }

        return new String[] { timezone };
    }
}
