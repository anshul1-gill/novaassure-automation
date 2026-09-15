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

public class AdminUserRevamp {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;
    private WebDriverWait longWait;

    // Navigation
    private By sidebarUsersRevamp = By.xpath("//a[.//span[normalize-space()='Users Revamping']]");
    private By btnAddUser = By.xpath("//button[.//span[normalize-space()='Add User']]");

    // Form Fields
    private By formAddUser = By.xpath("//form[contains(@class,'add-user-form') or ancestor::div[contains(@class,'add-user-form')]]");
    private By inputFirstName = By.xpath("//input[@id='field-2']");
    private By inputLastName = By.xpath("//input[@id='field-3']");
    private By inputEmail = By.xpath("//input[@id='field-4']");
    private By inputDriverLicense = By.xpath("//input[@id='field-12']");
    private By inputCompany = By.xpath("//input[@id='field-13']");
    private By inputPhone = By.xpath("//input[@id='field-14']");
    private By inputSms = By.xpath("//input[@id='field-15']");
    private By inputStreetAddress = By.xpath("//input[@id='field-16']");
    private By inputCity = By.xpath("//input[@id='field-17']");
    private By inputState = By.xpath("//input[@id='field-18']");
    private By inputZipCode = By.xpath("//input[@id='field-19']");
    private By inputComment = By.xpath("//textarea[@id='field-20']");

    // Checkboxes
    private By chkSuperAdmin = By.xpath("//p-checkbox[@id='field-1']//div[contains(@class,'p-checkbox-box')]");
    private By chkDriver = By.xpath("//p-checkbox[@id='field-11']//div[contains(@class,'p-checkbox-box')]");

    // Dropdowns / MultiSelects
    private By dropdownAssignCustomers = By.xpath("//p-dropdown[@id='field-0']//div[contains(@class,'p-dropdown-trigger')]");
    private By multiSelectRoles = By.xpath("//p-multiselect[@id='field-6']//div[contains(@class,'p-multiselect-trigger')]");
    private By multiSelectAllowedGroups = By.xpath("//p-multiselect[@id='field-7']//div[contains(@class,'p-multiselect-trigger')]");
    private By dropdownHomepage = By.xpath("//p-dropdown[@id='field-10']//div[contains(@class,'p-dropdown-trigger')]");
    private By dropdownTopHierarchy = By.xpath("//p-dropdown[@id='field-22']//div[contains(@class,'p-dropdown-trigger')]");

    // Buttons
    private By btnSubmit = By.xpath("//button[@type='submit' or .//span[normalize-space()='Add'] or .//span[normalize-space()='Save']]");
    
    // TOAST (success / error)
    private By toastSuccess = By.xpath("//div[contains(@class,'p-toast-message-success')]");
    private By toastError = By.xpath("//div[contains(@class,'p-toast-message-error')]");

    // File upload
    private By fileProfilePic = By.xpath("//input[@type='file' and @accept='image/*']");

    public AdminUserRevamp(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.LONG_WAIT));
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void safeClick(By locator) {
        try {
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
            el.click();
        } catch (Exception e) {
            try {
                // Short wait to let Angular finish DOM updates
                Thread.sleep(500); 
                WebElement refetchedEl = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                jsClick(refetchedEl);
            } catch (Exception ex) {
                System.out.println("Failed to click element " + locator + ": " + ex.getMessage());
                throw new RuntimeException(ex);
            }
        }
    }
    
    public void navigateToUsersRevamp() throws InterruptedException {
        longWait.until(ExpectedConditions.visibilityOfElementLocated(sidebarUsersRevamp));
        safeClick(sidebarUsersRevamp);
        Thread.sleep(Constants.Waits.STANDARD);
        System.out.println("Navigated to Users Revamp page.");
    }

    private void waitForAngularRender() {
        try {
            By spinner = By.xpath(
                    "//div[contains(@class,'p-blockui') or " +
                            "contains(@class,'spinner') or " +
                            "contains(@class,'loading-overlay') or " +
                            "contains(@class,'p-progress-spinner')]");
            wait.until(ExpectedConditions.invisibilityOfElementLocated(spinner));
        } catch (Exception ignored) {
        }
        try {
            Thread.sleep(Constants.Waits.BRIEF);
        } catch (Exception ignored) {
        }
    }

    public void clickAddUser() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddUser));
        safeClick(btnAddUser);
        waitForAngularRender();
        Thread.sleep(Constants.Waits.STANDARD);
        System.out.println("Clicked 'Add User' button.");
    }

    public boolean isAddFormDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(formAddUser)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSuccessMessageDisplayed() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT));
            return shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(toastSuccess)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorMessageDisplayed() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT));
            return shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(toastError)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessageText() {
        try {
            return driver.findElement(toastError).getText();
        } catch (Exception e) {
            return "No error text found in toast";
        }
    }

    public void dumpInvalidFields() {
        java.util.List<WebElement> invalidFields = driver.findElements(By.xpath("//*[contains(@class, 'ng-invalid') and not(self::form)]"));
        System.out.println("Invalid fields count: " + invalidFields.size());
        for (WebElement el : invalidFields) {
            String tagName = el.getTagName();
            String name = el.getAttribute("name");
            String id = el.getAttribute("id");
            String placeholder = el.getAttribute("placeholder");
            String text = el.getText();
            System.out.println("Invalid field: tag=" + tagName + ", name=" + name + ", id=" + id + ", placeholder=" + placeholder + ", text(snippet)=" + (text.length() > 30 ? text.substring(0, 30) : text));
        }
    }

    public void fillUserInformation(String firstName, String lastName, String email) {
        elementUtils.setInputValueWithFallback(inputFirstName, firstName, "First Name");
        elementUtils.setInputValueWithFallback(inputLastName, lastName, "Last Name");
        elementUtils.setInputValueWithFallback(inputEmail, email, "Email");
    }

    public void selectFirstRole() throws InterruptedException {
        safeClick(multiSelectRoles);
        Thread.sleep(Constants.Waits.BRIEF);
        
        // Wait for list items to appear and click the first one
        By firstItem = By.xpath("//div[contains(@class,'p-multiselect-items-wrapper')]//li[contains(@class,'p-multiselect-item')][1]");
        safeClick(firstItem);
        ((JavascriptExecutor) driver).executeScript("document.body.click();");
        Thread.sleep(Constants.Waits.BRIEF);
    }

    public void uploadProfilePicture(String absolutePath) {
        try {
            driver.findElement(fileProfilePic).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Could not upload profile picture: " + e.getMessage());
        }
    }

    public void toggleSuperAdmin() {
        safeClick(chkSuperAdmin);
    }

    public void selectFirstCustomer() throws InterruptedException {
        safeClick(dropdownAssignCustomers);
        Thread.sleep(Constants.Waits.BRIEF);
        
        // Wait for list items to appear and click the first one
        By firstItem = By.xpath("//div[contains(@class,'p-dropdown-items-wrapper')]//li[contains(@class,'p-dropdown-item')][1]");
        safeClick(firstItem);
        Thread.sleep(Constants.Waits.BRIEF);
    }

    public void fillContactInformation(String company, String phone, String sms) {
        elementUtils.doSendKeysWithClear(inputCompany, company);
        elementUtils.doSendKeysWithClear(inputPhone, phone);
        elementUtils.doSendKeysWithClear(inputSms, sms);
    }
    
    public void fillDriverDetails(String licenseNumber) {
        safeClick(chkDriver);
        elementUtils.doSendKeysWithClear(inputDriverLicense, licenseNumber);
    }

    public void fillAddress(String street, String city, String state, String zipCode) {
        elementUtils.doSendKeysWithClear(inputStreetAddress, street);
        elementUtils.doSendKeysWithClear(inputCity, city);
        elementUtils.doSendKeysWithClear(inputState, state);
        elementUtils.doSendKeysWithClear(inputZipCode, zipCode);
    }

    public void fillOtherInfo(String comment) {
        elementUtils.doSendKeysWithClear(inputComment, comment);
    }
    
    public void submitForm() throws InterruptedException {
        try {
            safeClick(btnSubmit);
            Thread.sleep(Constants.Waits.STANDARD);
            System.out.println("Clicked submit form button.");
        } catch (Exception e) {
            System.out.println("Could not click submit button: " + e.getMessage());
        }
    }
}
