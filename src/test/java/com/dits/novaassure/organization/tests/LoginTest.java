package com.dits.novaassure.organization.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
public class LoginTest extends BaseTest {

    @BeforeClass
    public void loginSetUp() {
        // BaseTest.browserSetUp() runs first — opens browser and navigates to URL
    }

    @Test(priority = 1, description = "Verify user can login with valid credentials")
    public void verifyLoginWithValidCredentials() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        String currentUrl = driver.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("login"),
                "Login failed — still on login page. Current URL: " + currentUrl);
        System.out.println("Login successful!");
        captureAndLogPagePerformance("Dashboard (Post-Login)");
    }

    @Test(priority = 2, description = "Verify page title after login")
    public void verifyPageTitleAfterLogin() {
        String title = driver.getTitle();
        System.out.println("Page Title: " + title);
        Assert.assertNotNull(title, "Page title should not be null after login");
        Assert.assertFalse(title.isEmpty(), "Page title should not be empty after login");
    }

    @Test(priority = 3, description = "TC_LOGIN_002 - Login with invalid email")
    public void verifyLoginWithInvalidEmail() throws InterruptedException {
        // Clear session and navigate to login page
        driver.manage().deleteAllCookies();
        String baseUrl = prop.getProperty("url").trim().replaceAll("/+$", "");
        loginPage.navigateToLoginPage(baseUrl + "/login");
        Thread.sleep(3000);

        loginPage.doInvalidLogin("invaliduser@test.com", "Test@123");

        // Verify error message is displayed
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for invalid email");

        String errorText = loginPage.getErrorMessageText();
        System.out.println("Error message: " + errorText);
        Assert.assertTrue(errorText.contains("Invalid username and password"),
                "Error message should contain 'Invalid username and password'");

        // Verify URL contains failure
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("failure"),
                "URL should contain 'failure' after invalid login. URL: " + currentUrl);
        System.out.println("TC_LOGIN_002 Passed - Invalid email shows error correctly");
    }

    @Test(priority = 4, description = "TC_LOGIN_003 - Login with valid email and invalid password")
    public void verifyLoginWithValidEmailInvalidPassword() throws InterruptedException {
        // Clear session and navigate to login page
        driver.manage().deleteAllCookies();
        String baseUrl = prop.getProperty("url").trim().replaceAll("/+$", "");
        loginPage.navigateToLoginPage(baseUrl + "/login");
        Thread.sleep(3000);

        loginPage.doInvalidLogin(prop.getProperty("email").trim(), "WrongPassword123");

        // Verify error message is displayed
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for invalid password");

        String errorText = loginPage.getErrorMessageText();
        System.out.println("Error message: " + errorText);
        Assert.assertTrue(errorText.contains("Invalid username and password"),
                "Error message should contain 'Invalid username and password'");

        // Verify URL contains failure
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("failure"),
                "URL should contain 'failure' after invalid login. URL: " + currentUrl);
        System.out.println("TC_LOGIN_003 Passed - Valid email + invalid password shows error correctly");
    }

    @Test(priority = 5, description = "TC_LOGIN_004 - Login with empty email")
    public void verifyLoginWithEmptyEmail() throws InterruptedException {
        // Clear session and navigate to login page
        driver.manage().deleteAllCookies();
        String baseUrl = prop.getProperty("url").trim().replaceAll("/+$", "");
        loginPage.navigateToLoginPage(baseUrl + "/login");
        Thread.sleep(3000);

        loginPage.doInvalidLogin("", "Test@123");

        // Verify error message is displayed
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for empty email");

        String errorText = loginPage.getErrorMessageText();
        System.out.println("Error message: " + errorText);
        Assert.assertTrue(errorText.contains("Invalid username and password"),
                "Error message should contain 'Invalid username and password'");

        // Verify still on login page
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("login"),
                "Should still be on login page. URL: " + currentUrl);
        System.out.println("TC_LOGIN_004 Passed - Empty email shows error correctly");
    }
}
