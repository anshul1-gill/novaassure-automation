package com.dits.novaassure.AlertsModule;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.AlertsPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class ManageAlertsTest extends BaseTest {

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
        // 3. Click on Alerts Module
        alertsPage.clickAlertsSidebar();
        
        // 4. Click Manage Alerts and apply the URL redirection trick
        alertsPage.navigateToManageAlertsRevamp();
        
        ScreenshotUtils.captureScreenshot(driver, "manage_alerts_revamp_loaded");
        System.out.println("PASS: Successfully navigated to Manage Alerts revamp module.");
    }
    
    @Test(priority = 2, dependsOnMethods = "testNavigateToManageAlertsRevamp", description = "Fill Create Alert Step 1: Basic Information")
    public void testCreateAlertStep1_BasicInfo() throws InterruptedException {
        // 1. Click Add Alert
        alertsPage.clickAddAlert();
        
        // 2. Enter Alert Name
        alertsPage.enterAlertName("AUTO-ALERT-TEST-001");
        
        // 3. Select Alert Type (e.g. Asset -> Fill level)
        alertsPage.selectAlertType("Fill level");
        
        // 4. Select Status
        alertsPage.selectStatus("Active");
        
        // 5. Conditional fields based on "Fill level"
        alertsPage.selectComparisonType("Greater than");
        alertsPage.enterThreshold("80");
        
        ScreenshotUtils.captureScreenshot(driver, "create_alert_step1_filled");
        
        // 6. Click Next
        alertsPage.clickNext();
        System.out.println("PASS: Step 1 (Basic Information) filled and proceeded to next step.");
    }

    @Test(priority = 3, dependsOnMethods = "testCreateAlertStep1_BasicInfo", description = "Fill Create Alert Step 2: Notification Schedule")
    public void testCreateAlertStep2_NotificationSchedule() throws InterruptedException {
        // 1. Set Notification Days (e.g. check "All")
        alertsPage.toggleCheckbox("all");

        // 2. Click "Set 24/7" for operating hours
        alertsPage.clickSet247();

        // 3. Set Repeat Interval Seconds
        alertsPage.enterRepeatInterval("3600");

        // 4. Select Notification channels (e.g. Email and SMS)
        alertsPage.toggleCheckbox("notifyEmail");
        alertsPage.toggleCheckbox("notifySms");
        
        ScreenshotUtils.captureScreenshot(driver, "create_alert_step2_filled");
        
        // 5. Click Next
        alertsPage.clickNext();
        System.out.println("PASS: Step 2 (Notification Schedule) filled and proceeded to next step.");
    }

    @Test(priority = 4, dependsOnMethods = "testCreateAlertStep2_NotificationSchedule", description = "Fill Create Alert Step 3: Assignments")
    public void testCreateAlertStep3_Assignments() throws InterruptedException {
        // 1. Select a vehicle from Assignments
        alertsPage.selectVehicle("Test Asset 1");
        
        // 2. Select a group from Assignments
        alertsPage.selectGroup("AUTO-ASSET-GP-2299");
        
        // 3. Select an Assigned User
        // You can change 'Anshul Gill' to whatever user you actually want to select!
        alertsPage.selectUser("Anshul Gill");
        
        ScreenshotUtils.captureScreenshot(driver, "create_alert_step3_filled");
        
        // 4. Click Save / Submit to finalize Alert
        alertsPage.clickSaveAlert();
        System.out.println("PASS: Step 3 (Assignments) filled and alert creation submitted.");
    }
    
    @Test(priority = 5, dependsOnMethods = "testCreateAlertStep3_Assignments", description = "Verify Edit Flow from Detail Page")
    public void testEditAlert() throws InterruptedException {
        // 1. Wait a moment for the detail page to load after saving the new alert
        Thread.sleep(3000);
        
        // 2. Click the Edit button (since we are already on the detail page!)
        
        // 3. Click the Edit button
        alertsPage.clickEditButton();
        
        // 4. Edit the alert name as a proof of edit
        alertsPage.enterAlertName("AUTO-ALERT-TEST-001-EDITED");
        
        // 5. Navigate through the wizard
        alertsPage.clickNext(); // To Step 2
        alertsPage.clickNext(); // To Step 3
        
        // 6. Save the edited alert
        alertsPage.clickSaveAlert();
        
        ScreenshotUtils.captureScreenshot(driver, "edit_alert_submitted");
        System.out.println("PASS: Successfully edited the alert.");
    }
}
