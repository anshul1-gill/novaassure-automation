package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class AdminOrganizationPageAngular {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;
    /**
     * Longer wait for elements on the Admin Angular shell (sidebar, Add
     * Organization button, add-org form wrapper) — this SPA route can take
     * noticeably longer than the default wait to render after navigation.
     */
    private WebDriverWait longWait;

    // ═══════════════════════════════════════════════════════════
    // NAVIGATION
    // ═══════════════════════════════════════════════════════════
    private By sidebarOrgManagement = By.xpath(
            "//span[contains(text(),'Org Management')] | //a[contains(text(),'Org Management')]");
    private By sidebarOrganizations = By.xpath(
            "//a[normalize-space()='Organizations']"
                    + " | //span[normalize-space()='Organizations']"
                    + " | //span[contains(.,'Organizations Revamp')]");

    // ═══════════════════════════════════════════════════════════
    // LISTING PAGE — Search & Controls
    // ═══════════════════════════════════════════════════════════
    private By wrapperListing = By.xpath("//div[contains(@class,'organization-list-wrapper')]");
    private By inputSearch = By.xpath("//input[@placeholder='Search...']");
    private By iconFilter = By.xpath("//i[contains(@class,'pi-filter')]");
    private By btnAddOrganization = By.xpath("//button[.//span[normalize-space()='Add Organization']]");

    // ═══════════════════════════════════════════════════════════
    // LISTING PAGE — Table
    // ═══════════════════════════════════════════════════════════
    private By table = By.xpath("//table[contains(@class,'p-datatable-table')]");
    private By tableHeader = By.xpath("//thead[contains(@class,'p-datatable-thead')]");
    private By tableBody = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]");
    private By allRows = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr");
    private By noResultsRow = By
            .xpath("//tbody[contains(@class,'p-datatable-tbody')]//td[contains(text(),'No results')]");

    private By sortIconFor(String columnLabel) {
        return By.xpath(
                "//th[.//div[normalize-space()='" + columnLabel + "']]//i[contains(@class,'pi-sort')]");
    }

    // ═══════════════════════════════════════════════════════════
    // LISTING PAGE — Row data (by 1-based index)
    // ═══════════════════════════════════════════════════════════
    private By rowByIndex(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]");
    }

    private By orgNameCell(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]/td[3]//span");
    }

    private By orgIdCell(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]/td[1]//span");
    }

    private By domainCell(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]/td[7]//span");
    }

    private By emailCell(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]/td[8]//span");
    }

    private By customerCountCell(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]/td[9]//span");
    }

    private By logoImage(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx + "]//img[@alt='Org Logo']");
    }

    private By orgTypeBadge(int idx) {
        return By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[" + idx
                + "]//span[contains(@class,'exception-status-badge')]");
    }

    // ═══════════════════════════════════════════════════════════
    // LISTING PAGE — Dynamic row locators (by org name)
    // ═══════════════════════════════════════════════════════════
    private By rowByName(String orgName) {
        return By.xpath(
                "//tbody//tr[td[3]//span[normalize-space()='" + orgName + "']]");
    }

    private By powerBtnFor(String orgName) {
        return By.xpath(
                "//tbody//tr[td[3]//span[normalize-space()='" + orgName + "']]/td[4]//button | " +
                        "//tbody//tr[td[3]//span[normalize-space()='" + orgName + "']]/td[4]//p-inputswitch");
    }

    private By switchBtnFor(String orgName) {
        return By.xpath(
                "//tbody//tr[td[3]//span[normalize-space()='" + orgName + "']]/td[5]//button");
    }

    private By powerBtnFirstRow = By.xpath(
            "//tbody[contains(@class,'p-datatable-tbody')]/tr[1]/td[4]//button | " +
                    "//tbody[contains(@class,'p-datatable-tbody')]/tr[1]/td[4]//p-inputswitch");

    // ═══════════════════════════════════════════════════════════
    // CONFIRMATION DIALOG (PrimeNG p-confirm-dialog)
    // ═══════════════════════════════════════════════════════════
    private By confirmDialog = By.xpath("//p-confirmdialog | //div[contains(@class,'p-confirm-dialog')]");
    private By confirmDialogVisible = By.xpath("//p-confirmdialog[not(contains(@style,'display: none'))] | " +
            "//div[contains(@class,'p-confirm-dialog') and not(contains(@style,'display: none'))]");
    private By confirmDialogText = By.xpath("//p-confirmdialog//span[contains(@class,'p-confirm-dialog-message')] | " +
            "//div[contains(@class,'p-confirm-dialog')]//span[contains(@class,'p-confirm-dialog-message')]");
    private By btnConfirmYes = By.xpath("//p-confirmdialog//button[.//span[normalize-space()='Yes']] | " +
            "//div[contains(@class,'p-confirm-dialog')]//button[.//span[normalize-space()='Yes']]");
    private By btnConfirmNo = By.xpath("//p-confirmdialog//button[.//span[normalize-space()='No']] | " +
            "//div[contains(@class,'p-confirm-dialog')]//button[.//span[normalize-space()='No']]");

    // ═══════════════════════════════════════════════════════════
    // TOAST (success / error)
    // ═══════════════════════════════════════════════════════════
    private By toastSuccess = By.xpath("//div[contains(@class,'p-toast-message-success')]");
    private By toastError = By.xpath("//div[contains(@class,'p-toast-message-error')]");

    // ═══════════════════════════════════════════════════════════
    // DETAIL / EDIT PAGE
    // ═══════════════════════════════════════════════════════════
    private By wrapperDetail = By.xpath(
            "//div[contains(@class,'org-detail-wrapper')]"
                    + " | //div[contains(@class,'detail-container')]"
                    + " | //div[contains(@class,'org-detail')]");
    private By btnEdit = By.xpath(
            "//button[contains(@class,'edit') and contains(normalize-space(),'Edit')]"
                    + " | //button[.//span[normalize-space()='Edit']]"
                    + " | //a[.//span[normalize-space()='Edit']]"
                    + " | //i[contains(@class,'pi-pencil')]/ancestor::button[1]"
                    + " | //i[contains(@class,'pi-pen-to-square')]/ancestor::button[1]"
                    + " | //a[contains(@href,'edit')]");
    private By wrapperEdit = By.xpath(
            "//div[contains(@class,'edit-org-wrapper')]"
                    + " | //div[contains(@class,'add-org-wrapper')]");
    private By btnUpdate = By.xpath(
            "//button[@type='submit' and .//span[contains(normalize-space(),'Update')]]"
                    + " | //button[@type='submit' and .//span[contains(normalize-space(),'Save')]]"
                    + " | //button[.//span[normalize-space()='Update']]"
                    + " | //button[.//span[normalize-space()='Save']]");

    // ═══════════════════════════════════════════════════════════
    // ADD ORGANIZATION PAGE
    // ═══════════════════════════════════════════════════════════
    private By wrapperAdd = By.xpath("//div[contains(@class,'add-org-wrapper')]");
    private By headingOrgDetails = By.xpath("//h3[text()='Organization Details']");
    private By headingLogoUploads = By.xpath("//h3[text()='Logo Uploads']");
    private By formAddOrg = By.xpath("//form[contains(@class,'add-org-form')]");

    // Radio buttons
    private By radioTypeDefault = By.xpath("//input[@id='type_Default']");
    private By radioTypeChirpstack = By.xpath("//input[@id='type_Chirpstack']");
    private By radioHierarchyFlat = By.xpath("//input[@id='hierarchyType_FLAT']");
    private By radioHierarchyMultiLevel = By.xpath("//input[@id='hierarchyType_MULTI_LEVEL']");
    private By radioSmtpTlsEnable = By.xpath("//input[@id='smtpStartTlsEnable_true']");
    private By radioSmtpTlsDisable = By.xpath("//input[@id='smtpStartTlsEnable_false']");

    // Text inputs — by placeholder
    private By inputTitle = By.xpath("//input[@placeholder='Enter title']");
    private By inputDomain = By.xpath("//input[@placeholder='Enter domain']");
    private By inputPagesTitle = By.xpath("//input[@placeholder='Enter pages title']");
    private By inputSubjectPrefix = By.xpath("//input[@placeholder='Enter subject prefix']");
    private By inputEmail = By.xpath("//input[@placeholder='Enter email']");
    private By inputOrgEmail = By.xpath("//input[@placeholder='Enter organization email']");
    private By inputAddress = By.xpath("//input[@placeholder='Enter address']");
    private By inputPhone = By.xpath("//input[@placeholder='Enter phone number']");
    private By inputGoogleApiKey = By.xpath("//input[@placeholder='Enter Google API key']");
    private By inputHereApiKey = By.xpath("//input[@placeholder='Enter HERE API key']");
    private By inputSmtpHost = By.xpath("//input[@placeholder='e.g. smtp.gmail.com']");
    private By inputSmtpPort = By.xpath("//input[@placeholder='e.g. 587']");
    private By inputSmtpUsername = By.xpath("//input[@placeholder='Enter SMTP username']");
    private By inputSmtpPassword = By.xpath("//input[@id='smtpPassword-pw-input']");

    // Buttons
    private By btnCancel = By.xpath("//button[.//span[normalize-space()='Cancel']]");
    private By btnAdd = By.xpath("//button[normalize-space()='Add']");

    // Multi-selects
    private By multiSelectPrivileges = By.xpath("//p-multiselect[@id='privilegeIds']");
    private By multiSelectFilterGroups = By.xpath("//p-multiselect[@id='filterGroupIds']");

    // Logo file inputs
    private By fileLoginLogo = By.xpath("//input[@id='file-loginLogo']");
    private By fileDashboardLogo = By.xpath("//input[@id='file-dashboardLogo']");
    private By fileSmallDashboardLogo = By.xpath("//input[@id='file-smallDashboardLogo']");
    private By fileIconLogo = By.xpath("//input[@id='file-iconLogo']");

    // ══════════════════════════════════════════════════════════════
    // CONSTRUCTOR & HELPERS
    // ══════════════════════════════════════════════════════════════

    public AdminOrganizationPageAngular(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.LONG_WAIT));
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try {
            el.click();
        } catch (Exception e) {
            jsClick(el);
        }
    }

    private void log(String msg) {
        System.out.println("[OrgPageAngular] " + msg);
    }

    /**
     * Clicks an Angular/PrimeNG radio button whose <input> is visually hidden.
     * Angular radios render the <input type="radio"> with opacity:0 or
     * position:absolute. The visible clickable element is the associated
     * <label for="...">. This method waits for presence (not visibility),
     * clicks the label via JS first, and falls back to JS click on the input.
     */
    private void clickRadioButton(By inputLocator) {
        WebElement input = wait.until(
                ExpectedConditions.presenceOfElementLocated(inputLocator));
        String inputId = input.getAttribute("id");

        if (inputId != null && !inputId.isEmpty()) {
            try {
                By labelLocator = By.cssSelector("label[for='" + inputId + "']");
                WebElement label = driver.findElement(labelLocator);
                jsClick(label);
                log("Clicked radio via label: " + inputId);
                return;
            } catch (Exception labelNotFound) {
                // no label — fall through to JS click on input
            }
        }
        jsClick(input);
        log("Clicked radio via JS on input: " + inputId);
    }

    /**
     * Waits for Angular spinners/block-ui overlays to disappear, then
     * a brief pause for change-detection to settle.
     */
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

    /** Scrolls an element into the centre of the viewport. */
    private void scrollIntoView(By locator) {
        try {
            WebElement el = driver.findElement(locator);
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        } catch (Exception ignored) {
        }
    }

    /**
     * Opens a PrimeNG p-multiselect and selects every available option so the
     * field is filled with valid, non-empty data. Tries the panel's
     * "Select All" checkbox first, and falls back to clicking each item
     * individually if no such control exists. Closes the panel afterwards.
     * Silently no-ops (with a log line) if the control isn't present/required.
     */
    private void selectAllFromMultiSelect(By multiSelectLocator, String label) {
        try {
            WebElement multiSelect = wait.until(ExpectedConditions.visibilityOfElementLocated(multiSelectLocator));
            scrollIntoView(multiSelectLocator);
            jsClick(multiSelect);
            Thread.sleep(Constants.Waits.BRIEF);

            By panel = By.xpath("//div[contains(@class,'p-multiselect-panel')]");
            wait.until(ExpectedConditions.visibilityOfElementLocated(panel));

            try {
                By selectAllBox = By.xpath(
                        "//div[contains(@class,'p-multiselect-panel')]//div[contains(@class,'p-multiselect-header')]//div[contains(@class,'p-checkbox-box')]");
                WebElement selectAll = driver.findElement(selectAllBox);
                jsClick(selectAll);
            } catch (Exception e) {
                List<WebElement> items = driver.findElements(By.xpath(
                        "//div[contains(@class,'p-multiselect-panel')]//li[contains(@class,'p-multiselect-item')]"));
                for (WebElement item : items) {
                    jsClick(item);
                }
            }
            Thread.sleep(Constants.Waits.BRIEF);

            // Close the panel so it doesn't obscure subsequent fields/buttons.
            ((JavascriptExecutor) driver).executeScript("document.body.click();");
            Thread.sleep(Constants.Waits.BRIEF);
            log("Selected all options in multiselect: " + label);
        } catch (Exception e) {
            log("Skipped multiselect '" + label + "' (not present or not required): " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════
    // NAVIGATION
    // ══════════════════════════════════════════════════════════════

    public void navigateToOrganizations() throws InterruptedException {
        // Expand "Org Management" in sidebar if present (some Angular
        // shells group Organizations under a collapsible parent).
        try {
            WebElement mgmt = longWait.until(
                    ExpectedConditions.visibilityOfElementLocated(sidebarOrgManagement));
            jsClick(mgmt);
            Thread.sleep(Constants.Waits.BRIEF);
        } catch (Exception ignored) {
            // Parent not needed / already expanded — continue
        }

        // Click the "Organizations" link (the old "Organizations Revamp" link
        // was promoted/renamed — the Angular revamp is now the primary module).
        longWait.until(ExpectedConditions.visibilityOfElementLocated(sidebarOrganizations));
        safeClick(sidebarOrganizations);

        // Wait for the Angular listing page to render (not just a fixed sleep)
        try {
            longWait.until(ExpectedConditions.visibilityOfElementLocated(wrapperListing));
        } catch (Exception e) {
            Thread.sleep(Constants.Waits.STANDARD);
        }
        waitForAngularRender();
        log("Navigated to Organizations. URL: " + driver.getCurrentUrl());
    }

    public void navigateToOrganizationsDirectly() throws InterruptedException {
        String baseUrl = driver.getCurrentUrl().replaceAll("(/admin/).*", "$1");
        driver.get(baseUrl + "organizations");
        Thread.sleep(Constants.Waits.STANDARD);
        log("Navigated directly to Organizations.");
    }

    // ══════════════════════════════════════════════════════════════
    // LISTING PAGE — Search
    // ══════════════════════════════════════════════════════════════

    public boolean isSearchBoxDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(inputSearch)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void searchOrganization(String text) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputSearch));
        elementUtils.doSendKeysWithClear(inputSearch, text);
        Thread.sleep(Constants.Waits.STANDARD);
        log("Searched for: '" + text + "'");
    }

    public void clearSearch() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputSearch));

        try {
            // Use the clear icon if present, as requested
            WebElement clearIcon = driver
                    .findElement(By.xpath("//i[contains(@class,'pi-times') and contains(@class,'cursor-pointer')]"));
            if (clearIcon.isDisplayed()) {
                clearIcon.click();
            } else {
                elementUtils.doSendKeysWithClear(inputSearch, "");
            }
        } catch (Exception e) {
            // Fallback to traditional clear if icon is missing
            elementUtils.doSendKeysWithClear(inputSearch, "");
        }

        Thread.sleep(Constants.Waits.STANDARD);

        // Wait until table has fully loaded its normal columns (an empty row has 1
        // column, data row has many)
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[1]/td[3]")));
        } catch (Exception ignored) {
        }

        log("Cleared search.");
    }

    // ══════════════════════════════════════════════════════════════
    // LISTING PAGE — Table
    // ══════════════════════════════════════════════════════════════

    public int getVisibleRowCount() {
        try {
            List<WebElement> rows = driver.findElements(allRows);
            if (rows.size() == 1) {
                WebElement row = rows.get(0);
                List<WebElement> tds = row.findElements(By.tagName("td"));

                // If there's only 1 row and it only has 1 or 0 columns, it is definitively an
                // empty message row.
                if (tds.size() <= 1) {
                    return 0;
                }
            }
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public String getFirstOrgTitleText() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(orgNameCell(1)));
        return driver.findElement(orgNameCell(1)).getText().trim();
    }

    public boolean isOrgVisibleInTable(String orgName) {
        try {
            return driver.findElement(rowByName(orgName)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickOrganizationByTitle(String orgName) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowByName(orgName)));
        safeClick(rowByName(orgName));
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked organization: " + orgName);
    }

    public void clickFirstOrganization() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowByIndex(1)));
        safeClick(rowByIndex(1));
        // Wait for detail page / side-panel / URL change — the Angular SPA
        // may navigate to a detail route, open an inline panel, or show
        // action buttons.
        try {
            longWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(wrapperDetail),
                    ExpectedConditions.visibilityOfElementLocated(btnEdit),
                    ExpectedConditions.urlContains("detail"),
                    ExpectedConditions.urlContains("edit")));
        } catch (Exception ignored) {
        }
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked first organization row.");
    }

    // ══════════════════════════════════════════════════════════════
    // LISTING PAGE — Toggle (Power)
    // ══════════════════════════════════════════════════════════════

    public boolean isToggleIconDisplayed() {
        try {
            return driver.findElement(powerBtnFirstRow).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public int getToggleIconCount() {
        return driver.findElements(By.xpath(
                "//tbody[contains(@class,'p-datatable-tbody')]//td[4]//button | " +
                        "//tbody[contains(@class,'p-datatable-tbody')]//td[4]//p-inputswitch"))
                .size();
    }

    public String getFirstToggleIconClass() {
        WebElement toggle = wait.until(ExpectedConditions.presenceOfElementLocated(powerBtnFirstRow));
        String tagName = toggle.getTagName().toLowerCase();

        // Handle p-inputswitch wrapper or the slider itself
        if (tagName.equals("p-inputswitch") || toggle.getAttribute("class").contains("p-inputswitch")) {
            try {
                // If we grabbed the wrapper, try to get the inner div's class for the actual
                // state
                return toggle.findElement(By.xpath(".//div")).getAttribute("class");
            } catch (Exception e) {
                return toggle.getAttribute("class");
            }
        }

        // For standard icons, their state is represented entirely by their own class
        // string
        return toggle.getAttribute("class");
    }

    public void clickFirstToggleIcon() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(powerBtnFirstRow));
        safeClick(powerBtnFirstRow);
        Thread.sleep(Constants.Waits.MEDIUM);
        log("Clicked first toggle (power) icon.");
    }

    /**
     * Explicitly waits for the backend API response and Angular table refresh
     * by polling for the status class to differ from its previous state.
     */
    public String waitForToggleStatusToChange(String oldClass) {
        try {
            return wait.until((org.openqa.selenium.WebDriver d) -> {
                String currentClass = getFirstToggleIconClass();
                if (!currentClass.equals(oldClass)) {
                    return currentClass;
                }
                return null;
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            log("Timeout waiting for toggle status to change from: " + oldClass);
            return getFirstToggleIconClass(); // Fallback to returning current state
        }
    }

    // ══════════════════════════════════════════════════════════════
    // CONFIRMATION DIALOG
    // ══════════════════════════════════════════════════════════════

    public boolean isConfirmDialogDisplayed() {
        try {
            return driver.findElement(confirmDialogVisible).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getConfirmDialogText() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmDialogText));
        return driver.findElement(confirmDialogText).getText().trim();
    }

    public void clickConfirmYes() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnConfirmYes));
        safeClick(btnConfirmYes);
        Thread.sleep(Constants.Waits.MEDIUM);
        log("Clicked Yes on confirmation dialog.");
    }

    public void clickConfirmNo() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnConfirmNo));
        safeClick(btnConfirmNo);
        Thread.sleep(Constants.Waits.MEDIUM);
        log("Clicked No on confirmation dialog.");
    }

    public void waitForAllDialogsToClose() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmDialog));
        } catch (Exception ignored) {
        }
    }

    // ══════════════════════════════════════════════════════════════
    // ADD PAGE — Navigation & Checks
    // ══════════════════════════════════════════════════════════════

    public void clickAddOrganization() throws InterruptedException {
        longWait.until(ExpectedConditions.elementToBeClickable(btnAddOrganization));
        safeClick(btnAddOrganization);
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked Add Organization.");
    }

    public boolean isAddFormDisplayed() {
        try {
            return driver.findElement(wrapperAdd).isDisplayed();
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

    public boolean isFormInvalid() {
        try {
            return driver.findElement(formAddOrg).getAttribute("class").contains("ng-invalid");
        } catch (Exception e) {
            return false;
        }
    }

    public int getInvalidFieldsCount() {
        return driver.findElements(By.xpath("//*[contains(@class, 'ng-invalid') and not(self::form)]")).size();
    }

    public String getErrorMessageText() {
        try {
            return driver.findElement(toastError).getText();
        } catch (Exception e) {
            return "No error text found in toast";
        }
    }

    public void dumpInvalidFields() {
        List<WebElement> invalidFields = driver.findElements(By.xpath("//*[contains(@class, 'ng-invalid') and not(self::form)]"));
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

    // ══════════════════════════════════════════════════════════════
    // ADD PAGE — Fill form
    // ══════════════════════════════════════════════════════════════

    public void fillOrganizationForm(
            String orgType, String title, String domain, String pagesTitle,
            String subjectPrefix, String email, String orgEmail,
            String address, String phone,
            String smtpHost, String smtpPort,
            String smtpUsername, String smtpPassword) throws InterruptedException {

        // The add-org form (separate lazy-loaded Angular route) can take
        // longer than the default wait to render, especially right after
        // navigating to Organizations — use the longer wait to avoid
        // flaky timeouts here.
        longWait.until(ExpectedConditions.visibilityOfElementLocated(wrapperAdd));

        if ("Chirpstack".equalsIgnoreCase(orgType)) {
            clickRadioButton(radioTypeChirpstack);
        } else {
            clickRadioButton(radioTypeDefault);
        }
        Thread.sleep(Constants.Waits.BRIEF);

        // Hierarchy type is Flat by default; we can override it later using setHierarchyType
        clickRadioButton(radioHierarchyFlat);
        Thread.sleep(Constants.Waits.BRIEF);

        elementUtils.doSendKeysWithClear(inputTitle, title);
        elementUtils.doSendKeysWithClear(inputDomain, domain);
        elementUtils.doSendKeysWithClear(inputPagesTitle, pagesTitle);
        elementUtils.doSendKeysWithClear(inputSubjectPrefix, subjectPrefix);
        elementUtils.doSendKeysWithClear(inputEmail, email);
        elementUtils.doSendKeysWithClear(inputOrgEmail, orgEmail);
        elementUtils.doSendKeysWithClear(inputAddress, address);
        elementUtils.doSendKeysWithClear(inputPhone, phone);

        elementUtils.doSendKeysWithClear(inputSmtpHost, smtpHost);
        elementUtils.doSendKeysWithClear(inputSmtpPort, smtpPort);
        elementUtils.doSendKeysWithClear(inputSmtpUsername, smtpUsername);
        elementUtils.doSendKeysWithClear(inputSmtpPassword, smtpPassword);

        clickRadioButton(radioSmtpTlsEnable);

        // Fill remaining valid-data fields so the org is created with a fully
        // complete form (privileges / filter groups are multi-selects that were
        // previously left untouched).
        selectAllFromMultiSelect(multiSelectPrivileges, "Privileges");
        selectAllFromMultiSelect(multiSelectFilterGroups, "Filter Groups");

        log("Organization form filled for: " + title);
    }

    public void setHierarchyType(String hierarchyType) {
        if ("MULTI_LEVEL".equalsIgnoreCase(hierarchyType) || "Multi-Level Hierarchy".equalsIgnoreCase(hierarchyType)) {
            clickRadioButton(radioHierarchyMultiLevel);
        } else {
            clickRadioButton(radioHierarchyFlat);
        }
    }

    public void fillApiKeys(String googleApiKey, String hereApiKey) {
        elementUtils.doSendKeysWithClear(inputGoogleApiKey, googleApiKey);
        elementUtils.doSendKeysWithClear(inputHereApiKey, hereApiKey);
    }

    // ══════════════════════════════════════════════════════════════
    // ADD PAGE — Logo uploads
    // ══════════════════════════════════════════════════════════════

    public void uploadLoginLogo(String absolutePath) {
        driver.findElement(fileLoginLogo).sendKeys(absolutePath);
        log("Uploaded login logo.");
    }

    public void uploadDashboardLogo(String absolutePath) {
        driver.findElement(fileDashboardLogo).sendKeys(absolutePath);
        log("Uploaded dashboard logo.");
    }

    public void uploadSmallDashboardLogo(String absolutePath) {
        driver.findElement(fileSmallDashboardLogo).sendKeys(absolutePath);
        log("Uploaded small dashboard logo.");
    }

    public void uploadIconLogo(String absolutePath) {
        driver.findElement(fileIconLogo).sendKeys(absolutePath);
        log("Uploaded icon logo.");
    }

    // ══════════════════════════════════════════════════════════════
    // ADD PAGE — Submit
    // ══════════════════════════════════════════════════════════════

    public void clickAddButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAdd));
        safeClick(btnAdd);
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked Add button.");
    }

    // ══════════════════════════════════════════════════════════════
    // DETAIL PAGE
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns true if the current URL looks like an organization detail page.
     */
    public boolean isDetailPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("organizations/detail")
                    || driver.findElement(wrapperDetail).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ══════════════════════════════════════════════════════════════
    // EDIT PAGE — Navigation
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks the Edit button/icon on the organization detail page to open the
     * edit form.  Waits for one of several possible edit-form indicators:
     * a dedicated edit wrapper, the add-org-wrapper (reused for edit), or a
     * URL change.
     */
    public void clickEditOrganization() throws InterruptedException {
        // First try to find a row-level edit button if we are on the list
        try {
            By rowEditBtn = By.xpath("//button[.//i[contains(@class,'pi-pencil')]]");
            if (driver.findElements(rowEditBtn).size() > 0) {
                safeClick(rowEditBtn);
                log("Clicked Edit icon in table row.");
                Thread.sleep(Constants.Waits.STANDARD);
                return;
            }
        } catch (Exception e) {}

        longWait.until(ExpectedConditions.elementToBeClickable(btnEdit));
        scrollIntoView(btnEdit);
        safeClick(btnEdit);
        // Wait for the edit form to appear (either a dedicated wrapper or the
        // same add-org wrapper reused for editing, or a URL change).
        try {
            longWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(wrapperEdit),
                    ExpectedConditions.urlContains("edit"),
                    ExpectedConditions.visibilityOfElementLocated(btnUpdate)));
        } catch (Exception ignored) {
        }
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked Edit Organization. URL: " + driver.getCurrentUrl());
    }

    /**
     * Returns true if the edit form is displayed (by wrapper or URL).
     */
    public boolean isEditFormDisplayed() {
        try {
            return driver.findElement(wrapperEdit).isDisplayed()
                    || driver.getCurrentUrl().contains("edit")
                    || driver.findElement(btnUpdate).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ══════════════════════════════════════════════════════════════
    // EDIT PAGE — Fill & Submit
    // ══════════════════════════════════════════════════════════════

    /**
     * Fills the edit organization form with new values.  Reuses the same
     * input locators as the Add form (the Angular SPA typically uses the
     * same component for both create and update).
     */
    public void fillEditOrganizationForm(
            String title, String domain, String pagesTitle,
            String subjectPrefix, String email, String orgEmail,
            String address, String phone,
            String smtpHost, String smtpPort,
            String smtpUsername, String smtpPassword) throws InterruptedException {

        longWait.until(ExpectedConditions.visibilityOfElementLocated(wrapperEdit));

        // Clear and re-type every field; the edit form is pre-populated.
        elementUtils.doSendKeysWithClear(inputTitle, title);
        elementUtils.doSendKeysWithClear(inputDomain, domain);
        elementUtils.doSendKeysWithClear(inputPagesTitle, pagesTitle);
        elementUtils.doSendKeysWithClear(inputSubjectPrefix, subjectPrefix);
        elementUtils.doSendKeysWithClear(inputEmail, email);
        elementUtils.doSendKeysWithClear(inputOrgEmail, orgEmail);
        elementUtils.doSendKeysWithClear(inputAddress, address);
        elementUtils.doSendKeysWithClear(inputPhone, phone);
        elementUtils.doSendKeysWithClear(inputSmtpHost, smtpHost);
        elementUtils.doSendKeysWithClear(inputSmtpPort, smtpPort);
        elementUtils.doSendKeysWithClear(inputSmtpUsername, smtpUsername);
        elementUtils.doSendKeysWithClear(inputSmtpPassword, smtpPassword);

        log("Edit form filled with new values for: " + title);
    }

    /**
     * Clicks the Update/Save button on the edit form to submit changes.
     */
    public void clickUpdateButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnUpdate));
        scrollIntoView(btnUpdate);
        safeClick(btnUpdate);
        Thread.sleep(Constants.Waits.STANDARD);
        log("Clicked Update button.");
    }
}
