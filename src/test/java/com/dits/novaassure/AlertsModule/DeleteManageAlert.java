package com.dits.novaassure.AlertsModule;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.AlertsPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class DeleteManageAlert extends BaseTest {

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

    @Test(priority = 1, description = "Navigate to Alerts -> Manage Alerts (Revamp)")
    public void testNavigateToManageAlertsRevamp() throws InterruptedException {
        alertsPage.clickAlertsSidebar();
        alertsPage.navigateToManageAlertsRevamp();
        ScreenshotUtils.captureScreenshot(driver, "manage_alerts_revamp_loaded");
        System.out.println("PASS: Successfully navigated to Manage Alerts revamp module.");
    }

    @Test(priority = 2, dependsOnMethods = "testNavigateToManageAlertsRevamp", description = "Fill Create Alert Step 1: Basic Information")
    public void testCreateAlertStep1_BasicInfo() throws InterruptedException {
        alertsPage.clickAddAlert();
        alertsPage.enterAlertName("AUTO-ALERT-DELETE-TEST");
        alertsPage.selectAlertType("Fill level");
        alertsPage.selectStatus("Active");
        alertsPage.selectComparisonType("Greater than");
        alertsPage.enterThreshold("80");
        alertsPage.clickNext();
        System.out.println("PASS: Step 1 (Basic Information) filled and proceeded to next step.");
    }

    @Test(priority = 3, dependsOnMethods = "testCreateAlertStep1_BasicInfo", description = "Fill Create Alert Step 2: Notification Schedule")
    public void testCreateAlertStep2_NotificationSchedule() throws InterruptedException {
        alertsPage.toggleCheckbox("all");
        alertsPage.clickSet247();
        alertsPage.enterRepeatInterval("3600");
        alertsPage.toggleCheckbox("notifyEmail");
        alertsPage.toggleCheckbox("notifySms");
        alertsPage.clickNext();
        System.out.println("PASS: Step 2 (Notification Schedule) filled and proceeded to next step.");
    }

    @Test(priority = 4, dependsOnMethods = "testCreateAlertStep2_NotificationSchedule", description = "Fill Create Alert Step 3: Assignments and Save")
    public void testCreateAlertStep3_Assignments() throws InterruptedException {
        alertsPage.selectVehicle("Test Asset 1");
        alertsPage.selectGroup("AUTO-ASSET-GP-2299");
        alertsPage.selectUser("Anshul Gill");
        
        // Save the alert (this will redirect to the alert detail page)
        alertsPage.clickSaveAlert();
        System.out.println("PASS: Step 3 (Assignments) filled and alert creation submitted.");
    }
    
    @Test(priority = 5, dependsOnMethods = "testCreateAlertStep3_Assignments", description = "Verify Delete Flow from Detail Page")
    public void testDeleteAlert() throws InterruptedException {
        // Wait for the detail page to load after saving
        Thread.sleep(3000);
        
        // Click the Delete button
        alertsPage.clickDeleteButton();
        
        // If there is a confirmation pop-up, this will handle it.
        // If there isn't one, it will gracefully catch the exception and proceed.
        alertsPage.confirmDelete();
        
        ScreenshotUtils.captureScreenshot(driver, "alert_deleted");
        System.out.println("PASS: Successfully deleted the alert.");
    }
}
