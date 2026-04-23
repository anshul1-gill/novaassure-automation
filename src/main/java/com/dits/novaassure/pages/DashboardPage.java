package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class DashboardPage {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ===== Locators =====
    private By dashboardHeading = By.xpath("//h1[contains(text(),'Dashboard')] | //div[contains(@class,'dashboard')]");

    // User profile dropdown
    private By userProfileDropdown = By.xpath("//a[contains(@class,'dropdown-toggle') and contains(.,'Anshul')] | //a[contains(@class,'dropdown')]//span[contains(text(),'Anshul')]/.. | //*[@id='navbarDropdownMenuLink']");
    private By adminLink = By.xpath("//a[contains(@href,'/admin') and contains(text(),'Admin')]");
    private By logoutLink = By.xpath("//a[contains(text(),'Log out') or contains(text(),'Logout')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public void switchToAdmin() throws InterruptedException {
        // Click on user profile name to open dropdown
        elementUtils.safeClick(userProfileDropdown);
        Thread.sleep(1000);
        // Click Admin link
        wait.until(ExpectedConditions.visibilityOfElementLocated(adminLink));
        elementUtils.safeClick(adminLink);
        Thread.sleep(3000);
        System.out.println("Switched to Admin role. URL: " + driver.getCurrentUrl());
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
