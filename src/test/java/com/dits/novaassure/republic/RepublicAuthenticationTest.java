package com.dits.novaassure.republic;

import java.net.URI;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.*;

public class RepublicAuthenticationTest extends RepublicTestBase {
    @BeforeMethod public void resetSession() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor)driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.get(ORIGIN + "/login");
        visible(By.cssSelector("input[type=email]"));
        ready();
    }

    @Test(description="Login exposes email, masked password and submit controls")
    public void loginControls() {
        Assert.assertTrue(driver.findElement(By.cssSelector("input[type=email]")).isDisplayed());
        Assert.assertEquals(driver.findElement(By.cssSelector("input[type=password]")).getAttribute("type"), "password");
        Assert.assertTrue(driver.findElement(By.cssSelector("button[type=submit]")).isDisplayed());
    }

    @DataProvider public Object[][] incompleteCredentials() {
        return new Object[][]{{"", ""}, {"", "not-a-real-password"}, {"qa@example.invalid", ""}};
    }
    @Test(dataProvider="incompleteCredentials", description="Required credential validation prevents an incomplete login")
    public void requiredCredentials(String email, String password) {
        driver.findElement(By.cssSelector("input[type=email]")).sendKeys(email);
        driver.findElement(By.cssSelector("input[type=password]")).sendKeys(password);
        click(By.cssSelector("button[type=submit]"));
        visible(By.cssSelector(".error-message"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(), "/login");
        Assert.assertNull(driver.manage().getCookieNamed("ACCESS_TOKEN"));
    }

    @DataProvider public Object[][] protectedRoutes() {
        return new Object[][]{{"/assets"}, {"/settings/groups"}, {"/admin/organizations"}, {"/admin/customers"}};
    }
    @Test(dataProvider="protectedRoutes", description="Unauthenticated direct navigation redirects to login")
    public void protectedRouteRequiresLogin(String path) {
        driver.get(ORIGIN + path);
        wait.until(ExpectedConditions.urlContains("/login"));
        Assert.assertTrue(visible(By.cssSelector("input[type=email]")).isDisplayed());
    }

    @Test(description="Configured dev credentials log into Republic")
    public void validLogin() { login(); }

    @Test(description="A nonexistent account is rejected without an authenticated session")
    public void invalidLogin() {
        driver.findElement(By.cssSelector("input[type=email]")).sendKeys("e2e-" + java.util.UUID.randomUUID() + "@example.invalid");
        driver.findElement(By.cssSelector("input[type=password]")).sendKeys("Invalid-Test-Password");
        click(By.cssSelector("button[type=submit]"));
        visible(By.cssSelector(".p-toast-message-error"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(), "/login");
        Assert.assertNull(driver.manage().getCookieNamed("ACCESS_TOKEN"));
    }

    @Test(description="Forgot-password link opens recovery without sending an email")
    public void recoveryNavigation() {
        click(By.cssSelector("a.forgot-link"));
        wait.until(ExpectedConditions.urlContains("/forgot-password"));
        Assert.assertTrue(visible(By.cssSelector("input[type=email]")).isDisplayed());
    }

    @Test(description="Password visibility toggles without altering the entered value")
    public void passwordVisibility() {
        WebElement input=driver.findElement(By.cssSelector("input[type=password]"));
        input.sendKeys("Visibility-Test-Value");
        click(By.cssSelector("app-password-field p-password .pi-eye, app-password-field p-password .pi-eye-slash"));
        Assert.assertEquals(input.getAttribute("type"), "text");
        Assert.assertEquals(input.getAttribute("value"), "Visibility-Test-Value");
        click(By.cssSelector("app-password-field p-password .pi-eye, app-password-field p-password .pi-eye-slash"));
        Assert.assertEquals(input.getAttribute("type"), "password");
    }

    @Test(description="Logout removes the authenticated session and blocks protected navigation")
    public void logout() {
        login();
        click(By.cssSelector(".user-menu"));
        click(By.xpath("//a[@role='menuitem'][.//span[normalize-space()='Log out' or normalize-space()='Logout']]"));
        wait.until(ExpectedConditions.urlContains("/login"));
        Assert.assertNull(driver.manage().getCookieNamed("ACCESS_TOKEN"));
        driver.get(ORIGIN + "/assets");
        wait.until(ExpectedConditions.urlContains("/login"));
    }
}
