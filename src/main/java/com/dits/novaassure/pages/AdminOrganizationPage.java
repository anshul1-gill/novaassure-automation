package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.utilities.ElementUtils;

public class AdminOrganizationPage {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ===== Sidebar Navigation =====
    private By lnkOrgManagement = By
            .xpath("//span[contains(text(),'Org Management')] | //a[contains(text(),'Org Management')]");
    private By lnkOrganizations = By.xpath("//span[contains(text(),'Organizations')]");

    // ===== Organizations List Page =====
    // Prefer stable Django admin 'Add' link selector; keep title-based fallback
    private By btnAddOrganization = By.cssSelector("a.addlink");
    private By btnAddOrganizationFallback = By.xpath("//a[@title='Add'] | //a[contains(@href,'/organizations/add')]");
    private By organizationsHeading = By
            .xpath("//h2[contains(text(),'Organizations')] | //h1[contains(text(),'Organizations')]");

    // ===== Add Organization Form =====
    private By addOrgForm = By
            .cssSelector("form#organization_form, form[action*='organizations/add'], form[method='post']");

    // ===== Add Organization Form Fields =====
    // Prefer id/name-based locators over label-following-xpaths (often brittle)
    private By selectType = By.id("type");

    private By inputTitle = By.xpath("//input[@name='title']");
    private By AllowedPrevilges = By.xpath("(//button[@title='Nothing selected'])[1]");
    private By selectAllowedPrevilges = By.xpath("(//button[@type='button' and normalize-space()='Select All'])[1]");

    private By inputDomain = By.cssSelector("#id_domain, input[name='domain'], input[placeholder*='Domain' i]");
    private By inputPagesTitle = By.xpath("//input[@name='pagesTitle']");

    private By LoginLogo = By.xpath("//input[@type='file' and @name='loginLogo']");
    private By DashboardLogo = By.xpath("//input[@type='file' and @name='dashboardLogo']");
    private By smallDashboardLogo = By.xpath("//input[@type='file' and @name='smallDashboardLogo']");
    private By iconLogo = By.xpath("//input[@type='file' and @name='iconLogo']");

    private By inputSubjectPrefix = By.xpath("//input[@name='subjectPrefix']");
    private By inputEmail = By.cssSelector("#id_email, input[name='email'], input[type='email']");
    private By inputOrgEmail = By.cssSelector("#id_organization_email, input[name='organization_email']");
    private By inputAddress = By.cssSelector("#id_address, input[name='address']");
    private By inputPhone = By.cssSelector("#id_phone, input[name='phone'], input[type='tel']");

    private By SMTPHost = By.xpath("//input[@name='smtpHost']");
    private By SMTPPort = By.xpath("//input[@name='smtpPort']");
    private By SMTPUsername = By.xpath("//input[@name='smtpUsername']");
    private By SMTPPassword = By.xpath("//input[@name='smtpPassword']");
    // ===== Form Buttons =====
    // Django admin submit is commonly: input[name=_save] / input[type=submit] /
    // button[type=submit]
    private By btnAdd = By
            .cssSelector("input[type='submit'][name='_save'], input[type='submit'], button[type='submit']");
    private By btnCancel = By.xpath("//a[contains(text(),'Cancel')] | //button[contains(text(),'Cancel')]");

    // ===== Success / Error Messages =====
    private By successMessage = By.cssSelector("ul.messagelist li.success, .alert-success, .success");
    private By errorMessage = By.cssSelector("ul.messagelist li.error, .errornote, .alert-danger, .errorlist");

    public AdminOrganizationPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ===== Navigation Methods =====

    public void navigateToOrganizations() throws InterruptedException {
        // Click Org Management in sidebar to expand it
        elementUtils.safeClick(lnkOrgManagement);
        Thread.sleep(1000);
        // Click Organizations sub-menu
        wait.until(ExpectedConditions.visibilityOfElementLocated(lnkOrganizations));
        elementUtils.safeClick(lnkOrganizations);
        Thread.sleep(3000);
        System.out.println("Navigated to Organizations. URL: " + driver.getCurrentUrl());
    }

    public void navigateToOrganizationsDirectly() {
        driver.get("https://fleet.dev.novaassure.com/admin/organizations/");
    }

    public void clickAddOrganization() throws InterruptedException {
        // Wait for heading first so we know we are on the list page
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(organizationsHeading),
                ExpectedConditions.urlContains("/admin/organizations")));

        try {
            wait.until(ExpectedConditions.elementToBeClickable(btnAddOrganization));
            elementUtils.safeClick(btnAddOrganization);
        } catch (Exception e) {
            // fallback
            wait.until(ExpectedConditions.elementToBeClickable(btnAddOrganizationFallback));
            elementUtils.safeClick(btnAddOrganizationFallback);
        }

        // Wait until the add form is actually present (URL + form)
        wait.until(ExpectedConditions.urlContains("organizations/add"));
        wait.until(ExpectedConditions.presenceOfElementLocated(addOrgForm));

        Thread.sleep(500);
        System.out.println("Clicked + Organization. URL: " + driver.getCurrentUrl());
    }

    // ===== Form Fill Methods =====

    public void selectType(String type) {
        try {
            if (type == null || type.isBlank())
                return;
            WebElement typeDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(selectType));
            Select select = new Select(typeDropdown);
            select.selectByVisibleText(type);
        } catch (Exception e) {
            System.out.println("selectType failed: " + e.getMessage());
        }
    }

    public void enterTitle(String title) {
        elementUtils.doSendKeysWithClear(inputTitle, title);
    }

    public void enterDomain(String domain) {
        elementUtils.doSendKeysWithClear(inputDomain, domain);
    }

    public void enterPagesTitle(String pagesTitle) {
        elementUtils.doSendKeysWithClear(inputPagesTitle, pagesTitle);
    }

    public void enterSubjectPrefix(String prefix) {
        elementUtils.doSendKeysWithClear(inputSubjectPrefix, prefix);
    }

    public void enterEmail(String email) {
        elementUtils.doSendKeysWithClear(inputEmail, email);
    }

    public void enterOrgEmail(String orgEmail) {
        elementUtils.doSendKeysWithClear(inputOrgEmail, orgEmail);
    }

    public void enterAddress(String address) {
        elementUtils.doSendKeysWithClear(inputAddress, address);
    }

    public void enterPhone(String phone) {
        elementUtils.doSendKeysWithClear(inputPhone, phone);
    }

    // ===== Allowed Privileges =====
    public void selectAllAllowedPrivileges() throws InterruptedException {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(AllowedPrevilges));
            elementUtils.safeClick(AllowedPrevilges);
            Thread.sleep(500);
            wait.until(ExpectedConditions.elementToBeClickable(selectAllowedPrevilges));
            elementUtils.safeClick(selectAllowedPrevilges);
            Thread.sleep(500);
            // Close the dropdown by pressing Escape
            elementUtils.pressEscapeKey();
        } catch (Exception e) {
            System.out.println("selectAllAllowedPrivileges failed: " + e.getMessage());
        }
    }

    // ===== Logo Upload Methods =====
    public void uploadLoginLogo(String filePath) {
        try {
            WebElement fileInput = driver.findElement(LoginLogo);
            fileInput.sendKeys(filePath);
        } catch (Exception e) {
            System.out.println("uploadLoginLogo failed: " + e.getMessage());
        }
    }

    public void uploadDashboardLogo(String filePath) {
        try {
            WebElement fileInput = driver.findElement(DashboardLogo);
            fileInput.sendKeys(filePath);
        } catch (Exception e) {
            System.out.println("uploadDashboardLogo failed: " + e.getMessage());
        }
    }

    public void uploadSmallDashboardLogo(String filePath) {
        try {
            WebElement fileInput = driver.findElement(smallDashboardLogo);
            fileInput.sendKeys(filePath);
        } catch (Exception e) {
            System.out.println("uploadSmallDashboardLogo failed: " + e.getMessage());
        }
    }

    public void uploadIconLogo(String filePath) {
        try {
            WebElement fileInput = driver.findElement(iconLogo);
            fileInput.sendKeys(filePath);
        } catch (Exception e) {
            System.out.println("uploadIconLogo failed: " + e.getMessage());
        }
    }

    // ===== SMTP Fields =====
    public void enterSMTPHost(String host) {
        elementUtils.doSendKeysWithClear(SMTPHost, host);
    }

    public void enterSMTPPort(String port) {
        elementUtils.doSendKeysWithClear(SMTPPort, port);
    }

    public void enterSMTPUsername(String username) {
        elementUtils.doSendKeysWithClear(SMTPUsername, username);
    }

    public void enterSMTPPassword(String password) {
        elementUtils.doSendKeysWithClear(SMTPPassword, password);
    }

    public void clickAddButton() throws InterruptedException {
        // Ensure we are on add form page before trying submit
        wait.until(ExpectedConditions.presenceOfElementLocated(addOrgForm));

        elementUtils.scrollToElement(btnAdd);
        Thread.sleep(200);
        elementUtils.safeClick(btnAdd);

        // Post-submit: either success message appears OR URL goes back to changelist
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(successMessage),
                ExpectedConditions.urlMatches(".*/admin/organizations/?$")));

        Thread.sleep(300);
        System.out.println("Clicked Add button. URL: " + driver.getCurrentUrl());
    }

    public void clickCancelButton() {
        elementUtils.safeClick(btnCancel);
    }

    // ===== Fill the complete Add Organization form =====
    public void fillOrganizationForm(String type, String title, String domain,
            String pagesTitle, String subjectPrefix,
            String email, String orgEmail,
            String address, String phone,
            String smtpHost, String smtpPort,
            String smtpUsername, String smtpPassword) throws InterruptedException {
        // Make sure the form is present before we start typing
        wait.until(ExpectedConditions.presenceOfElementLocated(addOrgForm));

        selectType(type);
        enterTitle(title);
        selectAllAllowedPrivileges();
        enterDomain(domain);
        enterPagesTitle(pagesTitle);
        enterSubjectPrefix(subjectPrefix);
        enterEmail(email);
        enterOrgEmail(orgEmail);
        enterAddress(address);
        enterPhone(phone);
        enterSMTPHost(smtpHost);
        enterSMTPPort(smtpPort);
        enterSMTPUsername(smtpUsername);
        enterSMTPPassword(smtpPassword);
    }

    // ===== Verification Methods =====

    public boolean isOrganizationsPageDisplayed() {
        try {
            return elementUtils.isElementDisplayed(organizationsHeading) ||
                    driver.getCurrentUrl().contains("organizations");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAddFormDisplayed() {
        try {
            return driver.getCurrentUrl().contains("organizations/add") && elementUtils.isElementDisplayed(addOrgForm);
        } catch (Exception e) {
            return driver.getCurrentUrl().contains("organizations/add");
        }
    }

    public boolean isSuccessMessageDisplayed() {
        try {
            return elementUtils.isElementDisplayed(successMessage);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return elementUtils.isElementDisplayed(errorMessage);
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
