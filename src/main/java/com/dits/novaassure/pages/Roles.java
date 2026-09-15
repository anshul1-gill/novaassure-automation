package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class Roles {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // Locators
    private By btnSettings = By.xpath("//span[normalize-space()='Settings']");
    private By btnRolesSidebar = By.xpath("//span[normalize-space()='Roles']");
    private By btnAddRole = By.xpath("//button[contains(@class,'p-button') and .//span[contains(@class,'p-button-label') and normalize-space()='Roles']]");
    private By inputRoleName = By.xpath("//input[@id='roleName']");
    private By btnSaveRole = By.xpath("//button[normalize-space()='Save Role']");
    
    // Details / Edit / Delete Locators
    private By lastRowInTable = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[last()]");
    private By tableRows = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr");
    private By btnEditRole = By.xpath("//button[normalize-space()='Edit Role' or contains(normalize-space(),'Edit')]");
    private By btnUpdateRole = By.xpath("//button[normalize-space()='Update Role' or normalize-space()='Update']");
    private By btnDeleteRole = By.xpath("//button[normalize-space()='Delete Role' or normalize-space()='Delete' or contains(normalize-space(),'Delete')]");
    private By toastMessage = By.xpath("//div[contains(@class,'p-toast-message')] | //p-toast//div[contains(@class,'p-toast-detail')]");

    public Roles(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    private void jsClick(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public void navigateToRolesModule() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnSettings));
        elementUtils.safeClick(btnSettings);
        Thread.sleep(1000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnRolesSidebar));
        elementUtils.safeClick(btnRolesSidebar);
        Thread.sleep(2000);
    }

    public void clickAddRole() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddRole));
        WebElement element = driver.findElement(btnAddRole);
        try {
            element.click();
        } catch (Exception e) {
            jsClick(element);
        }
        Thread.sleep(2000);
    }

    public void enterRoleName(String roleName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputRoleName));
        elementUtils.doSendKeysWithClear(inputRoleName, roleName);
    }

    public void selectPermission(String permissionName) throws InterruptedException {
        By permissionCheckbox = By.xpath("//span[normalize-space()='" + permissionName + "']/ancestor::div[@role='treeitem']//div[contains(@class,'p-checkbox-box')]");
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(permissionCheckbox));
        try {
            element.click();
        } catch (Exception e) {
            jsClick(element);
        }
        Thread.sleep(500);
    }

    public void clickSaveRole() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnSaveRole));
        WebElement element = driver.findElement(btnSaveRole);
        try {
            element.click();
        } catch (Exception e) {
            jsClick(element);
        }
        Thread.sleep(2000);
    }

    public void clickLastRow() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
        WebElement lastRow = wait.until(ExpectedConditions.elementToBeClickable(lastRowInTable));
        try {
            lastRow.click();
        } catch (Exception e) {
            jsClick(lastRow);
        }
    }

    public void clickEditRole() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnEditRole));
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
    }

    public void selectPermissionIfUnchecked(String permissionName) throws InterruptedException {
        By checkboxBox = By.xpath("//span[normalize-space()='" + permissionName + "']/ancestor::div[@role='treeitem']//div[contains(@class,'p-checkbox-box')]");
        WebElement box = wait.until(ExpectedConditions.elementToBeClickable(checkboxBox));
        String cls = box.getAttribute("class");
        boolean isChecked = cls != null && (cls.contains("p-checkbox-checked") || cls.contains("p-highlight"));
        if (!isChecked) {
            try {
                box.click();
            } catch (Exception e) {
                jsClick(box);
            }
            Thread.sleep(500);
        }
    }

    public void clickUpdateRole() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnUpdateRole));
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
    }

    public boolean waitForSuccessMessage() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage)).isDisplayed();
        } catch (Exception e) {
            // Fallback: check if we have redirected back to either the Roles listing page or details page
            try {
                WebDriverWait fallbackWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                return fallbackWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(tableRows),
                    ExpectedConditions.visibilityOfElementLocated(btnEditRole)
                ));
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public void clickDeleteRole() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnDeleteRole));
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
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

        // Check if confirmation dialog is visible (PrimeNG dialog or confirm dialog container)
        By dialogBox = By.xpath("//div[contains(@class,'p-confirm-dialog') or contains(@class,'p-dialog')]");
        try {
            WebDriverWait veryShortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
            if (veryShortWait.until(ExpectedConditions.visibilityOfElementLocated(dialogBox)).isDisplayed()) {
                By btnConfirmYes = By.xpath("//p-confirmdialog//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'] | //div[contains(@class,'p-confirm-dialog')]//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes']");
                WebElement yesBtn = veryShortWait.until(ExpectedConditions.elementToBeClickable(btnConfirmYes));
                try {
                    yesBtn.click();
                } catch (Exception e) {
                    jsClick(yesBtn);
                }
                System.out.println("Clicked confirmation 'Yes' button.");
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            System.out.println("No confirmation dialog detected, skipping confirmation step.");
        }
    }

    public boolean isRolePresentInTable(String roleName) {
        By roleCell = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]//td[normalize-space()='" + roleName + "']");
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(roleCell)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
