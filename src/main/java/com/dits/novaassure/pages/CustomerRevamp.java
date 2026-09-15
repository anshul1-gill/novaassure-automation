package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class CustomerRevamp {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ===== Sidebar Navigation =====
    private By lnkCustomersRevamping = By.xpath(
            "//span[normalize-space()='Customer Revamp' or normalize-space()='Customers']");

    // ===== Customers List Page =====
    private By btnAddCustomer = By
            .xpath("//span[contains(@class, 'p-button-label') and text()='Customer']/parent::button");
    private By firstCustomerRow = By.xpath("(//tr[contains(@class,'p-selectable-row')])[1]");
    private By inputSearchCustomers = By.xpath("//input[contains(@placeholder,'Search customers')]");
    private By btnExport = By.xpath(
            "//button[normalize-space()='Export' or .//span[normalize-space()='Export']]"
                    + " | //a[normalize-space()='Export' or .//span[normalize-space()='Export']]");
    private By btnActionsListing = By.xpath(
            "//button[normalize-space()='Actions' or .//span[normalize-space()='Actions']]"
                    + " | //a[normalize-space()='Actions' or .//span[normalize-space()='Actions']]");
    private By menuAssignCustomerProfile = By.xpath(
            "//a[contains(@class,'p-menuitem-link') and .//span[contains(@class,'p-menuitem-text') and normalize-space()='Assign Customer Profile']]");
    private By menuBulkActions = By.xpath(
            "//a[contains(@class,'p-menuitem-link') and .//span[contains(@class,'p-menuitem-text') and normalize-space()='Bulk Actions']]");
    private By menuBulkUpdateStatus = By.xpath(
            "//a[contains(@class,'p-menuitem-link') and .//span[contains(@class,'p-menuitem-text') and normalize-space()='Update Status']]");
    private By statusUpdateDialog = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and normalize-space()='Update Customer Status']"
                    + " or .//span[contains(@class,'p-dialog-title') and normalize-space()='Update Status for Selected Customers']"
                    + " or .//input[@placeholder='Choose status'])]");
    private By statusUpdateDialogDropdown = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and normalize-space()='Update Customer Status']"
                    + " or .//span[contains(@class,'p-dialog-title') and normalize-space()='Update Status for Selected Customers']"
                    + " or .//input[@placeholder='Choose status'])]"
                    + "//div[contains(@class,'p-dropdown') and ("
                    + ".//input[@placeholder='Choose status']"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Choose status']"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Active']"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Inactive']"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Suspended'])]");
    private By statusUpdateDialogCancelButton = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and normalize-space()='Update Customer Status']"
                    + " or .//span[contains(@class,'p-dialog-title') and normalize-space()='Update Status for Selected Customers']"
                    + " or .//input[@placeholder='Choose status'])]"
                    + "//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']]");
    private By statusUpdateDialogUpdateButton = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and normalize-space()='Update Customer Status']"
                    + " or .//span[contains(@class,'p-dialog-title') and normalize-space()='Update Status for Selected Customers']"
                    + " or .//input[@placeholder='Choose status'])]"
                    + "//button[normalize-space()='Update' or .//span[normalize-space()='Update']]");
    private By assignCustomerProfileDialog = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and contains(normalize-space(),'Assign Customer Profile')]"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Choose customer profile']"
                    + " or .//input[@placeholder='Choose customer profile'])]");
    private By assignCustomerProfileDropdown = By.xpath(
            "//div[contains(@class,'p-dialog')]//div[contains(@class,'p-dropdown') and ("
                    + ".//span[contains(@class,'p-dropdown-label') and normalize-space()='Choose customer profile']"
                    + " or .//input[@placeholder='Choose customer profile'])]");
    private By assignCustomerProfileAssignButton = By.xpath(
            "//div[contains(@class,'p-dialog') and ("
                    + ".//span[contains(@class,'p-dialog-title') and contains(normalize-space(),'Assign Customer Profile')]"
                    + " or .//span[contains(@class,'p-dropdown-label') and normalize-space()='Choose customer profile']"
                    + " or .//input[@placeholder='Choose customer profile'])]"
                    + "//button[normalize-space()='Assign' or .//span[normalize-space()='Assign']]");
    private By activeDialogCancelButton = By.xpath(
            "(//div[contains(@class,'p-dialog') and not(contains(@style,'display: none'))]"
                    + "//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']])[last()]");

    // ===== Add Customer Form =====
    private By inputName = By.xpath("//input[@placeholder='Enter Name']");
    private By dropdownType = By.xpath("//label[contains(text(),'Type')]/following-sibling::p-dropdown");
    private By dropdownProfile = By.xpath("//label[contains(text(),'Customer Profile')]/following-sibling::p-dropdown");
    private By dropdownStatus = By.xpath("//label[contains(text(),'Status')]/following-sibling::p-dropdown");
    private By dropdownTrial = By.xpath("//label[contains(text(),'Trial')]/following-sibling::p-dropdown");

    private By inputHeaderImage = By.xpath("//p-fileupload//input[@type='file']");

    private By inputLatitude = By.xpath("(//p-inputnumber[@formcontrolname='value']//input)[1]");
    private By inputLongitude = By.xpath("(//p-inputnumber[@formcontrolname='value']//input)[2]");
    private By inputZoom = By.xpath("(//p-inputnumber[@formcontrolname='value']//input)[3]");

    private By dropdownLocale = By.xpath("//label[contains(text(),'Locale')]/following-sibling::p-dropdown");
    private By dropdownMetric = By.xpath("//label[contains(text(),'Metric')]/following-sibling::p-dropdown");
    private By dropdownTimezone = By.xpath("//label[contains(text(),'Timezone')]/following-sibling::p-dropdown");
    private By dropdownTimeFormat = By.xpath("//label[contains(text(),'Time Format')]/following-sibling::p-dropdown");
    private By dropdownMapType = By.xpath("//label[contains(text(),'Map Type')]/following-sibling::p-dropdown");
    private By dropdownAssetType = By
            .xpath("//label[contains(text(),'Default Asset Type')]/following-sibling::p-dropdown");
    private By dropdownAssetTypePlaceholder = By
            .xpath("//span[contains(@class,'p-dropdown-label') and normalize-space()='Select Default Asset Type']");

    private By dropdownRetention = By.xpath("//label[contains(text(),'Retention')]/following-sibling::p-dropdown");
    private By inputGraceSpeed = By
            .xpath("//label[contains(text(),'Grace Speed')]/following-sibling::p-inputnumber//input");
    private By inputMapRefresh = By
            .xpath("//label[contains(text(),'Map Refresh')]/following-sibling::p-inputnumber//input");

    private By multiSelectSettings = By
            .xpath("//label[contains(text(),'Customer Settings')]/following-sibling::p-multiselect");
    private By inputCustomerSettingsFilter = By.xpath("//input[contains(@class,'p-multiselect-filter')]");
    private By activeMultiSelectPanel = By.xpath(
            "//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]");
    private By activeMultiSelectListBox = By.xpath(
            "//ul[@role='listbox' and @aria-multiselectable='true' and contains(@class,'p-multiselect-items')]");

    private By btnAdd = By.xpath("//button[span[text()='Add']]");
    private By btnCancel = By.xpath("//button[span[text()='Cancel']]");
    private By btnEditCustomer = By.xpath(
            "//a[contains(@href,'customer') and contains(@href,'edit')]"
                    + " | //a[@title='Edit']"
                    + " | //button[@title='Edit']"
                    + " | //span[normalize-space()='Edit']/ancestor::button[1]"
                    + " | //span[normalize-space()='Edit']/ancestor::a[1]"
                    + " | //i[contains(@class,'pi-pencil')]/ancestor::button[1]"
                    + " | //i[contains(@class,'pi-pencil')]/ancestor::a[1]");
    private By btnDeleteCustomer = By.xpath(
            "//a[contains(@href,'customer') and contains(@href,'delete')]"
                    + " | //a[@title='Delete']"
                    + " | //button[@title='Delete']"
                    + " | //button[normalize-space()='Delete']"
                    + " | //span[normalize-space()='Delete']/ancestor::button[1]"
                    + " | //span[normalize-space()='Delete']/ancestor::a[1]"
                    + " | //i[contains(@class,'pi-trash')]/ancestor::button[1]"
                    + " | //i[contains(@class,'pi-trash')]/ancestor::a[1]");
    private By btnUpdateCustomer = By.xpath(
            "//button[span[normalize-space()='Update']]"
                    + " | //button[normalize-space()='Update']"
                    + " | //button[span[normalize-space()='Save']]"
                    + " | //button[normalize-space()='Save']"
                    + " | //button[@type='submit' and (normalize-space()='Update' or normalize-space()='Save')]");
    private By confirmDialogContainer = By.xpath(
            "//div[contains(@class,'p-dialog') and .//span[contains(@class,'p-dialog-title') and normalize-space()='Confirmation']]"
                    + " | //div[contains(@class,'ajs-dialog')]"
                    + " | //div[contains(@class,'alertify')]");
    private By confirmDialogMessage = By.xpath(
            "//div[contains(@class,'p-dialog') and .//span[contains(@class,'p-dialog-title') and normalize-space()='Confirmation']]"
                    + "//div[contains(@class,'p-dialog-content')]"
                    + " | //div[contains(@class,'ajs-body')]//div[contains(@class,'ajs-content')]"
                    + " | //div[contains(@class,'ajs-message')]");
    private By confirmYesButton = By.xpath(
            "//div[contains(@class,'p-dialog') and .//span[contains(@class,'p-dialog-title') and normalize-space()='Confirmation']]"
                    + "//button[normalize-space()='Yes' or .//span[normalize-space()='Yes']]"
                    + " | //button[contains(@class,'ajs-ok')]");
    private By confirmNoButton = By.xpath(
            "//div[contains(@class,'p-dialog') and .//span[contains(@class,'p-dialog-title') and normalize-space()='Confirmation']]"
                    + "//button[normalize-space()='No' or .//span[normalize-space()='No']]"
                    + " | //button[contains(@class,'ajs-cancel')]");
    private By successMessage = By.cssSelector("ul.messagelist li.success, .alert-success, .success");

    public CustomerRevamp(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    // ===== Navigation Methods =====

    public void navigateToCustomersRevamp() throws InterruptedException {
        elementUtils.safeClick(lnkCustomersRevamping);
        if (!waitForCustomerListPage()) {
            driver.navigate().to(resolveCustomerListUrl());
            waitForCustomerListPageOrThrow();
        }
        Thread.sleep(1000);
        System.out.println("Navigated to Customers Revamping. URL: " + driver.getCurrentUrl());
    }

    public void searchCustomer(String customerName) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputSearchCustomers));
        WebElement searchInput = driver.findElement(inputSearchCustomers);
        searchInput.click();
        searchInput.clear();
        searchInput.sendKeys(customerName);
        Thread.sleep(1200);
        wait.until(ExpectedConditions.visibilityOfElementLocated(getCustomerRowByName(customerName)));
        System.out.println("Searched customer: '" + customerName + "'");
    }

    public void clickAddCustomer() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnAddCustomer));
        elementUtils.safeClick(btnAddCustomer);
        Thread.sleep(1000);
        System.out.println("Clicked Add Customer button");
    }

    public boolean isExportButtonDisplayed() {
        try {
            return elementUtils.isElementDisplayed(btnExport);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickExportButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnExport));
        elementUtils.safeClick(btnExport);
        Thread.sleep(1500);
        System.out.println("Clicked Export button. URL: " + driver.getCurrentUrl());
    }

    public boolean isActionsButtonDisplayed() {
        try {
            return elementUtils.isElementDisplayed(btnActionsListing);
        } catch (Exception e) {
            return false;
        }
    }

    public void openListingActionsDropdown() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnActionsListing));
        elementUtils.safeClick(btnActionsListing);
        Thread.sleep(700);
        System.out.println("Opened Actions dropdown on customer listing page");
    }

    public void openCustomerByName(String customerName) throws InterruptedException {
        By customerByName = By.xpath(
                "//td[normalize-space()=" + escapeXpathValue(customerName) + "]"
                        + " | //a[normalize-space()=" + escapeXpathValue(customerName) + "]"
                        + " | //span[normalize-space()=" + escapeXpathValue(customerName) + "]"
                        + " | //div[normalize-space()=" + escapeXpathValue(customerName) + "]");

        wait.until(ExpectedConditions.elementToBeClickable(customerByName));
        elementUtils.safeClick(customerByName);
        Thread.sleep(1500);
        System.out.println("Opened customer detail for: " + customerName + ". URL: " + driver.getCurrentUrl());
    }

    public String getTopCustomerName() {
        WebElement firstCustomer = wait.until(ExpectedConditions.visibilityOfElementLocated(firstCustomerRow));
        String customerName = extractCustomerNameFromRow(firstCustomer);
        if (customerName.isEmpty()) {
            throw new IllegalStateException("Top customer name is empty on Customer Revamp list");
        }
        System.out.println("Top customer in list: " + customerName);
        return customerName;
    }

    public void openTopCustomer() throws InterruptedException {
        WebElement firstCustomer = wait.until(ExpectedConditions.elementToBeClickable(firstCustomerRow));
        String customerName = extractCustomerNameFromRow(firstCustomer);
        if (customerName.isEmpty()) {
            throw new IllegalStateException("Unable to open top customer because the first row name is empty");
        }
        elementUtils.doClickWeBElement(firstCustomer);
        Thread.sleep(1500);
        System.out.println("Opened top customer detail for: " + customerName + ". URL: " + driver.getCurrentUrl());
    }

    public String getCustomerNameByRowIndex(int rowIndex) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(getCustomerRowByIndex(rowIndex)));
        String customerName = extractCustomerNameFromRow(row);
        if (customerName.isEmpty()) {
            throw new IllegalStateException("Customer name is empty for row index: " + rowIndex);
        }
        System.out.println("Customer in row " + rowIndex + ": " + customerName);
        return customerName;
    }

    public void clearSelectedCustomerCheckboxes() throws InterruptedException {
        List<WebElement> selectedBoxes = driver.findElements(By.xpath(
                "//tr[contains(@class,'p-selectable-row')]//div[contains(@class,'p-checkbox-box') and contains(@class,'p-highlight')]"));

        for (WebElement selectedBox : selectedBoxes) {
            if (!selectedBox.isDisplayed()) {
                continue;
            }
            clickElementWithFallback(selectedBox);
            Thread.sleep(200);
        }

        if (!selectedBoxes.isEmpty()) {
            System.out.println("Cleared selected customer checkboxes");
        }
    }

    public void selectCustomerCheckboxByRowIndex(int rowIndex) throws InterruptedException {
        By checkboxBox = By.xpath("(//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]"
                + "//td[1]//div[contains(@class,'p-checkbox-box')]");
        WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(checkboxBox));
        String classes = checkbox.getAttribute("class");
        if (classes != null && classes.contains("p-highlight")) {
            System.out.println("Customer checkbox already selected for row: " + rowIndex);
            return;
        }

        clickElementWithFallback(checkbox);
        Thread.sleep(300);
        System.out.println("Selected customer checkbox for row: " + rowIndex);
    }

    public void openStatusUpdateModalForRow(int rowIndex) throws InterruptedException {
        By statusButtonLocator = By.xpath("(//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]"
                + "//button[.//span[contains(@class,'pi-power-off')]]"
                + " | ((//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]"
                + "//span[contains(@class,'pi-power-off')]/ancestor::button[1])");
        WebElement statusButton = wait.until(ExpectedConditions.elementToBeClickable(statusButtonLocator));
        clickElementWithFallback(statusButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(statusUpdateDialog));
        Thread.sleep(500);
        System.out.println("Opened Update Customer Status modal for row: " + rowIndex);
    }

    public void clickSwitchToCustomerByRowIndex(int rowIndex) throws InterruptedException {
        By switchButtonLocator = By.xpath("(//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]"
                + "//button[@ptooltip='Switch to this customer']");
        WebElement switchButton = wait.until(ExpectedConditions.elementToBeClickable(switchButtonLocator));
        clickElementWithFallback(switchButton);
        Thread.sleep(2000);
        System.out.println("Clicked Switch to customer for row: " + rowIndex + ". URL: " + driver.getCurrentUrl());
    }

    public void clickSwitchToCustomerByName(String customerName) throws InterruptedException {
        By switchButtonLocator = By.xpath(
                "//tr[contains(@class,'p-selectable-row')][.//*[contains(translate(normalize-space(),"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), "
                        + escapeXpathValue(customerName.trim().toLowerCase()) + ")]]"
                        + "//a[@title='Switch']"
                        + " | //tr[contains(@class,'p-selectable-row')][.//*[contains(translate(normalize-space(),"
                        + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), "
                        + escapeXpathValue(customerName.trim().toLowerCase()) + ")]]"
                        + "//button[@ptooltip='Switch to this customer']");

        WebElement switchButton = wait.until(ExpectedConditions.elementToBeClickable(switchButtonLocator));
        clickElementWithFallback(switchButton);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.not(ExpectedConditions.urlContains("/admin")),
                ExpectedConditions.urlContains("tracking"),
                ExpectedConditions.urlContains("dashboard"),
                ExpectedConditions.urlContains("customer")));
        Thread.sleep(2000);
        System.out.println("Clicked Switch to customer for: " + customerName + ". URL: " + driver.getCurrentUrl());
    }

    public void openStatusUpdateModalForCustomer(String customerName) throws InterruptedException {
        By statusButtonLocator = By.xpath(
                "//tr[contains(@class,'p-selectable-row')][.//*[normalize-space()="
                        + escapeXpathValue(customerName) + "]]"
                        + "//button[.//span[contains(@class,'pi-power-off')]]"
                        + " | //tr[contains(@class,'p-selectable-row')][.//*[normalize-space()="
                        + escapeXpathValue(customerName) + "]]"
                        + "//span[contains(@class,'pi-power-off')]/ancestor::button[1]");
        WebElement statusButton = wait.until(ExpectedConditions.elementToBeClickable(statusButtonLocator));
        clickElementWithFallback(statusButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(statusUpdateDialog));
        Thread.sleep(500);
        System.out.println("Opened Update Customer Status modal for customer: " + customerName);
    }

    public boolean isStatusUpdateModalDisplayed() {
        try {
            return elementUtils.isElementDisplayed(statusUpdateDialog);
        } catch (Exception e) {
            return false;
        }
    }

    public String getStatusUpdateModalSelectedValue() {
        return elementUtils.getPrimeNGDropdownSelectedText(statusUpdateDialogDropdown);
    }

    public void selectStatusInStatusUpdateModal(String status) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(statusUpdateDialogDropdown, status);
        String selectedStatus = elementUtils.getPrimeNGDropdownSelectedText(statusUpdateDialogDropdown);
        if (!selectedStatus.equalsIgnoreCase(status)) {
            throw new IllegalStateException("Status modal did not retain value '" + status
                    + "'. Actual selected value: '" + selectedStatus + "'");
        }
        System.out.println("Selected status in modal: '" + selectedStatus + "'");
    }

    public void clickStatusUpdateModalCancel() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(statusUpdateDialogCancelButton));
        elementUtils.safeClick(statusUpdateDialogCancelButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(statusUpdateDialog));
        Thread.sleep(500);
        System.out.println("Clicked Cancel on Update Customer Status modal");
    }

    public void clickStatusUpdateModalUpdate() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(statusUpdateDialogUpdateButton));
        elementUtils.safeClick(statusUpdateDialogUpdateButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(statusUpdateDialog));
        Thread.sleep(1200);
        System.out.println("Clicked Update on Update Customer Status modal");
    }

    public boolean isActionsMenuOptionDisplayed(String optionText) {
        try {
            if ("Assign Customer Profile".equalsIgnoreCase(optionText)) {
                return waitForVisibleElement(menuAssignCustomerProfile, 2) != null;
            }
            if ("Bulk Actions".equalsIgnoreCase(optionText)) {
                return waitForVisibleElement(menuBulkActions, 2) != null;
            }
            if ("Update Status".equalsIgnoreCase(optionText)) {
                return waitForVisibleElement(menuBulkUpdateStatus, 2) != null;
            }
            return getVisibleMenuOption(optionText) != null;
        } catch (Exception e) {
            return false;
        }
    }

    public String getCustomerProfileByRowIndex(int rowIndex) {
        By profileCellLocator = By.xpath("(//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]"
                + "/td[6]//*[normalize-space()]");
        WebElement profileCell = wait.until(ExpectedConditions.visibilityOfElementLocated(profileCellLocator));
        String profileText = profileCell.getText() == null ? "" : profileCell.getText().trim();
        if (profileText.isEmpty()) {
            throw new IllegalStateException("Customer profile is empty for row index: " + rowIndex);
        }
        System.out.println("Customer profile in row " + rowIndex + ": " + profileText);
        return profileText;
    }

    public boolean isCustomerRevampListingLoaded() {
        try {
            return waitForCustomerListPage();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickAssignCustomerProfileAction() throws InterruptedException {
        WebElement assignProfileOption = wait.until(ExpectedConditions.elementToBeClickable(menuAssignCustomerProfile));
        clickElementWithFallback(assignProfileOption);
        wait.until(ExpectedConditions.visibilityOfElementLocated(assignCustomerProfileDialog));
        Thread.sleep(500);
        System.out.println("Opened Assign Customer Profile dialog");
    }

    public void openBulkActionsSubmenu() throws InterruptedException {
        WebElement bulkActionsOption = wait.until(ExpectedConditions.visibilityOfElementLocated(menuBulkActions));
        new Actions(driver).moveToElement(bulkActionsOption).perform();
        Thread.sleep(500);
        System.out.println("Opened Bulk Actions submenu");
    }

    public void clickBulkUpdateStatusAction() throws InterruptedException {
        WebElement updateStatusOption = wait.until(ExpectedConditions.elementToBeClickable(menuBulkUpdateStatus));
        clickElementWithFallback(updateStatusOption);
        wait.until(ExpectedConditions.visibilityOfElementLocated(statusUpdateDialog));
        Thread.sleep(500);
        System.out.println("Opened bulk Update Status modal");
    }

    public boolean isAssignCustomerProfileDialogDisplayed() {
        try {
            return elementUtils.isElementDisplayed(assignCustomerProfileDialog)
                    || elementUtils.isElementDisplayed(assignCustomerProfileDropdown);
        } catch (Exception e) {
            return false;
        }
    }

    public String getAssignCustomerProfileSelectedValue() {
        return elementUtils.getPrimeNGDropdownSelectedText(assignCustomerProfileDropdown);
    }

    public void selectCustomerProfileInAssignDialog(String profileName) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(assignCustomerProfileDropdown, profileName);
        String selectedProfile = elementUtils.getPrimeNGDropdownSelectedText(assignCustomerProfileDropdown);
        if (!selectedProfile.equalsIgnoreCase(profileName)) {
            throw new IllegalStateException("Assign profile dialog did not retain value '" + profileName
                    + "'. Actual selected value: '" + selectedProfile + "'");
        }
        System.out.println("Selected customer profile in assign dialog: '" + selectedProfile + "'");
    }

    public void clickAssignCustomerProfileAssignButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(assignCustomerProfileAssignButton));
        elementUtils.safeClick(assignCustomerProfileAssignButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(assignCustomerProfileDialog));
        Thread.sleep(1200);
        System.out.println("Clicked Assign on Assign Customer Profile dialog");
    }

    public void clickActiveDialogCancelButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(activeDialogCancelButton));
        elementUtils.safeClick(activeDialogCancelButton);
        Thread.sleep(700);
        System.out.println("Clicked Cancel on active dialog");
    }

    // ===== Form Fill Methods =====

    public void enterName(String name) {
        elementUtils.doSendKeysWithClear(inputName, name);
    }

    public void selectType(String type) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownType, type);
    }

    public void selectProfile(String profile) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownProfile, profile);
    }

    public void selectStatus(String status) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownStatus, status);
    }

    public void selectTrial(String isTrial) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownTrial, isTrial);
        String selectedTrial = elementUtils.getPrimeNGDropdownSelectedText(dropdownTrial);
        if (!selectedTrial.equalsIgnoreCase(isTrial)) {
            throw new IllegalStateException("Trial dropdown did not retain value '" + isTrial
                    + "'. Actual selected value: '" + selectedTrial + "'");
        }
        System.out.println("Verified Trial selection: '" + selectedTrial + "'");
    }

    public void enterLatitude(String lat) {
        elementUtils.doSendKeysWithClear(inputLatitude, lat);
    }

    public void enterLongitude(String lon) {
        elementUtils.doSendKeysWithClear(inputLongitude, lon);
    }

    public void enterZoom(String zoom) {
        elementUtils.doSendKeysWithClear(inputZoom, zoom);
    }

    public void selectLocale(String locale) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownLocale, locale);
    }

    public void selectLocaleBySearch(String locale) throws InterruptedException {
        elementUtils.selectSearchablePrimeNGDropdownOption(dropdownLocale, locale, locale);
    }

    public void selectMetric(String metric) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownMetric, metric);
    }

    public void selectTimezone(String timezone) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownTimezone, timezone);
    }

    public void selectTimezoneBySearch() throws InterruptedException {
        elementUtils.selectSearchablePrimeNGDropdownOption(dropdownTimezone, "Los", "Los Angeles");
    }

    public void selectTimezoneBySearch(String timezone) throws InterruptedException {
        try {
            elementUtils.selectSearchablePrimeNGDropdownOption(dropdownTimezone, timezone, timezone);
        } catch (IllegalStateException originalFailure) {
            System.out.println("Timezone search failed for '" + timezone
                    + "'. Falling back to known working timezone selection.");
            selectTimezoneBySearch();
        }
    }

    public String selectFirstAvailableTimezone(String... timezones) throws InterruptedException {
        if (timezones == null || timezones.length == 0) {
            return null;
        }

        for (String timezone : timezones) {
            if (timezone == null || timezone.isBlank()) {
                continue;
            }

            try {
                elementUtils.selectSearchablePrimeNGDropdownOption(dropdownTimezone, timezone, timezone);
                System.out.println("Selected preferred timezone: " + timezone);
                return timezone;
            } catch (IllegalStateException selectionFailure) {
                System.out.println("Timezone not available: '" + timezone + "'. Trying next option.");
            }
        }

        System.out.println("No preferred timezone could be selected. Keeping the existing timezone.");
        return null;
    }

    public void selectTimeFormat(String format) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownTimeFormat, format);
    }

    public void selectMapType(String mapType) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownMapType, mapType);
    }

    public void selectAssetType(String assetType) throws InterruptedException {
        selectDefaultAssetType(assetType);
    }

    public void selectDefaultAssetType(String assetType) throws InterruptedException {
        if (assetType == null || assetType.isEmpty())
            return;
        elementUtils.selectPrimeNGDropdownOption(dropdownAssetType, assetType);
    }

    public void selectRetention(String days) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownRetention, days);
    }

    public void enterGraceSpeed(String speed) {
        elementUtils.doSendKeysWithClear(inputGraceSpeed, speed);
    }

    public void enterMapRefresh(String seconds) {
        elementUtils.doSendKeysWithClear(inputMapRefresh, seconds);
    }

    public void selectSettings(String... settings) throws InterruptedException {
        selectCustomerSettingsBySearch(settings);
    }

    public void selectCustomerSettingsBySearch(String... settings) throws InterruptedException {
        if (settings == null || settings.length == 0)
            return;

        Set<String> uniqueSettings = new LinkedHashSet<>();
        for (String setting : settings) {
            if (setting != null && !setting.trim().isEmpty()) {
                uniqueSettings.add(setting.trim());
            }
        }

        if (uniqueSettings.isEmpty())
            return;

        try {
            for (String setting : uniqueSettings) {
                WebElement filterInput = ensureCustomerSettingsPanelOpen();
                elementUtils.clearAndTypeFilter(filterInput, setting);
                System.out.println("Searching Customer Setting: '" + setting + "'");

                if (isCustomerSettingsPanelShowingNoResults()) {
                    System.out.println("Customer Settings shows 'No results found' for '" + setting + "' — skipping.");
                    continue;
                }

                By checkboxLocator = By.xpath(
                        "//ul[@role='listbox' and @aria-multiselectable='true' and contains(@class,'p-multiselect-items')]"
                                + "//li[contains(@class,'p-multiselect-item') and @aria-label="
                                + escapeXpathValue(setting)
                                + "]//div[contains(@class,'p-checkbox-box')]");

                WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(checkboxLocator));
                checkbox.click();
                System.out.println("Selected Customer Setting: '" + setting + "'");
                Thread.sleep(200);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to select Customer Setting from searchable multiselect", e);
        } finally {
            elementUtils.pressEscapeKey();
        }
    }

    private boolean isCustomerSettingsPanelShowingNoResults() {
        try {
            List<WebElement> emptyMessages = driver.findElements(By.xpath(
                    "//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]"
                            + "//*[contains(@class,'p-multiselect-empty-message')]"));
            for (WebElement message : emptyMessages) {
                try {
                    if (message.isDisplayed()) {
                        String text = message.getText();
                        if (text != null && text.trim().toLowerCase().contains("no result")) {
                            return true;
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public void uploadHeaderImage(String filePath) {
        if (filePath == null || filePath.isEmpty())
            return;
        try {
            WebElement fileInput = driver.findElement(inputHeaderImage);
            fileInput.sendKeys(filePath);
            Thread.sleep(1000);
            System.out.println("Header image uploaded: " + filePath);
        } catch (Exception e) {
            System.out.println("uploadHeaderImage failed: " + e.getMessage());
        }
    }

    public void clickAddButton() throws InterruptedException {
        elementUtils.safeClick(btnAdd);
        Thread.sleep(2000);
        System.out.println("Clicked Add button. URL: " + driver.getCurrentUrl());
    }

    public void clickEditCustomer() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnEditCustomer));
        elementUtils.safeClick(btnEditCustomer);
        Thread.sleep(1500);
        System.out.println("Clicked Edit customer button. URL: " + driver.getCurrentUrl());
    }

    public boolean isCustomerDetailPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("details")
                    || elementUtils.isElementDisplayed(btnEditCustomer)
                    || elementUtils.isElementDisplayed(btnDeleteCustomer);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDeleteCustomerButtonDisplayed() {
        try {
            return elementUtils.isElementDisplayed(btnDeleteCustomer);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickDeleteCustomer() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnDeleteCustomer));
        elementUtils.safeClick(btnDeleteCustomer);
        Thread.sleep(1000);
        System.out.println("Clicked Delete customer button. URL: " + driver.getCurrentUrl());
    }

    public boolean isConfirmDialogDisplayed() {
        try {
            return elementUtils.isElementDisplayed(confirmDialogContainer);
        } catch (Exception e) {
            return false;
        }
    }

    public String getConfirmDialogText() {
        try {
            return elementUtils.doGetText(confirmDialogMessage);
        } catch (Exception e) {
            System.out.println("getConfirmDialogText failed: " + e.getMessage());
            return "";
        }
    }

    public void clickConfirmYes() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
        elementUtils.safeClick(confirmYesButton);
        Thread.sleep(2000);
        System.out.println("Clicked 'Yes' on confirmation dialog");
    }

    public void clickConfirmNo() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(confirmNoButton));
        elementUtils.safeClick(confirmNoButton);
        Thread.sleep(1000);
        System.out.println("Clicked 'No' on confirmation dialog");
    }

    public void waitForDeleteCompletion() throws InterruptedException {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(successMessage),
                ExpectedConditions.urlContains("/admin/customer"),
                ExpectedConditions.invisibilityOfElementLocated(btnDeleteCustomer)));
        Thread.sleep(1000);
        System.out.println("Customer delete flow completed. URL: " + driver.getCurrentUrl());
    }

    public boolean isCustomerVisibleInList(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            return false;
        }

        By customerByName = By.xpath(
                "//tr[contains(@class,'p-selectable-row')]//*[normalize-space()=" + escapeXpathValue(customerName)
                        + "]");

        try {
            List<WebElement> matches = driver.findElements(customerByName);
            for (WebElement match : matches) {
                if (match.isDisplayed()) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("isCustomerVisibleInList failed: " + e.getMessage());
        }
        return false;
    }

    public void clickUpdateButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(btnUpdateCustomer));
        elementUtils.safeClick(btnUpdateCustomer);
        Thread.sleep(2000);
        System.out.println("Clicked Update button. URL: " + driver.getCurrentUrl());
    }

    private String escapeXpathValue(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        StringBuilder xpathValue = new StringBuilder("concat(");
        String[] parts = value.split("'");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                xpathValue.append(", \"'\", ");
            }
            xpathValue.append("'").append(parts[i]).append("'");
        }
        xpathValue.append(")");
        return xpathValue.toString();
    }

    private WebElement ensureCustomerSettingsPanelOpen() throws InterruptedException {
        try {
            WebElement panel = driver.findElement(activeMultiSelectPanel);
            WebElement filterInput = driver.findElement(inputCustomerSettingsFilter);
            if (panel.isDisplayed() && filterInput.isDisplayed()) {
                return filterInput;
            }
        } catch (Exception ignored) {
        }

        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(multiSelectSettings));
                clickElementWithFallback(dropdown);
                WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(activeMultiSelectPanel));
                WebElement filterInput = wait
                        .until(ExpectedConditions.visibilityOfElementLocated(inputCustomerSettingsFilter));
                if (panel.isDisplayed() && filterInput.isDisplayed()) {
                    Thread.sleep(300);
                    return filterInput;
                }
            } catch (Exception ignored) {
            }
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to keep Customer Settings dropdown open");
    }

    private void clickElementWithFallback(WebElement option) {
        try {
            elementUtils.doClickWeBElement(option);
            return;
        } catch (Exception ignored) {
        }

        List<WebElement> childTargets = option.findElements(By.xpath(".//span | .//div"));
        for (WebElement childTarget : childTargets) {
            if (!childTarget.isDisplayed())
                continue;
            try {
                elementUtils.doClickWeBElement(childTarget);
                return;
            } catch (Exception ignored) {
            }
        }

        try {
            new Actions(driver).moveToElement(option).click().perform();
            return;
        } catch (Exception ignored) {
        }

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
    }

    private By getCustomerRowByIndex(int rowIndex) {
        return By.xpath("(//tr[contains(@class,'p-selectable-row')])[" + rowIndex + "]");
    }

    private By getCustomerRowByName(String customerName) {
        return By.xpath("//tr[contains(@class,'p-selectable-row')][.//*[contains(translate(normalize-space(),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), "
                + escapeXpathValue(customerName.trim().toLowerCase()) + ")]]");
    }

    private WebElement getVisibleMenuOption(String optionText) {
        String escapedText = escapeXpathValue(optionText);
        List<WebElement> options = driver.findElements(By.xpath(
                "//*[self::a or self::span or self::div or self::li][normalize-space()=" + escapedText + "]"));

        for (WebElement option : options) {
            try {
                if (option.isDisplayed()) {
                    return option;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void clickVisibleMenuOption(String optionText) throws InterruptedException {
        WebElement option = wait.until(driver -> getVisibleMenuOption(optionText));
        clickElementWithFallback(option);
        Thread.sleep(400);
        System.out.println("Clicked menu option: '" + optionText + "'");
    }

    private WebElement waitForVisibleElement(By locator, int timeoutInSeconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            return null;
        }
    }

    private String extractCustomerNameFromRow(WebElement row) {
        List<WebElement> spanValues = row.findElements(By.tagName("span"));
        if (spanValues.size() >= 5) {
            String fifthSpanText = spanValues.get(4).getText().trim();
            if (!fifthSpanText.isEmpty()) {
                return fifthSpanText;
            }
        }

        List<WebElement> nameCandidates = row.findElements(By.xpath(
                ".//a[normalize-space()] | .//td[normalize-space()] | .//div[normalize-space()] | .//span[normalize-space()]"));
        for (WebElement candidate : nameCandidates) {
            String text = candidate.getText().trim();
            if (!text.isEmpty()) {
                return text;
            }
        }

        return row.getText().trim();
    }

    private boolean waitForCustomerListPage() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT)).until(driver -> {
                String url = driver.getCurrentUrl();
                boolean onListUrl = url.contains("/admin/customer") && !url.contains("/details");
                boolean hasListContent = !driver.findElements(btnAddCustomer).isEmpty()
                        || !driver.findElements(firstCustomerRow).isEmpty();
                return onListUrl && hasListContent;
            });
        } catch (Exception e) {
            return false;
        }
    }

    private void waitForCustomerListPageOrThrow() {
        if (!waitForCustomerListPage()) {
            throw new IllegalStateException("Unable to navigate to Customer Revamp list page. URL: "
                    + driver.getCurrentUrl());
        }
    }

    private String resolveCustomerListUrl() {
        URI currentUri = URI.create(driver.getCurrentUrl());
        StringBuilder baseUrl = new StringBuilder(currentUri.getScheme())
                .append("://")
                .append(currentUri.getHost());
        if (currentUri.getPort() != -1) {
            baseUrl.append(":").append(currentUri.getPort());
        }
        return baseUrl + "/admin/customer/";
    }
}
