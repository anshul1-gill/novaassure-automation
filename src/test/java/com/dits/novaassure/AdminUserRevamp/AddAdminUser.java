package com.dits.novaassure.AdminUserRevamp;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminUserRevamp;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AddAdminUser extends BaseTest {

    private AdminUserRevamp adminUserRevampPage;
    private String firstName;
    private String lastName;
    private String email;

    @BeforeClass
    public void setUp() throws InterruptedException {
        // 1. Login
        String loginEmail = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(loginEmail, password);
        Thread.sleep(3000);
        System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

        // 2. Switch to Admin
        dashboardPage.switchToAdmin();
        Thread.sleep(2000);

        adminUserRevampPage = new AdminUserRevamp(driver);

        // 3. Generate test data
        firstName = RandomDataGenerator.firstName();
        lastName = RandomDataGenerator.lastName();
        email = RandomDataGenerator.email();
    }
    
    @Test(priority = 1, description = "Navigate to Users Revamp page")
    public void verifyNavigateToUsersRevamp() throws InterruptedException {
        adminUserRevampPage.navigateToUsersRevamp();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Users Revamp URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("user") || currentUrl.contains("admin"), 
            "Should be on Users page. URL: " + currentUrl);
        System.out.println("PASS — Users Revamp page loaded successfully");
    }

    @Test(priority = 2, description = "Click Add User and verify form loads")
    public void verifyAddUserFormLoads() throws InterruptedException {
        adminUserRevampPage.clickAddUser();

        Assert.assertTrue(adminUserRevampPage.isAddFormDisplayed(),
            "Add User form should be displayed. URL: " + driver.getCurrentUrl());
        System.out.println("PASS — Add User form loaded successfully");
    }
    
    @Test(priority = 3, description = "Fill and submit Add User form for Non-Super Admin")
    public void verifyAddNonSuperAdminUser() throws InterruptedException {
        String testEmail = "non_sa_" + email;
        adminUserRevampPage.fillUserInformation(firstName, lastName, testEmail);
        adminUserRevampPage.selectFirstRole();
        
        adminUserRevampPage.selectFirstCustomer();
        // Do not toggle Super Admin
        
        adminUserRevampPage.fillContactInformation("Dits Tek", "+18001234567", "+18001234567");
        adminUserRevampPage.fillAddress("123 Main St", "Test City", "Test State", "12345");
        adminUserRevampPage.fillDriverDetails("DL-12345-67890");
        adminUserRevampPage.fillOtherInfo("Test user created via automation (Non-Super Admin).");
        
        adminUserRevampPage.submitForm();
        
        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after submit: " + currentUrl);

        if (adminUserRevampPage.isErrorMessageDisplayed()) {
            System.err.println("ERROR MESSAGE TOAST: " + adminUserRevampPage.getErrorMessageText());
        }
        if (!currentUrl.contains("user") || currentUrl.contains("/add") || adminUserRevampPage.isAddFormDisplayed()) {
            System.err.println("Dumping invalid fields for Add:");
            adminUserRevampPage.dumpInvalidFields();
        }

        Assert.assertFalse(adminUserRevampPage.isErrorMessageDisplayed(),
            "Form submission shows validation/errors. URL: " + currentUrl);

        boolean isCorrectRedirect = currentUrl.matches(".*user/details/\\d+") || currentUrl.endsWith("user");
        Assert.assertTrue(
            adminUserRevampPage.isSuccessMessageDisplayed() || isCorrectRedirect,
            "Expected success message or redirect to list/details. Actual URL: " + currentUrl + " (BUG: Navigated to /user/details without ID)");

        System.out.println("PASS — Non-Super Admin User form filled and submitted.");
    }

    @Test(priority = 4, description = "Navigate to Add User again for next test")
    public void verifyNavigateToAddUserAgain() throws InterruptedException {
        adminUserRevampPage.navigateToUsersRevamp();
        adminUserRevampPage.clickAddUser();
        Assert.assertTrue(adminUserRevampPage.isAddFormDisplayed(), "Add User form should be displayed.");
    }

    @Test(priority = 5, description = "Fill and submit Add User form for Super Admin")
    public void verifyAddSuperAdminUser() throws InterruptedException {
        String testEmail = "sa_" + email;
        adminUserRevampPage.fillUserInformation(firstName + " SA", lastName, testEmail);
        adminUserRevampPage.selectFirstRole();
        
        adminUserRevampPage.selectFirstCustomer();
        adminUserRevampPage.toggleSuperAdmin();
        
        adminUserRevampPage.fillContactInformation("Dits Tek", "+18001234567", "+18001234567");
        adminUserRevampPage.fillAddress("456 Admin Blvd", "Test City", "Test State", "54321");
        adminUserRevampPage.fillDriverDetails("DL-98765-43210");
        adminUserRevampPage.fillOtherInfo("Test user created via automation (Super Admin).");
        
        adminUserRevampPage.submitForm();
        
        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after submit (SA): " + currentUrl);

        if (adminUserRevampPage.isErrorMessageDisplayed()) {
            System.err.println("ERROR MESSAGE TOAST (SA): " + adminUserRevampPage.getErrorMessageText());
        }
        if (!currentUrl.contains("user") || currentUrl.contains("/add") || adminUserRevampPage.isAddFormDisplayed()) {
            System.err.println("Dumping invalid fields for Add (SA):");
            adminUserRevampPage.dumpInvalidFields();
        }

        Assert.assertFalse(adminUserRevampPage.isErrorMessageDisplayed(),
            "Form submission shows validation/errors. URL: " + currentUrl);

        boolean isCorrectRedirect = currentUrl.matches(".*user/details/\\d+") || currentUrl.endsWith("user");
        Assert.assertTrue(
            adminUserRevampPage.isSuccessMessageDisplayed() || isCorrectRedirect,
            "Expected success message or redirect to list/details. Actual URL: " + currentUrl + " (BUG: Navigated to /user/details without ID)");
            
        System.out.println("PASS — Super Admin User form filled and submitted.");
    }
}
