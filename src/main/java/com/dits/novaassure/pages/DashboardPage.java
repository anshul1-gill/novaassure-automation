package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class DashboardPage {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;
    /**
     * Longer wait — the Admin Angular shell can take noticeably longer than
     * the default wait to finish bootstrapping after a role switch.
     */
    private WebDriverWait longWait;

    // ===== Locators =====
    private By dashboardHeading = By.xpath("//h1[contains(text(),'Dashboard')] | //div[contains(@class,'dashboard')]");

    // User profile dropdown
    private By userProfileDropdown = By.xpath(
            "//a[contains(@class,'dropdown-toggle') and contains(.,'Anshul')] | //a[contains(@class,'dropdown')]//span[contains(text(),'Anshul')]/.. | //*[@id='navbarDropdownMenuLink']");
    private By adminLink = By.xpath("//a[contains(@href,'/admin') and contains(text(),'Admin')]");
    private By customerLink = By.xpath(
            "//a[(contains(@href,'trackingV1') or contains(@href,'dashboard') or contains(@href,'customer'))"
                    + " and not(contains(@href,'/admin'))]"
                    + " | //a[normalize-space()='Customer']"
                    + " | //a[contains(normalize-space(),'Customer Side')]"
                    + " | //a[normalize-space()='Dashboard']");
    private By logoutLink = By.xpath("//a[contains(text(),'Log out') or contains(text(),'Logout')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.LONG_WAIT));
    }

    public void switchToAdmin() throws InterruptedException {
        // Click on user profile name to open dropdown
        elementUtils.safeClick(userProfileDropdown);
        Thread.sleep(1000);
        // Click Admin link
        wait.until(ExpectedConditions.visibilityOfElementLocated(adminLink));
        elementUtils.safeClick(adminLink);

        // The Admin panel is a separate Angular SPA bundle — it can take
        // considerably longer than the default wait to finish navigating and
        // bootstrapping. Wait deterministically for the URL to switch AND for
        // the document to finish loading instead of relying on a fixed sleep,
        // which was causing flaky downstream failures (sidebar links, buttons,
        // etc. not found in time on slower loads).
        longWait.until(ExpectedConditions.urlContains("admin"));
        try {
            longWait.until((WebDriver d) -> "complete".equals(
                    ((JavascriptExecutor) d).executeScript("return document.readyState")));
        } catch (Exception ignored) {
        }
        // Small buffer for Angular change-detection / route resolution to settle.
        Thread.sleep(Constants.Waits.STANDARD);
        System.out.println("Switched to Admin role. URL: " + driver.getCurrentUrl());
    }

    public void switchToCustomer() throws InterruptedException {
        String currentUrl = driver.getCurrentUrl();
        if (!currentUrl.contains("/admin")) {
            System.out.println("Already on customer side. URL: " + currentUrl);
            return;
        }

        try {
            elementUtils.safeClick(userProfileDropdown);
            Thread.sleep(1000);
            wait.until(ExpectedConditions.visibilityOfElementLocated(customerLink));
            elementUtils.safeClick(customerLink);
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.not(ExpectedConditions.urlContains("/admin")),
                    ExpectedConditions.urlContains("trackingV1"),
                    ExpectedConditions.urlContains("dashboard"),
                    ExpectedConditions.urlContains("customer")));
            Thread.sleep(2000);
            System.out.println("Switched to Customer role. URL: " + driver.getCurrentUrl());
            return;
        } catch (Exception ignored) {
        }

        String fallbackUrl = buildBaseUrl() + "/trackingV1";
        driver.get(fallbackUrl);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("trackingV1"),
                ExpectedConditions.not(ExpectedConditions.urlContains("/admin"))));
        Thread.sleep(2000);
        System.out.println("Fallback switch to Customer via tracking URL. URL: " + driver.getCurrentUrl());
    }

    public LoginPage logout() throws InterruptedException {
        elementUtils.safeClick(userProfileDropdown);
        Thread.sleep(1000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(logoutLink));
        elementUtils.safeClick(logoutLink);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("login"),
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@type='email' or @name='email' or @id='email' or @placeholder='Email']"))));
        Thread.sleep(1500);
        System.out.println("Logged out successfully. URL: " + driver.getCurrentUrl());
        return new LoginPage(driver);
    }

    private String buildBaseUrl() {
        String currentUrl = driver.getCurrentUrl();
        int schemeIndex = currentUrl.indexOf("://");
        if (schemeIndex < 0) {
            return currentUrl;
        }

        int pathStart = currentUrl.indexOf('/', schemeIndex + 3);
        if (pathStart < 0) {
            return currentUrl;
        }
        return currentUrl.substring(0, pathStart);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isDashboardDisplayed() {
        try {
            return elementUtils.isElementDisplayed(dashboardHeading);
        } catch (Exception e) {
            return false;
        }
    }
}
