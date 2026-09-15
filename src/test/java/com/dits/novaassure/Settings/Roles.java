package com.dits.novaassure.Settings;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class Roles extends BaseTest {

    private com.dits.novaassure.pages.Roles rolesPage;
    private String roleName;

    @BeforeClass
    public void setUp() throws InterruptedException {
        // Step 1: Login with valid credentials
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

        // Step 2: Ensure we are on Customer side
        dashboardPage.switchToCustomer();
        Thread.sleep(2000);

        // Step 3: Initialize Roles Page Object using fully qualified name
        rolesPage = new com.dits.novaassure.pages.Roles(driver);

        // Generate dynamic name
        roleName = "AUTO-ROLE-" + RandomDataGenerator.randomInt(1000, 9999);
        System.out.println("Generated Role Name: " + roleName);
    }

    @Test(priority = 1, description = "Navigate to Roles module and open Add Role page")
    public void testNavigateAndOpenAddRole() throws InterruptedException {
        rolesPage.navigateToRolesModule();
        rolesPage.clickAddRole();
    }

    @Test(priority = 2, dependsOnMethods = "testNavigateAndOpenAddRole", description = "Create a new Role with at least 5 permissions")
    public void testCreateRole() throws InterruptedException {
        rolesPage.enterRoleName(roleName);
        
        // Select 5 permissions from screenshot: Activity, Alert, Asset, Dashboard, Geo Fence
        rolesPage.selectPermission("Activity");
        rolesPage.selectPermission("Alert");
        rolesPage.selectPermission("Asset");
        rolesPage.selectPermission("Dashboard");
        rolesPage.selectPermission("Geo Fence");

        rolesPage.clickSaveRole();
        System.out.println("Role successfully created: " + roleName);
    }

    @Test(priority = 3, dependsOnMethods = "testCreateRole", description = "Edit, update permission, delete the role and verify deletion")
    public void testEditUpdateAndDeleteRole() throws InterruptedException {
        // 1. Navigate to the Roles listing page.
        rolesPage.navigateToRolesModule();
        
        // 2 & 3 & 4. Click the last added role to open its details.
        rolesPage.clickLastRow();
        Thread.sleep(1500);
        
        // 5. Click the "Edit Role" button.
        rolesPage.clickEditRole();
        Thread.sleep(1500);
        
        // 6. Add one additional permission to the role by selecting an unchecked permission.
        rolesPage.selectPermissionIfUnchecked("Admin Report");
        
        // 7. Click the "Update Role" button and wait for the success message.
        rolesPage.clickUpdateRole();
        
        boolean updateSuccess = rolesPage.waitForSuccessMessage();
        Assert.assertTrue(updateSuccess, "Success notification not displayed after updating the role.");
        System.out.println("Role updated successfully with additional permission (Admin Report).");
        Thread.sleep(1500);
        
        // 8 & 9. Click the "Delete" button.
        rolesPage.clickDeleteRole();
        Thread.sleep(1000);
        com.dits.novaassure.utilities.ScreenshotUtils.captureScreenshot(driver, "roles_delete_clicked");
        
        // 10. Confirm the deletion in the confirmation dialog.
        rolesPage.clickConfirmYes();
        System.out.println("Role deletion confirmed.");
        Thread.sleep(1000);
        com.dits.novaassure.utilities.ScreenshotUtils.captureScreenshot(driver, "roles_after_confirm");
        
        // Return to Roles listing to verify removal
        rolesPage.navigateToRolesModule();
        
        // 11. Verify that the role is successfully removed from the listing.
        boolean isPresent = rolesPage.isRolePresentInTable(roleName);
        Assert.assertFalse(isPresent, "Deleted role '" + roleName + "' still present in the table!");
        System.out.println("Role successfully deleted and verified absent from table.");
    }
}
