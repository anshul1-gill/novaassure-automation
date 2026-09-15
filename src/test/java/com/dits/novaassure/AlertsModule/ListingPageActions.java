package com.dits.novaassure.AlertsModule;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.AlertsPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class ListingPageActions extends BaseTest {

    private AlertsPage alertsPage;

    @BeforeClass(alwaysRun = true)
    public void setUp() throws InterruptedException {
        // 1. Login
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in. URL: " + driver.getCurrentUrl());

        // 2. Go to Admin side, org, and switch to Customer (Republic)
        dashboardPage.switchToAdmin();
        
        AdminOrganizationPage adminOrgPage = new AdminOrganizationPage(driver);
        adminOrgPage.navigateToOrganizations();
        adminOrgPage.searchOrganization("Republic");
        adminOrgPage.clickFirstOrganization();
        adminOrgPage.openActionsDropdown();
        adminOrgPage.clickSwitchOrganization();
        Thread.sleep(3000);
        
        // After switching org in Admin, go back to the Customer side
        dashboardPage.switchToCustomer();
        System.out.println("Switched back to Customer side (Republic). URL: " + driver.getCurrentUrl());

        alertsPage = new AlertsPage(driver);
    }

    @Test(priority = 1, description = "Create 5 alerts and go back to listing screen")
    public void testBulkCreateAlerts() throws InterruptedException {
        // Navigate to Alerts module revamp once at the beginning
        alertsPage.clickAlertsSidebar();
        alertsPage.navigateToManageAlertsRevamp();
        Thread.sleep(2000);

        // Loop 5 times to create 5 distinct alerts
        for (int i = 1; i <= 5; i++) {
            alertsPage.clickAddAlert();
            
            // Step 1
            alertsPage.enterAlertName("AUTO-BULK-ALERT-00" + i);
            alertsPage.selectAlertType("Fill level");
            alertsPage.selectStatus("Active");
            alertsPage.selectComparisonType("Greater than");
            alertsPage.enterThreshold("80");
            alertsPage.clickNext();
            
            // Step 2
            alertsPage.toggleCheckbox("all");
            alertsPage.clickSet247();
            alertsPage.enterRepeatInterval("3600");
            alertsPage.toggleCheckbox("notifyEmail");
            alertsPage.clickNext();
            
            // Step 3
            alertsPage.selectVehicle("Test Asset 1");
            alertsPage.selectGroup("AUTO-ASSET-GP-2299");
            alertsPage.selectUser("Anshul Gill");
            
            // Save Alert
            alertsPage.clickSaveAlert();
            Thread.sleep(3000); // Wait for detail page to load
            
            // Click "Back to Alerts" to return to the listing screen
            alertsPage.clickBackToAlerts();
            Thread.sleep(2000); // Wait for listing screen to reload
            System.out.println("PASS: Created alert " + i + " and returned to listing screen.");
        }
        
        ScreenshotUtils.captureScreenshot(driver, "bulk_alerts_created");
    }

    @Test(priority = 2, dependsOnMethods = "testBulkCreateAlerts", description = "Bulk Delete the 5 created alerts")
    public void testBulkDeleteAlerts() throws InterruptedException {
        // We should be on the listing page. 
        // 1. Select the top 5 checkboxes
        for (int i = 1; i <= 5; i++) {
            alertsPage.selectListingCheckbox(i);
        }
        
        ScreenshotUtils.captureScreenshot(driver, "listing_checkboxes_selected");
        
        // 2. Click Actions Dropdown
        alertsPage.clickListingActions();
        
        // 3. Click Bulk Delete
        alertsPage.clickBulkDelete();
        
        // 4. Confirm the deletion (if there is a confirmation modal)
        alertsPage.confirmDelete();
        
        ScreenshotUtils.captureScreenshot(driver, "bulk_alerts_deleted");
        System.out.println("PASS: Successfully performed bulk deletion of the 5 alerts.");
    }
}
