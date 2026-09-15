package com.dits.novaassure.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class Groups {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // Locators
    private By btnSettings = By.xpath("//span[normalize-space()='Settings']");
    private By btnGroups = By.xpath("//span[normalize-space()='Groups']");
    private By btnAddGroup = By.xpath("//button[@type='button' and .//span[normalize-space()='Group']]");
    
    // Modal-scoped locators
    private By inputGroupName = By.xpath("//div[contains(@class,'p-dialog')]//input[@id='username']");
    private By groupTypeDropdown = By.xpath("//div[contains(@class,'p-dialog')]//p-dropdown | //div[contains(@class,'p-dialog')]//div[contains(@class,'p-dropdown')]");
    private By assetsMultiSelect = By.xpath("//div[contains(@class,'p-dialog')]//p-multiselect | //div[contains(@class,'p-dialog')]//div[contains(@class,'p-multiselect')]");
    private By btnAdd = By.xpath("//div[contains(@class,'p-dialog')]//button[normalize-space()='Add']");
    private By btnBack = By.xpath("//button[.//span[normalize-space()='Back']]");
    private By btnEditGroup = By.xpath("//button[normalize-space()='Edit Group']");
    private By btnUpdate = By.xpath("//button[normalize-space()='Update'] | //div[contains(@class,'p-dialog')]//button[normalize-space()='Update']");
    private By btnDeleteGroup = By.xpath("//button[normalize-space()='Delete Group'] | //button[normalize-space()='Delete'] | //button[contains(normalize-space(),'Delete')]");
    private By btnConfirmYes = By.xpath("(//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes' or .//span[normalize-space()='Confirm'] or normalize-space()='Confirm' or .//span[normalize-space()='Delete'] or normalize-space()='Delete'])[last()]");

    public Groups(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public void navigateToGroupsModule() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnSettings));
        elementUtils.safeClick(btnSettings);
        Thread.sleep(1000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnGroups));
        elementUtils.safeClick(btnGroups);
        Thread.sleep(2000);
    }

    public void clickAddGroup() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddGroup));
        elementUtils.safeClick(btnAddGroup);
        Thread.sleep(1000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputGroupName));
        Thread.sleep(500);
    }

    public void enterGroupName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputGroupName));
        elementUtils.doSendKeysWithClear(inputGroupName, name);
    }

    public void selectDropdownOption(String optionText) throws InterruptedException {
        try {
            elementUtils.selectPrimeNGDropdownOption(groupTypeDropdown, optionText);
        } catch (Exception e) {
            System.out.println("Falling back to custom dropdown selection for: " + optionText + ". Error: " + e.getMessage());
            WebElement dropdown = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class,'p-dialog')]//div[contains(@class,'p-dropdown-trigger')] | //div[contains(@class,'p-dialog')]//span[contains(@class,'p-dropdown-trigger-icon')]")
                )
            );
            elementUtils.doClickWeBElement(dropdown);

            WebElement option = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//li[@role='option']//span[normalize-space()='" + optionText + "']")
                )
            );
            elementUtils.doClickWeBElement(option);
        }
        Thread.sleep(1000);
    }

    public void selectAssetOrGeofence(String searchText, String preferredText) throws InterruptedException {
        elementUtils.selectSearchablePrimeNGMultiSelectOption(assetsMultiSelect, searchText, preferredText);
        Thread.sleep(1000);
    }

    public void clickAddButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAdd));
        elementUtils.safeClick(btnAdd);
        Thread.sleep(1000);
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class,'p-dialog-mask')] | //div[contains(@class,'p-dialog')]")));
        } catch (Exception e) {
            System.out.println("Wait for dialog closure timed out: " + e.getMessage());
        }
        Thread.sleep(1500);
    }

    public void clickBackButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnBack));
        elementUtils.safeClick(btnBack);
        Thread.sleep(2000);
    }

    public void clickEditGroup() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnEditGroup));
        elementUtils.safeClick(btnEditGroup);
        Thread.sleep(1500);
    }

    public void clickUpdateButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnUpdate));
        elementUtils.safeClick(btnUpdate);
        Thread.sleep(1000);
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class,'p-dialog-mask')] | //div[contains(@class,'p-dialog')]")));
        } catch (Exception e) {
            System.out.println("Wait for edit dialog closure timed out: " + e.getMessage());
        }
        Thread.sleep(1500);
    }

    public void clickDeleteGroupButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnDeleteGroup));
        elementUtils.safeClick(btnDeleteGroup);
        Thread.sleep(1500);
    }

    public void clickConfirmYes() throws InterruptedException {
        // Try native browser alert first
        try {
            driver.switchTo().alert().accept();
            System.out.println("Accepted browser confirmation alert.");
            Thread.sleep(1000);
            return;
        } catch (Exception ignored) {
        }

        // Otherwise try PrimeNG confirm dialog button with a short timeout
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        try {
            shortWait.until(ExpectedConditions.elementToBeClickable(btnConfirmYes));
            elementUtils.safeClick(btnConfirmYes);
            System.out.println("Clicked confirmation 'Yes' button.");
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("Could not click confirm button: " + e.getMessage());
            // Fallback: try JS click on any button with text Yes/Confirm/Delete
            try {
                WebElement yesBtn = driver.findElement(btnConfirmYes);
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", yesBtn);
                System.out.println("Clicked confirmation 'Yes' button via JS fallback.");
                Thread.sleep(2000);
            } catch (Exception ex) {
                System.out.println("Unable to confirm deletion (dialog may not be present): " + ex.getMessage());
            }
        }
    }
}
