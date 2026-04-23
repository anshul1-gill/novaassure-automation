package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class AdminOrganizationPage {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ===== Sidebar Navigation =====
    private By lnkOrgManagement = By
            .xpath("//span[contains(text(),'Org Management')] | //a[contains(text(),'Org Management')]");
    private By lnkOrganizations = By.xpath("//span[contains(text(),'Organizations')]");
    private By lnkOrganizationLevel = By
            .xpath("//span[contains(normalize-space(),'Organization Level')] | //a[contains(normalize-space(),'Organization Level')]");

    // ===== Organizations List Page =====
    // Prefer stable Django admin 'Add' link selector; keep title-based fallback
    private By btnAddOrganization = By.cssSelector("a.addlink");
    private By btnAddOrganizationFallback = By.xpath("//a[@title='Add'] | //a[contains(@href,'/organizations/add')]");
    private By organizationsHeading = By
            .xpath("//h2[contains(text(),'Organizations')] | //h1[contains(text(),'Organizations')]");
    private By organizationLevelHeading = By.xpath(
            "//h1[contains(normalize-space(),'Organization Level')] | //h2[contains(normalize-space(),'Organization Level')] | //h3[contains(normalize-space(),'Organization Level')]");

    // ===== Add Organization Form =====
    private By addOrgForm = By
            .cssSelector("form#organization_form, form[action*='organizations/add'], form[method='post']");

    // ===== Add Organization Form Fields =====
    // Prefer id/name-based locators over label-following-xpaths (often brittle)
    private By selectType = By.id("type");
    private By selectHierarchyType = By.cssSelector("select[name='hierarchyType'], #hierarchyType, #id_hierarchyType");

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
    private By inputEmail = By.cssSelector("input[name='email']");
    private By inputOrgEmail = By.cssSelector("input[name='organizationEmail'], input[name='organization_email']");
    private By inputAddress = By.cssSelector("input[name='address']");
    private By inputPhone = By.cssSelector("input[name='phone']");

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

    // ===== Organizations List — Dynamic Row Selection =====
    private By firstOrgTitle = By
            .xpath("//table[@id='users-table']//tbody/tr[1]//td[contains(@data-href,'organizations/detail')]");

    // ===== Edit Organization — Navigation =====
    private By editIcon = By.xpath("//a[contains(@href,'organizations/edit')] | //a[@title='Edit']");
    private By deleteOrgButton = By.xpath("//a[contains(@href,'organizations/delete')]"
            + " | //a[@title='Delete']"
            + " | //button[normalize-space()='Delete']"
            + " | //input[@name='_delete']"
            + " | //input[@value='Delete']"
            + " | //a[contains(@class,'delete')]");
    private By editOrgForm = By
            .cssSelector("form[action*='organizations/edit'], form[method='post']");
    private By btnEditSubmit = By
            .xpath("//button[@type='submit' and normalize-space()='Edit']");

    // ===== Detail Page — Field Value Locators =====
    private By detailTitle = By.xpath("//td[text()='Title']/following-sibling::td | //th[text()='Title']/following-sibling::td");
    private By detailDomain = By.xpath("//td[text()='Domain']/following-sibling::td | //th[text()='Domain']/following-sibling::td");
    private By detailPagesTitle = By.xpath("//td[text()='Pages Title']/following-sibling::td | //th[text()='Pages Title']/following-sibling::td");
    private By detailEmail = By.xpath("//td[text()='Email']/following-sibling::td | //th[text()='Email']/following-sibling::td");
    private By detailPhone = By.xpath("//td[text()='Phone']/following-sibling::td | //th[text()='Phone']/following-sibling::td");
    private By detailAddress = By.xpath("//td[text()='Address']/following-sibling::td | //th[text()='Address']/following-sibling::td");
    private By actionButton = By.xpath(
            "//button[@title='Actions' and contains(@class,'dropdown-toggle')] | //button[contains(normalize-space(),'Actions') and contains(@class,'dropdown-toggle')]");
    private By switchOrganizationLink = By.xpath(
            "//a[contains(@href,'/admin/organizations/switch/') and normalize-space()='Switch'] | //a[normalize-space()='Switch']");

    // ===== Success / Error Messages =====
    private By successMessage = By.cssSelector("ul.messagelist li.success, .alert-success, .success");
    private By errorMessage = By.cssSelector("ul.messagelist li.error, .errornote, .alert-danger, .errorlist");

    // ===== Listing Page — Search =====
    private By searchInput = By.xpath("//div[contains(@class,'filter')]//input | //input[@type='search'] | //input[contains(@placeholder,'Search') or contains(@placeholder,'search')] | //div[@id='users-table_filter']//input");

    // ===== Listing Page — Toggle Activate/Deactivate =====
    private By toggleStatusIcon = By.xpath("//i[contains(@class,'toggle-status-icon')]");
    private By firstToggleStatusIcon = By.xpath("(//i[contains(@class,'toggle-status-icon')])[1]");

    // ===== Listing Page — Alertify.js Confirmation Dialog =====
    private By confirmDialogContainer = By.cssSelector("div.ajs-dialog, div.alertify");
    private By confirmDialogMessage = By.cssSelector("div.ajs-body div.ajs-content, div.ajs-message");
    private By confirmYesButton = By.cssSelector("button.ajs-ok");
    private By confirmNoButton = By.cssSelector("button.ajs-cancel");

    // ===== Listing Page — Table Rows =====
    private By tableRows = By.xpath("//table[@id='users-table']//tbody/tr");
    private By emptyTableMessage = By.cssSelector(".dataTables_empty, .empty-message, td.dataTables_empty");

    // ===== Organization Level Page =====
    private By btnAddLevel = By.xpath("//button[@type='button' and normalize-space()='Add Level']");
    private By hierarchyLevelDialog = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']])[last()]");
    private By inputLevelLabel = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']]//input[@id='level-label'])[last()]");
    private By inputLevelOrder = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']]//input[contains(@class,'p-inputnumber-input') and @placeholder='0, 1, 2...'])[last()]");
    private By btnSaveLevel = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']]//button[.//span[normalize-space()='Add Level'] or normalize-space()='Add Level' or .//span[normalize-space()='Add Label'] or normalize-space()='Add Label' or .//span[normalize-space()='Save'] or normalize-space()='Save'])[last()]");
    private By btnUpdateLevel = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']]//button[not(@disabled) and ("
                    + ".//span[normalize-space()='Update Level']"
                    + " or normalize-space()='Update Level'"
                    + " or .//span[contains(normalize-space(),'Update')]"
                    + " or contains(normalize-space(),'Update'))])[last()]");
    private By levelDeleteConfirmButton = By.xpath(
            "(//div[contains(@class,'p-dialog') or contains(@class,'p-confirm-dialog') or contains(@class,'p-confirmdialog')]//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes' or .//span[normalize-space()='Delete'] or normalize-space()='Delete' or .//span[normalize-space()='Confirm'] or normalize-space()='Confirm'])[last()]");
    private By btnBulkImport = By.xpath(
            "//button[.//span[normalize-space()='Bulk Import'] or normalize-space()='Bulk Import']");
    private By bulkImportDialog = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//button[.//span[normalize-space()='Import'] or normalize-space()='Import']])[last()]");
    private By bulkImportFileInput = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//button[.//span[normalize-space()='Import'] or normalize-space()='Import']]//input[@type='file'])[last()]");
    private By btnImportCsv = By.xpath(
            "(//div[contains(@class,'p-dialog') and .//button[.//span[normalize-space()='Import'] or normalize-space()='Import']]//button[.//span[normalize-space()='Import'] or normalize-space()='Import'])[last()]");

    public AdminOrganizationPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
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

    public void navigateToOrganizationLevel() throws InterruptedException {
        elementUtils.safeClick(lnkOrgManagement);
        Thread.sleep(1000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(lnkOrganizationLevel));
        elementUtils.safeClick(lnkOrganizationLevel);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/admin/organization-hierarchy"),
                ExpectedConditions.visibilityOfElementLocated(organizationLevelHeading),
                ExpectedConditions.visibilityOfElementLocated(btnAddLevel)));
        Thread.sleep(1000);
        System.out.println("Navigated to Organization Level. URL: " + driver.getCurrentUrl());
    }

    public void clickAddLevelButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddLevel));
        elementUtils.scrollToElement(btnAddLevel);
        Thread.sleep(200);
        elementUtils.safeClick(btnAddLevel);
        waitForHierarchyLevelDialog();
        Thread.sleep(1000);
        System.out.println("Clicked Add Level button");
    }

    public void clickBulkImportButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnBulkImport));
        elementUtils.scrollToElement(btnBulkImport);
        Thread.sleep(200);
        elementUtils.safeClick(btnBulkImport);
        wait.until(ExpectedConditions.visibilityOfElementLocated(bulkImportDialog));
        Thread.sleep(500);
        System.out.println("Clicked Bulk Import button");
    }

    public void enterLevelLabel(String label) {
        elementUtils.doSendKeysWithClear(inputLevelLabel, label);
    }

    public void enterLevelOrder(String order) {
        elementUtils.doSendKeysWithClear(inputLevelOrder, order);
    }

    public void saveLevel() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnSaveLevel));
        elementUtils.safeClick(btnSaveLevel);
        Thread.sleep(1500);
        System.out.println("Clicked Add Level/Save button for organization level");
    }

    public void clickUpdateLevelButton() throws InterruptedException {
        waitForHierarchyLevelDialog();
        WebElement updateButton = wait.until(ExpectedConditions.visibilityOfElementLocated(btnUpdateLevel));
        elementUtils.scrollToElement(updateButton);
        Thread.sleep(300);

        try {
            wait.until(driver -> updateButton.isDisplayed() && updateButton.isEnabled());
            updateButton.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", updateButton);
        }

        Thread.sleep(1500);
        System.out.println("Clicked Update Level button for organization level");
    }

    public void uploadHierarchyCsv(String filePath) throws InterruptedException {
        WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(bulkImportFileInput));
        fileInput.sendKeys(filePath);
        Thread.sleep(1000);
        System.out.println("Uploaded hierarchy CSV: " + filePath);
    }

    public void clickImportCsvButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnImportCsv));
        elementUtils.safeClick(btnImportCsv);
        Thread.sleep(1000);
        System.out.println("Clicked Import button for hierarchy bulk import");
    }

    public void bulkImportHierarchy(String filePath) throws InterruptedException {
        clickBulkImportButton();
        uploadHierarchyCsv(filePath);
        clickImportCsvButton();
        waitForBulkImportCompletion();
    }

    public void addOrganizationLevel(String label, String order, boolean selectCheckbox) throws InterruptedException {
        addOrganizationLevel(label, order, selectCheckbox, selectCheckbox, selectCheckbox);
    }

    public void addOrganizationLevel(String label, String order, boolean selectName, boolean selectDescription,
            boolean selectAddress) throws InterruptedException {
        clickAddLevelButton();
        enterLevelLabel(label);
        enterLevelOrder(order);
        setAvailableFields(selectName, selectDescription, selectAddress);
        saveLevel();
        waitForOrganizationLevelVisible(label);
    }

    public void updateOrganizationLevel(String currentLabel, String updatedLabel, String updatedOrder,
            boolean selectName, boolean selectDescription, boolean selectAddress) throws InterruptedException {
        clickEditLevelButton(currentLabel);
        enterLevelLabel(updatedLabel);
        enterLevelOrder(updatedOrder);
        setAvailableFields(selectName, selectDescription, selectAddress);
        clickLevelFieldBeforeUpdate();
        clickUpdateLevelButton();
        waitForOrganizationLevelVisible(updatedLabel);
    }

    public void deleteOrganizationLevel(String label) throws InterruptedException {
        By deleteButton = getOrganizationLevelDeleteButton(label);
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton));
        elementUtils.scrollToElement(deleteButton);
        elementUtils.safeClick(deleteButton);
        confirmDeleteLevelIfPresent();
        waitForOrganizationLevelNotVisible(label);
        System.out.println("Deleted organization level: " + label);
    }

    public boolean isOrganizationLevelVisible(String label) {
        try {
            By levelByLabel = getOrganizationLevelLocator(label);
            wait.until(ExpectedConditions.visibilityOfElementLocated(levelByLabel));
            return elementUtils.isElementDisplayed(levelByLabel);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isBulkImportDialogDisplayed() {
        try {
            return elementUtils.isElementDisplayed(bulkImportDialog);
        } catch (Exception e) {
            return false;
        }
    }

    public void waitForOrganizationLevelVisible(String label) {
        try {
            By levelByLabel = getOrganizationLevelLocator(label);
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(levelByLabel),
                    ExpectedConditions.presenceOfElementLocated(levelByLabel)));
        } catch (Exception e) {
            System.out.println("waitForOrganizationLevelVisible failed for '" + label + "': " + e.getMessage());
        }
    }

    public void waitForOrganizationLevelNotVisible(String label) {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(getOrganizationLevelLocator(label)));
        } catch (Exception e) {
            System.out.println("waitForOrganizationLevelNotVisible failed for '" + label + "': " + e.getMessage());
        }
    }

    public boolean isHierarchyFieldSelected(String fieldLabel) {
        try {
            WebElement checkboxBox = wait.until(ExpectedConditions.visibilityOfElementLocated(getHierarchyFieldCheckboxBox(fieldLabel)));
            String classValue = checkboxBox.getAttribute("class");
            if (classValue != null && classValue.contains("p-highlight")) {
                return true;
            }

            WebElement checkboxInput = driver.findElement(getHierarchyFieldCheckboxInput(fieldLabel));
            String ariaChecked = checkboxInput.getAttribute("aria-checked");
            if ("true".equalsIgnoreCase(ariaChecked) || checkboxInput.isSelected()) {
                return true;
            }

            Object checkedState = ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].checked === true;", checkboxInput);
            return Boolean.TRUE.equals(checkedState);
        } catch (Exception e) {
            return false;
        }
    }

    private By getOrganizationLevelLocator(String label) {
        String escapedLabel = escapeXPath(label);
        return By.xpath(
                "//table//tr[.//td[normalize-space()=" + escapedLabel + "]"
                        + " or .//span[normalize-space()=" + escapedLabel + "]"
                        + " or .//div[normalize-space()=" + escapedLabel + "]]"
                        + " | //*[normalize-space()=" + escapedLabel + "]"
                        + " | //td[normalize-space()=" + escapedLabel + "]"
                        + " | //span[normalize-space()=" + escapedLabel + "]"
                        + " | //div[normalize-space()=" + escapedLabel + "]"
                        + " | //input[@value=" + escapedLabel + "]"
                        + " | //textarea[normalize-space()=" + escapedLabel + "]");
    }

    private void waitForHierarchyLevelDialog() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(hierarchyLevelDialog));
    }

    private void clickLevelFieldBeforeUpdate() throws InterruptedException {
        WebElement levelLabelField = wait.until(ExpectedConditions.visibilityOfElementLocated(inputLevelLabel));
        elementUtils.scrollToElement(levelLabelField);
        levelLabelField.click();
        Thread.sleep(300);
        System.out.println("Clicked level label field before update");
    }

    private void setAvailableFields(boolean selectName, boolean selectDescription, boolean selectAddress)
            throws InterruptedException {
        setHierarchyFieldSelected("Name", selectName);
        setHierarchyFieldSelected("Description", selectDescription);
        setHierarchyFieldSelected("Address", selectAddress);
    }

    private void setHierarchyFieldSelected(String fieldLabel, boolean shouldBeSelected) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(getHierarchyFieldCheckboxBox(fieldLabel)));
        boolean currentlySelected = isHierarchyFieldSelected(fieldLabel);
        if (currentlySelected == shouldBeSelected) {
            System.out.println("Field checkbox already in expected state: " + fieldLabel + " = " + shouldBeSelected);
            return;
        }

        By clickableLocator = getHierarchyFieldCheckboxLabel(fieldLabel);
        if (!elementUtils.isElementDisplayed(clickableLocator)) {
            clickableLocator = getHierarchyFieldCheckboxBox(fieldLabel);
        }

        elementUtils.safeClick(clickableLocator);
        Thread.sleep(300);
        if (isHierarchyFieldSelected(fieldLabel) != shouldBeSelected) {
            WebElement checkboxInput = wait.until(ExpectedConditions.presenceOfElementLocated(getHierarchyFieldCheckboxInput(fieldLabel)));
            ((JavascriptExecutor) driver).executeScript(
                    "if (arguments[0].checked !== arguments[1]) {"
                            + " arguments[0].click();"
                            + "} return arguments[0].checked;",
                    checkboxInput, shouldBeSelected);
            Thread.sleep(300);
        }
        wait.until(driver -> isHierarchyFieldSelected(fieldLabel) == shouldBeSelected);
        System.out.println("Updated field checkbox: " + fieldLabel + " = " + shouldBeSelected);
    }

    private By getHierarchyFieldCheckboxBox(String fieldLabel) {
        return By.xpath(getHierarchyFieldContainerXpath(fieldLabel) + "//div[contains(@class,'p-checkbox-box')]");
    }

    private By getHierarchyFieldCheckboxLabel(String fieldLabel) {
        return By.xpath(getHierarchyFieldContainerXpath(fieldLabel)
                + "//label[@for=" + escapeXPath(getHierarchyFieldInputId(fieldLabel))
                + " or contains(normalize-space(.), " + escapeXPath(fieldLabel) + ")]");
    }

    private By getHierarchyFieldCheckboxInput(String fieldLabel) {
        return By.xpath(getHierarchyFieldContainerXpath(fieldLabel)
                + "//input[@type='checkbox' and (@id=" + escapeXPath(getHierarchyFieldInputId(fieldLabel))
                + " or contains(@id, " + escapeXPath(fieldLabel.trim().toLowerCase()) + "))]");
    }

    private String getVisibleHierarchyDialogXpath() {
        return "(//div[contains(@class,'p-dialog') and .//input[@id='level-label']])[last()]";
    }

    private String getHierarchyFieldContainerXpath(String fieldLabel) {
        String escapedFieldLabel = escapeXPath(fieldLabel);
        return getVisibleHierarchyDialogXpath()
                + "//div[contains(@class,'field-checkbox')]["
                + ".//p-checkbox[@formcontrolname=" + escapeXPath(getHierarchyFieldFormControlName(fieldLabel))
                + " or @inputid=" + escapeXPath(getHierarchyFieldInputId(fieldLabel)) + "]"
                + " or .//input[@type='checkbox' and (@id=" + escapeXPath(getHierarchyFieldInputId(fieldLabel))
                + " or contains(@id, " + escapeXPath(fieldLabel.trim().toLowerCase()) + "))]"
                + " or .//label[@for=" + escapeXPath(getHierarchyFieldInputId(fieldLabel))
                + " or contains(normalize-space(.), " + escapedFieldLabel + ")]]";
    }

    private String getHierarchyFieldInputId(String fieldLabel) {
        return switch (fieldLabel.trim().toLowerCase()) {
            case "name" -> "field-name";
            case "description" -> "field-description";
            case "address" -> "field-address";
            default -> throw new IllegalArgumentException("Unsupported hierarchy field label: " + fieldLabel);
        };
    }

    private String getHierarchyFieldFormControlName(String fieldLabel) {
        return switch (fieldLabel.trim().toLowerCase()) {
            case "name" -> "isName";
            case "description" -> "isDescription";
            case "address" -> "isAddress";
            default -> throw new IllegalArgumentException("Unsupported hierarchy field label: " + fieldLabel);
        };
    }

    private void clickEditLevelButton(String label) throws InterruptedException {
        By editButton = getOrganizationLevelEditButton(label);
        wait.until(ExpectedConditions.elementToBeClickable(editButton));
        elementUtils.scrollToElement(editButton);
        elementUtils.safeClick(editButton);
        waitForHierarchyLevelDialog();
        Thread.sleep(500);
        System.out.println("Clicked Edit button for level: " + label);
    }

    private By getOrganizationLevelEditButton(String label) {
        String escapedLabel = escapeXPath(label);
        return By.xpath(
                "//table//tr[.//td[normalize-space()=" + escapedLabel + "] or .//*[normalize-space()=" + escapedLabel + "]]"
                        + "//button[contains(@class,'edit-btn') or @icon='pi pi-pen-to-square' or .//span[contains(@class,'pi-pen-to-square')]]");
    }

    private By getOrganizationLevelDeleteButton(String label) {
        String escapedLabel = escapeXPath(label);
        return By.xpath(
                "//table//tr[.//td[normalize-space()=" + escapedLabel + "] or .//*[normalize-space()=" + escapedLabel + "]]"
                        + "//button[contains(@class,'delete-btn') or @icon='pi pi-trash' or .//span[contains(@class,'pi-trash')]]");
    }

    private void confirmDeleteLevelIfPresent() throws InterruptedException {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        try {
            Alert alert = shortWait.until(ExpectedConditions.alertIsPresent());
            System.out.println("Delete level browser alert text: " + alert.getText());
            alert.accept();
            Thread.sleep(500);
            return;
        } catch (Exception ignored) {
            // No browser alert; fall through to in-page confirmation.
        }

        try {
            shortWait.until(ExpectedConditions.elementToBeClickable(levelDeleteConfirmButton));
            elementUtils.safeClick(levelDeleteConfirmButton);
            Thread.sleep(1000);
            System.out.println("Confirmed delete level from in-page dialog");
        } catch (Exception e) {
            System.out.println("No explicit delete confirmation dialog was detected for hierarchy level");
        }
    }

    private void waitForBulkImportCompletion() throws InterruptedException {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.invisibilityOfElementLocated(bulkImportDialog),
                    ExpectedConditions.visibilityOfElementLocated(successMessage),
                    ExpectedConditions.visibilityOfElementLocated(errorMessage)));
            Thread.sleep(1000);
            System.out.println("Bulk import flow completed. URL: " + driver.getCurrentUrl());
        } catch (Exception e) {
            System.out.println("waitForBulkImportCompletion failed: " + e.getMessage());
            throw e;
        }
    }

    private String escapeXPath(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }

        StringBuilder xpath = new StringBuilder("concat(");
        String[] parts = value.split("'");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                xpath.append(", \"'\", ");
            }
            xpath.append("'").append(parts[i]).append("'");
        }
        xpath.append(")");
        return xpath.toString();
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

    public void selectHierarchyType(String hierarchyType) {
        try {
            if (hierarchyType == null || hierarchyType.isBlank()) {
                return;
            }
            WebElement hierarchyDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(selectHierarchyType));
            Select select = new Select(hierarchyDropdown);
            select.selectByValue(hierarchyType);
        } catch (Exception e) {
            System.out.println("selectHierarchyType failed: " + e.getMessage());
        }
    }

    public String getSelectedHierarchyType() {
        try {
            WebElement hierarchyDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(selectHierarchyType));
            Select select = new Select(hierarchyDropdown);
            return select.getFirstSelectedOption().getAttribute("value");
        } catch (Exception e) {
            System.out.println("getSelectedHierarchyType failed: " + e.getMessage());
            return "";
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

        // Post-submit: success message appears, OR URL goes back to list, OR redirects to detail page
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(successMessage),
                ExpectedConditions.urlMatches(".*/admin/organizations/?$"),
                ExpectedConditions.urlMatches(".*/admin/organizations/detail/\\d+.*")));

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

    // ============================================================
    //                 EDIT ORGANIZATION FLOW
    // ============================================================

    // ===== Organization Selection (List Page) =====

    /**
     * Click the first (topmost / newest) organization in the list table.
     * The newest org always appears at the top (sorted by descending ID).
     */
    public void clickFirstOrganization() throws InterruptedException {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(organizationsHeading),
                ExpectedConditions.urlContains("/admin/organizations")));

        wait.until(ExpectedConditions.elementToBeClickable(firstOrgTitle));
        elementUtils.safeClick(firstOrgTitle);

        // Wait for the detail page to load
        wait.until(ExpectedConditions.urlContains("organizations/detail"));
        Thread.sleep(1000);
        System.out.println("Clicked first organization. URL: " + driver.getCurrentUrl());
    }

    /**
     * Click a specific organization by its title text in the list table.
     */
    public void clickOrganizationByTitle(String title) throws InterruptedException {
        By orgByTitle = By.xpath("//td[normalize-space()='" + title + "']");

        wait.until(ExpectedConditions.elementToBeClickable(orgByTitle));
        elementUtils.safeClick(orgByTitle);

        wait.until(ExpectedConditions.urlContains("organizations/detail"));
        Thread.sleep(1000);
        System.out.println("Clicked organization '" + title + "'. URL: " + driver.getCurrentUrl());
    }

    // ===== Edit Page Navigation =====

    /**
     * From the detail page, click the edit icon/link to open the edit form.
     */
    public void clickEditOrganization() throws InterruptedException {
        wait.until(ExpectedConditions.urlContains("organizations/detail"));
        wait.until(ExpectedConditions.elementToBeClickable(editIcon));
        elementUtils.safeClick(editIcon);

        // Wait until the edit form is present
        wait.until(ExpectedConditions.urlContains("organizations/edit"));
        wait.until(ExpectedConditions.presenceOfElementLocated(editOrgForm));

        Thread.sleep(500);
        System.out.println("Clicked Edit icon. URL: " + driver.getCurrentUrl());
    }

    public void openActionsDropdown() throws InterruptedException {
        wait.until(ExpectedConditions.urlContains("organizations/detail"));
        wait.until(ExpectedConditions.elementToBeClickable(actionButton));
        elementUtils.scrollToElement(actionButton);
        Thread.sleep(200);
        elementUtils.safeClick(actionButton);
        Thread.sleep(500);
        System.out.println("Opened Actions dropdown on organization detail page");
    }

    public void clickSwitchOrganization() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(switchOrganizationLink));
        elementUtils.safeClick(switchOrganizationLink);
        Thread.sleep(2000);
        System.out.println("Clicked Switch organization action. URL: " + driver.getCurrentUrl());
    }

    public boolean isSwitchOrganizationLinkDisplayed() {
        try {
            return elementUtils.isElementDisplayed(switchOrganizationLink);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * From the detail page, click the delete action.
     * The application shows a browser confirmation alert after this click.
     */
    public void clickDeleteOrganization() throws InterruptedException {
        wait.until(ExpectedConditions.urlContains("organizations/detail"));
        wait.until(ExpectedConditions.elementToBeClickable(deleteOrgButton));
        elementUtils.scrollToElement(deleteOrgButton);
        Thread.sleep(200);
        elementUtils.safeClick(deleteOrgButton);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("Clicked Delete action. Browser alert text: " + alert.getText());
    }

    public boolean isDeleteOrganizationButtonDisplayed() {
        try {
            return elementUtils.isElementDisplayed(deleteOrgButton);
        } catch (Exception e) {
            return false;
        }
    }

    // ===== Fill the Edit Organization form (skip Type, Privileges, Logos) =====

    /**
     * Fill the edit form with new values. Reuses existing enter* methods
     * which use doSendKeysWithClear() — perfect for overwriting existing values.
     * Does NOT change Type, Allowed Privileges, or Logos.
     */
    public void fillEditOrganizationForm(String title, String domain,
            String pagesTitle, String subjectPrefix,
            String email, String orgEmail,
            String address, String phone,
            String smtpHost, String smtpPort,
            String smtpUsername, String smtpPassword) throws InterruptedException {
        // Make sure the edit form is present before we start typing
        wait.until(ExpectedConditions.presenceOfElementLocated(editOrgForm));

        enterTitle(title);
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

    // ===== Edit Form Submit =====

    /**
     * Click the "Edit" submit button on the edit form page.
     * Handles the "Are you sure?" browser confirmation alert.
     * 
     * DEBUG MODE: 5-second waits at each step to observe behavior.
     */
    public void clickEditButton() throws InterruptedException {
        wait.until(ExpectedConditions.presenceOfElementLocated(editOrgForm));

        System.out.println("===== DEBUG: EDIT BUTTON CLICK SEQUENCE =====");
        System.out.println("STEP 1: On edit form page. URL: " + driver.getCurrentUrl());
        Thread.sleep(5000); // OBSERVE: We should be on the edit form with filled data

        // Log what element the selector is matching
        try {
            WebElement matchedButton = driver.findElement(btnEditSubmit);
            System.out.println("STEP 2: btnEditSubmit matched element:");
            System.out.println("  Tag Name : " + matchedButton.getTagName());
            System.out.println("  Text     : " + matchedButton.getText());
            System.out.println("  Class    : " + matchedButton.getAttribute("class"));
            System.out.println("  Type     : " + matchedButton.getAttribute("type"));
            System.out.println("  Value    : " + matchedButton.getAttribute("value"));
            System.out.println("  Location : " + matchedButton.getLocation());
        } catch (Exception e) {
            System.out.println("STEP 2: Could not find btnEditSubmit: " + e.getMessage());
        }

        Thread.sleep(5000); // OBSERVE: Check if the button info above looks like Edit or Delete

        System.out.println("STEP 3: Scrolling to and clicking the button...");
        elementUtils.scrollToElement(btnEditSubmit);
        Thread.sleep(5000); // OBSERVE: Should scroll to the button — is it Edit or Delete?

        elementUtils.safeClick(btnEditSubmit);
        System.out.println("STEP 4: Button clicked. URL: " + driver.getCurrentUrl());
        Thread.sleep(5000); // OBSERVE: Did an alert appear? Is the org still visible?

        // Safety check: if an alert appears, we likely clicked Delete by mistake!
        // The Edit/Save button should NOT trigger an alert. Only Delete does.
        try {
            Thread.sleep(1000);
            Alert alert = driver.switchTo().alert();
            System.out.println("⚠️ STEP 5: UNEXPECTED ALERT: '" + alert.getText() + "'");
            System.out.println("⚠️ This means the WRONG button was clicked! DISMISSING alert to cancel.");
            Thread.sleep(5000); // OBSERVE: Alert appeared — this is the delete confirmation!
            alert.dismiss(); // CANCEL the delete!
            System.out.println("STEP 6: Alert DISMISSED (delete cancelled). URL: " + driver.getCurrentUrl());
            Thread.sleep(5000);
        } catch (Exception e) {
            System.out.println("STEP 5: No alert (good — Edit button was clicked correctly).");
        }

        // Post-submit: success message, OR redirect to detail page, OR redirect to list
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(successMessage),
                ExpectedConditions.urlMatches(".*/admin/organizations/detail/\\d+.*"),
                ExpectedConditions.urlMatches(".*/admin/organizations/?$")));

        System.out.println("STEP 7: Final state. URL: " + driver.getCurrentUrl());
        System.out.println("===== DEBUG: EDIT BUTTON CLICK COMPLETE =====");
        Thread.sleep(5000); // OBSERVE: Final state — check if org still exists
    }

    // ============================================================
    //         LISTING PAGE — SEARCH & TOGGLE METHODS
    // ============================================================

    // ===== Search Methods =====

    /**
     * Check if the search input box is visible on the listing page.
     */
    public boolean isSearchBoxDisplayed() {
        try {
            return elementUtils.isElementDisplayed(searchInput);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Enter text into the search box and press Enter to search.
     */
    public void searchOrganization(String searchText) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        WebElement input = driver.findElement(searchInput);
        input.clear();
        input.sendKeys(searchText);
        input.sendKeys(org.openqa.selenium.Keys.ENTER);
        Thread.sleep(2000); // Wait for results to load
        System.out.println("Searched for: '" + searchText + "'");
    }

    /**
     * Clear the search box and press Enter to restore the full list.
     */
    public void clearSearch() throws InterruptedException {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
            WebElement input = driver.findElement(searchInput);
            input.clear();
            input.sendKeys(org.openqa.selenium.Keys.ENTER);
            Thread.sleep(2000); // Wait for full list to reload
        } catch (Exception e) {
            // If search box is gone (page reloaded), navigate back
            System.out.println("clearSearch: search box not found, refreshing page");
            driver.navigate().refresh();
            Thread.sleep(3000);
        }
        System.out.println("Search cleared — full list should be restored");
    }

    /**
     * Get the number of visible rows in the organizations table.
     */
    public int getVisibleRowCount() {
        try {
            java.util.List<WebElement> rows = driver.findElements(tableRows);
            // If the only row is the "No data" row, return 0
            if (rows.size() == 1) {
                try {
                    driver.findElement(emptyTableMessage);
                    return 0;
                } catch (Exception ignored) {
                    // Not an empty message row — it's a real data row
                }
            }
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Check if the "no results" / empty table message is displayed.
     */
    public boolean isEmptyTableMessageDisplayed() {
        try {
            return elementUtils.isElementDisplayed(emptyTableMessage);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the TITLE/NAME text of the first organization in the table.
     * The table columns are typically: # | ID | Title | Domain | ...
     * We target the Title column (3rd td), NOT the ID cell.
     */
    public String getFirstOrgTitleText() {
        try {
            // Try column 3 first (Title column in most layouts)
            By orgNameCell = By.xpath("//table[@id='users-table']//tbody/tr[1]/td[3]");
            WebElement nameCell = wait.until(ExpectedConditions.visibilityOfElementLocated(orgNameCell));
            String text = nameCell.getText().trim();

            // If column 3 returned a number (might be wrong column), try column 2
            if (text.matches("\\d+")) {
                System.out.println("Column 3 returned '" + text + "' (looks like ID), trying column 2...");
                orgNameCell = By.xpath("//table[@id='users-table']//tbody/tr[1]/td[2]");
                nameCell = driver.findElement(orgNameCell);
                text = nameCell.getText().trim();
            }

            System.out.println("First org name from table: '" + text + "'");
            return text;
        } catch (Exception e) {
            System.out.println("getFirstOrgTitleText failed: " + e.getMessage());
            return "";
        }
    }

    /**
     * Check if a specific org title is visible in the current table view.
     */
    public boolean isOrgVisibleInTable(String title) {
        try {
            By orgRow = By.xpath("//table[@id='users-table']//td[contains(text(),'" + title + "')]");
            return elementUtils.isElementDisplayed(orgRow);
        } catch (Exception e) {
            return false;
        }
    }

    // ===== Toggle Activate/Deactivate Methods =====

    /**
     * Check if toggle status icons are visible in the org table.
     */
    public boolean isToggleIconDisplayed() {
        try {
            return elementUtils.isElementDisplayed(toggleStatusIcon);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the count of toggle icons visible on the page.
     */
    public int getToggleIconCount() {
        try {
            return driver.findElements(toggleStatusIcon).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Click the toggle status icon for the first organization in the list.
     * This triggers the Alertify.js confirmation dialog.
     */
    public void clickFirstToggleIcon() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(firstToggleStatusIcon));
        elementUtils.safeClick(firstToggleStatusIcon);
        Thread.sleep(1000); // Wait for the dialog to appear
        System.out.println("Clicked first toggle icon");
    }

    /**
     * Click the toggle icon for a specific org by its row index (1-based).
     */
    public void clickToggleIconByIndex(int index) throws InterruptedException {
        By toggleByIndex = By.xpath("(//i[contains(@class,'toggle-status-icon')])[" + index + "]");
        wait.until(ExpectedConditions.elementToBeClickable(toggleByIndex));
        elementUtils.safeClick(toggleByIndex);
        Thread.sleep(1000);
        System.out.println("Clicked toggle icon at index: " + index);
    }

    /**
     * Check if the Alertify.js confirmation dialog is displayed.
     */
    public boolean isConfirmDialogDisplayed() {
        try {
            return elementUtils.isElementDisplayed(confirmDialogContainer);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the text/message from the confirmation dialog.
     */
    public String getConfirmDialogText() {
        try {
            return elementUtils.doGetText(confirmDialogMessage);
        } catch (Exception e) {
            System.out.println("getConfirmDialogText failed: " + e.getMessage());
            return "";
        }
    }

    /**
     * Click "Yes" on the confirmation dialog to confirm activate/deactivate.
     */
    public void clickConfirmYes() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
        elementUtils.safeClick(confirmYesButton);
        Thread.sleep(2000); // Wait for status to update
        System.out.println("Clicked 'Yes' on confirmation dialog");
    }

    /**
     * Click "No" on the confirmation dialog to cancel the action.
     */
    public void clickConfirmNo() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(confirmNoButton));
        elementUtils.safeClick(confirmNoButton);
        Thread.sleep(1000); // Wait for dialog to dismiss
        System.out.println("Clicked 'No' on confirmation dialog");
    }

    /**
     * Get the CSS class of the first toggle icon to determine current status.
     * Active orgs typically have a different class/color than inactive ones.
     */
    public String getFirstToggleIconClass() {
        try {
            WebElement icon = wait.until(ExpectedConditions.visibilityOfElementLocated(firstToggleStatusIcon));
            return icon.getAttribute("class");
        } catch (Exception e) {
            System.out.println("getFirstToggleIconClass failed: " + e.getMessage());
            return "";
        }
    }

    /**
     * Get the title/tooltip of the first toggle icon (may indicate active/inactive).
     */
    public String getFirstToggleIconTitle() {
        try {
            WebElement icon = wait.until(ExpectedConditions.visibilityOfElementLocated(firstToggleStatusIcon));
            String title = icon.getAttribute("title");
            if (title == null || title.isEmpty()) {
                // Check parent element for title
                title = icon.findElement(By.xpath("..")).getAttribute("title");
            }
            return title != null ? title : "";
        } catch (Exception e) {
            System.out.println("getFirstToggleIconTitle failed: " + e.getMessage());
            return "";
        }
    }

    /**
     * Wait for ALL Alertify.js dialogs (confirmation + success notification) to close.
     * After clicking Yes/No, a success notification may appear as another ajs-dialog.
     * This method waits until no ajs-dialog elements are visible on the page.
     */
    public void waitForAllDialogsToClose() throws InterruptedException {
        // Wait for dialogs to fully animate and close
        Thread.sleep(1500);
        try {
            // Wait up to 10 seconds for all ajs-dialog/alertify elements to disappear
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOfElementLocated(
                            By.cssSelector("div.ajs-dialog, div.alertify:not(.ajs-hidden)")));
            System.out.println("All dialogs closed");
        } catch (Exception e) {
            // If still visible, try clicking anywhere to dismiss notification
            System.out.println("Dialogs still visible, attempting to dismiss...");
            try {
                // Click the OK button on any remaining notification
                java.util.List<WebElement> okButtons = driver.findElements(By.cssSelector("button.ajs-ok"));
                for (WebElement btn : okButtons) {
                    if (btn.isDisplayed()) {
                        btn.click();
                        Thread.sleep(500);
                    }
                }
            } catch (Exception ex) {
                // ignore
            }
            Thread.sleep(1500);
            System.out.println("Dialog dismiss attempt completed");
        }
    }

    public boolean isBrowserAlertDisplayed() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getBrowserAlertText() {
        try {
            return wait.until(ExpectedConditions.alertIsPresent()).getText();
        } catch (Exception e) {
            System.out.println("getBrowserAlertText failed: " + e.getMessage());
            return "";
        }
    }

    public void acceptBrowserAlert() throws InterruptedException {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.accept();
        Thread.sleep(1000);
        System.out.println("Accepted browser alert: " + alertText);
    }

    public void dismissBrowserAlert() throws InterruptedException {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.dismiss();
        Thread.sleep(1000);
        System.out.println("Dismissed browser alert: " + alertText);
    }

    public void waitForDeleteCompletion() throws InterruptedException {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(successMessage),
                ExpectedConditions.urlMatches(".*/admin/organizations/?$"),
                ExpectedConditions.invisibilityOfElementLocated(deleteOrgButton)));
        Thread.sleep(1000);
        System.out.println("Delete flow completed. URL: " + driver.getCurrentUrl());
    }

    // ===== Detail Page — Value Getters (for post-edit verification) =====

    public String getDetailTitle() {
        try {
            return elementUtils.doGetText(detailTitle);
        } catch (Exception e) {
            System.out.println("getDetailTitle failed: " + e.getMessage());
            return "";
        }
    }

    public String getDetailDomain() {
        try {
            return elementUtils.doGetText(detailDomain);
        } catch (Exception e) {
            System.out.println("getDetailDomain failed: " + e.getMessage());
            return "";
        }
    }

    public String getDetailPagesTitle() {
        try {
            return elementUtils.doGetText(detailPagesTitle);
        } catch (Exception e) {
            System.out.println("getDetailPagesTitle failed: " + e.getMessage());
            return "";
        }
    }

    public String getDetailEmail() {
        try {
            return elementUtils.doGetText(detailEmail);
        } catch (Exception e) {
            System.out.println("getDetailEmail failed: " + e.getMessage());
            return "";
        }
    }

    public String getDetailPhone() {
        try {
            return elementUtils.doGetText(detailPhone);
        } catch (Exception e) {
            System.out.println("getDetailPhone failed: " + e.getMessage());
            return "";
        }
    }

    public String getDetailAddress() {
        try {
            return elementUtils.doGetText(detailAddress);
        } catch (Exception e) {
            System.out.println("getDetailAddress failed: " + e.getMessage());
            return "";
        }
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

    public boolean isOrganizationLevelPageDisplayed() {
        try {
            return elementUtils.isElementDisplayed(organizationLevelHeading)
                    || elementUtils.isElementDisplayed(btnAddLevel)
                    || driver.getCurrentUrl().toLowerCase().contains("organization-hierarchy")
                    || driver.getCurrentUrl().toLowerCase().contains("organization-level");
        } catch (Exception e) {
            return driver.getCurrentUrl().toLowerCase().contains("organization-hierarchy")
                    || driver.getCurrentUrl().toLowerCase().contains("organization-level");
        }
    }

    public boolean isAddFormDisplayed() {
        try {
            return driver.getCurrentUrl().contains("organizations/add") && elementUtils.isElementDisplayed(addOrgForm);
        } catch (Exception e) {
            return driver.getCurrentUrl().contains("organizations/add");
        }
    }

    public boolean isEditFormDisplayed() {
        try {
            return driver.getCurrentUrl().contains("organizations/edit")
                    && elementUtils.isElementDisplayed(editOrgForm);
        } catch (Exception e) {
            return driver.getCurrentUrl().contains("organizations/edit");
        }
    }

    public boolean isDetailPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("organizations/detail");
        } catch (Exception e) {
            return false;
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
