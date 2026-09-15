package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class AlertsPage {
    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // Locators
    private By btnAlertsSidebar = By.xpath("//span[normalize-space()='Alerts'] | //a[normalize-space()='Alerts']");
    private By btnManageAlerts = By.xpath("//button[normalize-space()='Manage Alerts']");
    
    // Create Alert - Step 1 Locators
    private By btnAddAlert = By.xpath("//button[normalize-space()='Add Alert']");
    private By inputAlertName = By.id("alert-name");
    
    private By dropdownAlertType = By.xpath("//div[contains(@class, 'p-dropdown') and .//input[@placeholder='Select alert type...']]");
    private By dropdownStatus = By.xpath("//div[contains(@class, 'p-dropdown') and .//input[@placeholder='Select status']]");
    
    // Conditional Fields (when Alert Type = Asset / Fill level etc)
    private By dropdownComparison = By.xpath("//div[contains(@class, 'p-dropdown') and .//input[@placeholder='Select comparison']]");
    private By inputThreshold = By.xpath("//input[@placeholder='Enter threshold']");
    
    private By btnNext = By.xpath("//button[normalize-space()='Next' or contains(., 'Next')]");
    
    // The final button text might be Save Alert, Save, Submit, Finish, or Create
    private By btnSaveAlert = By.xpath("//button[normalize-space()='Save Alert' or normalize-space()='Save' or normalize-space()='Submit' or normalize-space()='Finish' or normalize-space()='Create']");

    // Create Alert - Step 2 (Notification Schedule) Locators
    private By btnSet247 = By.xpath("//button[.//span[normalize-space()='Set 24/7']]");
    private By inputRepeatInterval = By.xpath("//input[@id='repeat-interval']");

    // Create Alert - Step 3 (Assignments) Locators
    private By multiSelectVehicles = By.id("vehicle-selection");
    private By multiSelectGroups = By.xpath("//label[normalize-space()='Groups']/following-sibling::p-multiselect | //p-multiselect[@id='group-selection']"); 
    private By btnMultiSelectClose = By.xpath("//button[contains(@class, 'p-multiselect-close')]");

    // Edit Alert Locators
    private By btnEditAlert = By.xpath("//button[normalize-space()='Edit']");
    
    // Delete Alert Locators
    private By btnDeleteAlert = By.xpath("//button[normalize-space()='Delete']");
    // Generic confirmation 'Yes' or 'Confirm' (in case there's a popup)
    private By btnConfirmDelete = By.xpath("//button[normalize-space()='Yes' or normalize-space()='Confirm' or contains(@class, 'p-confirm-dialog-accept')]");

    // Listing Page Actions Locators
    private By btnBackToAlerts = By.xpath("//button[normalize-space()='Back to Alerts']");
    private By btnListingActions = By.xpath("//button[contains(.,'Actions')]");
    private By linkBulkDelete = By.xpath("//a[normalize-space()='Bulk Delete']");

    private By getAlertRowByName(String alertName) {
        return By.xpath("//tr[.//span[normalize-space(text())='" + alertName + "']]");
    }

    private By getDropdownOption(String optionLabel) {
        return By.xpath("//li[@role='option' and @aria-label='" + optionLabel + "']");
    }
    
    private By getCheckboxByControlName(String controlName) {
        return By.xpath("//p-checkbox[@formcontrolname='" + controlName + "']");
    }

    private By getMultiSelectOption(String label) {
        return By.xpath("//p-multiselectitem//li[@aria-label='" + label + "']");
    }

    public AlertsPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try { el.click(); } catch (Exception e) { jsClick(el); }
    }

    private void log(String msg) {
        System.out.println("[AlertsPage] " + msg);
    }

    /**
     * Clicks "Alerts" in the sidebar.
     */
    public void clickAlertsSidebar() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnAlertsSidebar));
        safeClick(btnAlertsSidebar);
        Thread.sleep(2000);
        log("Clicked Alerts sidebar module.");
    }

    /**
     * Clicks "Manage Alerts" button and then overrides the URL to the new revamp module.
     */
    public void navigateToManageAlertsRevamp() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnManageAlerts));
        safeClick(btnManageAlerts);
        log("Clicked Manage Alerts button. Handling redirect workaround...");
        
        // Brief sleep to let the application attempt its navigation
        Thread.sleep(1000);
        
        // The trick: Pass the URL to navigate to the new manage alert revamp module
        String targetUrl = "https://fleet.dev.novaassure.com/alert";
        driver.navigate().to(targetUrl);
        Thread.sleep(3000);
        log("Navigated to Revamp Manage Alerts: " + driver.getCurrentUrl());
    }

    // ===== Create Alert - Step 1 Methods =====

    public void clickAddAlert() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnAddAlert));
        safeClick(btnAddAlert);
        Thread.sleep(1500);
        log("Clicked Add Alert.");
    }

    public void enterAlertName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputAlertName));
        elementUtils.doSendKeysWithClear(inputAlertName, name);
    }

    public void selectAlertType(String type) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(dropdownAlertType));
        safeClick(dropdownAlertType);
        Thread.sleep(500);
        safeClick(getDropdownOption(type));
        Thread.sleep(500);
        log("Selected Alert Type: " + type);
    }

    public void selectStatus(String status) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(dropdownStatus));
        safeClick(dropdownStatus);
        Thread.sleep(500);
        safeClick(getDropdownOption(status));
        Thread.sleep(500);
        log("Selected Status: " + status);
    }

    public void selectComparisonType(String comparison) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(dropdownComparison));
        safeClick(dropdownComparison);
        Thread.sleep(500);
        safeClick(getDropdownOption(comparison));
        Thread.sleep(500);
        log("Selected Comparison: " + comparison);
    }

    public void enterThreshold(String threshold) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputThreshold));
        elementUtils.doSendKeysWithClear(inputThreshold, threshold);
    }

    public void clickNext() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnNext));
        safeClick(btnNext);
        Thread.sleep(1000);
        log("Clicked Next.");
    }
    
    // ===== Create Alert - Step 2 Methods =====

    public void toggleCheckbox(String controlName) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(getCheckboxByControlName(controlName)));
        safeClick(getCheckboxByControlName(controlName));
        Thread.sleep(500);
        log("Toggled checkbox: " + controlName);
    }

    public void clickSet247() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnSet247));
        safeClick(btnSet247);
        Thread.sleep(500);
        log("Clicked Set 24/7.");
    }

    public void enterRepeatInterval(String seconds) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputRepeatInterval));
        elementUtils.doSendKeysWithClear(inputRepeatInterval, seconds);
        log("Entered repeat interval: " + seconds);
    }

    // ===== Create Alert - Step 3 Methods =====

    public void selectVehicle(String vehicleLabel) throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(multiSelectVehicles));
        safeClick(multiSelectVehicles);
        Thread.sleep(1000);
        
        wait.until(ExpectedConditions.elementToBeClickable(getMultiSelectOption(vehicleLabel)));
        safeClick(getMultiSelectOption(vehicleLabel));
        Thread.sleep(500);
        
        // Close the multiselect panel
        safeClick(btnMultiSelectClose);
        Thread.sleep(500);
        log("Selected vehicle: " + vehicleLabel);
    }
    
    public void selectGroup(String groupLabel) throws InterruptedException {
        // Attempt to find the group multiselect. It might just be the second multiselect on the page if no ID is present.
        By groupDropdown = By.xpath("(//p-multiselect)[2]");
        wait.until(ExpectedConditions.elementToBeClickable(groupDropdown));
        safeClick(groupDropdown);
        Thread.sleep(1000);
        
        wait.until(ExpectedConditions.elementToBeClickable(getMultiSelectOption(groupLabel)));
        safeClick(getMultiSelectOption(groupLabel));
        Thread.sleep(500);
        
        safeClick(btnMultiSelectClose);
        Thread.sleep(500);
        log("Selected group: " + groupLabel);
    }

    public void selectUser(String userLabel) throws InterruptedException {
        // Find the "Assign Users" button as provided
        By btnAssignUsers = By.xpath("//button[contains(.,'Assign Users')]");
        wait.until(ExpectedConditions.elementToBeClickable(btnAssignUsers));
        safeClick(btnAssignUsers);
        Thread.sleep(1000);
        
        // Find the checkbox in the row containing the specific user name
        By userCheckbox = By.xpath("//tr[.//span[contains(@class, 'user-name') and normalize-space(text())='" + userLabel + "']]//p-checkbox");
        wait.until(ExpectedConditions.elementToBeClickable(userCheckbox));
        safeClick(userCheckbox);
        Thread.sleep(500);
        
        // Click the 'Apply Selection' button to confirm and close the user table/modal
        By btnApplySelection = By.xpath("//button[contains(.,'Apply Selection')]");
        wait.until(ExpectedConditions.elementToBeClickable(btnApplySelection));
        safeClick(btnApplySelection);
        Thread.sleep(1000);
        
        log("Selected user: " + userLabel);
    }

    public void clickSaveAlert() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnSaveAlert));
        safeClick(btnSaveAlert);
        Thread.sleep(1500);
        log("Clicked Save/Submit alert.");
    }
    
    // ===== Edit Alert Methods =====
    
    public void openAlertDetails(String alertName) throws InterruptedException {
        By alertRow = getAlertRowByName(alertName);
        wait.until(ExpectedConditions.elementToBeClickable(alertRow));
        safeClick(alertRow);
        Thread.sleep(1500);
        log("Opened alert details for: " + alertName);
    }

    public void clickEditButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnEditAlert));
        safeClick(btnEditAlert);
        Thread.sleep(1500);
        log("Clicked Edit button on alert details page.");
    }

    // ===== Delete Alert Methods =====
    
    public void clickDeleteButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnDeleteAlert));
        safeClick(btnDeleteAlert);
        Thread.sleep(1000);
        log("Clicked Delete button on alert details page.");
    }
    
    public void confirmDelete() throws InterruptedException {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(btnConfirmDelete));
            safeClick(btnConfirmDelete);
            Thread.sleep(1500);
            log("Confirmed deletion.");
        } catch (Exception e) {
            log("No confirmation dialog found or needed.");
        }
    }
    
    // ===== Listing Page Methods =====
    
    public void clickBackToAlerts() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnBackToAlerts));
        safeClick(btnBackToAlerts);
        Thread.sleep(1500);
        log("Clicked Back to Alerts button.");
    }
    
    public void selectListingCheckbox(int index) throws InterruptedException {
        By checkbox = By.xpath("(//p-tablecheckbox//div[@role='checkbox'])[" + index + "]");
        wait.until(ExpectedConditions.elementToBeClickable(checkbox));
        safeClick(checkbox);
        Thread.sleep(500);
        log("Selected listing checkbox at index: " + index);
    }
    
    public void clickListingActions() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnListingActions));
        safeClick(btnListingActions);
        Thread.sleep(1000);
        log("Clicked Listing Actions button.");
    }
    
    public void clickBulkDelete() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(linkBulkDelete));
        safeClick(linkBulkDelete);
        Thread.sleep(1000);
        log("Clicked Bulk Delete action.");
    }
}
