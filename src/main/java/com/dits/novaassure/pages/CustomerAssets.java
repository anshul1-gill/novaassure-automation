package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class CustomerAssets {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ===== Sidebar Navigation =====
    private By lnkAssets = By.xpath("//a[@href='/asset']");

    // ===== Asset Listing Page =====
    private By btnAddAsset = By.xpath(
            "//button[.//span[contains(@class,'p-button-label') and normalize-space()='Asset']]"
                    + " | //button[.//span[normalize-space()='Asset'] and contains(@class,'p-button')]");
    private By inputSearchAssets = By.xpath(
            "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]");
    private By firstAssetRow = By.xpath("(//tr[contains(@class,'p-selectable-row')])[1]");

    // ===== Add Asset Form — Asset Details Section =====
    private By inputName = By.xpath("//input[@id='field-0']");
    private By dropdownType = By.xpath(
            "//label[contains(text(),'Type')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Type')]/parent::div//p-dropdown");
    private By dropdownTrackingClass = By.xpath(
            "//label[contains(text(),'Tracking Class')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Tracking Class')]/parent::div//p-dropdown");

    // Group
    private By multiSelectGroup = By.id("field-9");
    private By groupSelectAllCheckbox = By.xpath(
            "(//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]"
                    + "//div[contains(@class,'p-multiselect-header')]"
                    + "//div[@role='checkbox' and contains(@class,'p-checkbox-box')])[last()]");

    private By inputOdometer = By.xpath(
            "//input[@id='field-10']"
                    + " | //label[contains(normalize-space(),'Odometer')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(normalize-space(),'Odometer')]/following-sibling::input"
                    + " | //label[contains(normalize-space(),'Odometer')]/parent::div//input[not(@type='hidden')]");

    private By inputSerial = By.xpath("//input[@id='field-11']");

    private By inputAccountId = By.xpath(
            "//input[@id='field-12']"
                    + " | //label[contains(normalize-space(),'Account ID')]/following-sibling::input"
                    + " | //label[contains(normalize-space(),'Account ID')]/parent::div//input[not(@type='hidden')]");

    private By inputDescription = By.xpath(
            "//textarea[contains(@class,'rounded')]"
                    + " | //label[contains(text(),'Description')]/following-sibling::textarea"
                    + " | //label[contains(text(),'Description')]/parent::div//textarea");

    private By dropdownDriver = By.xpath(
            "//label[contains(text(),'Driver')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Driver')]/parent::div//p-dropdown"
                    + " | //label[contains(text(),'Driver')]/parent::div//*[contains(@class,'p-dropdown')]");

    private By inputVIN = By.xpath("//input[@id='field-17']");
    private By inputOperator = By.xpath("//input[@id='field-18']");

    private By inputYear = By.xpath(
            "//label[contains(normalize-space(),'Year')]/parent::div//input[@type='text' and @autocomplete='off'"
                    + " and contains(@class,'p-inputtext') and contains(@class,'p-component')]"
                    + " | //label[contains(text(),'Year')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(text(),'Year')]/parent::div//p-inputnumber//input");

    private By inputMake = By.xpath("//input[@id='field-20']");
    private By inputModel = By.xpath("//input[@id='field-21']");
    private By inputColor = By.xpath("//input[@id='field-22']");

    private By multiSelectDevices = By.xpath(
            "//label[contains(normalize-space(),'Devices')]/parent::div"
                    + "//*[contains(@class,'p-multiselect') and contains(@class,'p-component')][1]");

    private By activeDropdownPanel = By.xpath(
            "//div[contains(@class,'p-dropdown-panel') and not(contains(@style,'display: none'))]");
    private By activeMultiSelectPanel = By.xpath(
            "//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]");

    private By inputFuelEfficiency = By.xpath("//input[@id='field-24']");

    private By dropdownMaintenanceTemplate = By.xpath(
            "//label[contains(text(),'Maintenance Template')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Maintenance Template')]/parent::div//p-dropdown"
                    + " | //label[contains(text(),'Maintenance Template')]/parent::div//*[contains(@class,'p-dropdown')]");

    // ===== Fixed/Mobile Only — Min/Max Fields =====
    private By inputMin = By.xpath("//input[@id='field-14']");
    private By inputMax = By.xpath("//input[@id='field-15']");

    // ===== Fixed/Mobile Only — Address Details Section =====
    private By inputCountry = By.xpath("//input[@id='field-26']");
    private By inputState = By.xpath("//input[@id='field-27']");
    private By inputCity = By.xpath("//input[@id='field-28']");
    private By inputZipCode = By.xpath(
            "//label[contains(text(),'Zip Code')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(text(),'Zip Code')]/parent::div//p-inputnumber//input");
    private By inputZone = By.xpath("//input[@id='field-30']");
    private By inputLat = By.xpath("//input[@id='field-31']");
    private By inputLng = By.xpath("//input[@id='field-32']");
    private By inputAddress1 = By.xpath("//input[@id='field-33']");
    private By inputAddress2 = By.xpath("//input[@id='field-34']");

    // ===== Organization Hierarchy Section =====
    private By dropdownArea = By.xpath(
            "//label[contains(normalize-space(),'Area')]/parent::div//*[contains(@class,'p-dropdown')][1]");
    private By dropdownAreaOpen = By.xpath(
            "//div[contains(@class,'p-dropdown')][.//span[normalize-space()='Select Area']]");
    private By dropdownBusinessUnit = By.xpath(
            "//label[contains(normalize-space(),'Business Unit')]/parent::div//*[contains(@class,'p-dropdown')][1]");
    private By dropdownBusinessUnitOpen = By.xpath(
            "//div[contains(@class,'p-dropdown')][.//span[normalize-space()='Select Business Unit']]");
    private By dropdownDivision = By.xpath(
            "//label[contains(normalize-space(),'Division')]/parent::div"
                    + "//*[contains(@class,'p-multiselect') and contains(@class,'p-component')][1]");
    private By hierarchyDivisionControl = By.xpath(
            "(//*[normalize-space()='Organization Hierarchy'])[1]"
                    + "/following::label[contains(normalize-space(),'Division')][1]"
                    + "/parent::div//*[contains(@class,'p-dropdown') or contains(@class,'p-multiselect')][1]");

    // ===== Image Upload =====
    private By inputAssetImage = By.xpath("//p-fileupload//input[@type='file']");

    // ===== Action Buttons =====
    private By btnAdd = By.xpath(
            "//button[.//span[normalize-space()='Add'] and contains(@class,'p-button')]"
                    + " | //button[normalize-space()='Add' and contains(@class,'p-button')]");
    private By btnCancel = By.xpath(
            "//button[.//span[normalize-space()='Cancel'] and contains(@class,'p-button-outlined')]"
                    + " | //button[normalize-space()='Cancel']");

    // ===== Toast / Success Message =====
    private By toastMessage = By.xpath(
            "//p-toast//div[contains(@class,'p-toast-message')]"
                    + " | //div[contains(@class,'p-toast')]//div[contains(@class,'p-toast-detail')]");

    public CustomerAssets(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    // ===== Navigation Methods =====

    public void navigateToAssets() throws InterruptedException {
        elementUtils.safeClick(lnkAssets);
        elementUtils.waitForDocumentReady();
        if (!driver.getCurrentUrl().contains("/asset")) {
            driver.navigate().to(resolveBaseUrl() + "/asset");
            elementUtils.waitForDocumentReady();
        }
        waitForAssetsPageReady();
        System.out.println("Navigated to Assets page. URL: " + driver.getCurrentUrl());
    }

    public void clickAddAsset() throws InterruptedException {
        waitForAssetsPageReady();
        wait.until(ExpectedConditions.elementToBeClickable(btnAddAsset));
        elementUtils.safeClick(btnAddAsset);
        waitForAddAssetFormReady();
        System.out.println("Clicked Add Asset button. URL: " + driver.getCurrentUrl());
    }

    public void openFreshAddAssetForm() throws InterruptedException {
        navigateToAssets();
        clickAddAsset();
    }

    // ===== Form Fill Methods — Asset Details =====

    public void enterName(String name) {
        elementUtils.doSendKeysWithClear(inputName, name);
        System.out.println("Entered asset name: " + name);
    }

    public void selectType(String type) throws InterruptedException {
        for (int i = 1; i <= 3; i++) {
            try {
                System.out.println("Selecting type: " + type + " (attempt " + i + ")");

                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownType));
                elementUtils.doClickWeBElement(dropdown);

                WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[contains(@class,'p-dropdown-panel') and not(contains(@style,'display: none'))]")));

                WebElement option = panel
                        .findElement(By.xpath(".//li[normalize-space()=" + escapeXpathValue(type) + "]"));
                elementUtils.doClickWeBElement(option);

                waitForTypeSelectionToStabilize(type);
                System.out.println("Selected type: " + type);
                return;

            } catch (Exception e) {
                System.out.println("Retry selecting type '" + type + "': " + e.getMessage());
                Thread.sleep(1000);
            }
        }

        throw new RuntimeException("Unable to select type: " + type);
    }

    public void selectTrackingClass(String trackingClass) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownTrackingClass, trackingClass);
    }

    public String getSelectedTrackingClass() {
        return elementUtils.getPrimeNGDropdownSelectedText(dropdownTrackingClass);
    }

    public String selectRandomTrackingClass(String... excludedTrackingClasses) throws InterruptedException {
        return elementUtils.selectRandomPrimeNGDropdownOption(dropdownTrackingClass, excludedTrackingClasses);
    }

    public void enterOdometer(String odometer) {
        elementUtils.setInputValueWithFallback(inputOdometer, odometer, "odometer");
        System.out.println("Entered odometer: " + odometer);
    }

    public void enterSerial(String serial) {
        elementUtils.doSendKeysWithClear(inputSerial, serial);
        System.out.println("Entered serial: " + serial);
    }

    public void enterAccountId(String accountId) {
        elementUtils.setInputValueWithFallback(inputAccountId, accountId, "account ID");
        System.out.println("Entered account ID: " + accountId);
    }

    public void enterDescription(String description) {
        elementUtils.doSendKeysWithClear(inputDescription, description);
        System.out.println("Entered description: " + description);
    }

    public void selectDriver(String driverName) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownDriver, driverName);
    }

    public String selectFirstAvailableDriver(String... preferredDrivers) throws InterruptedException {
        return elementUtils.selectFirstAvailablePrimeNGDropdownOption(dropdownDriver, preferredDrivers);
    }

    public String selectFirstAvailableArea(String... preferredAreas) throws InterruptedException {
        return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(dropdownAreaOpen,
                dropdownArea, preferredAreas);
    }

    public String selectFirstAvailableBusinessUnit(String... preferredBusinessUnits) throws InterruptedException {
        return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(dropdownBusinessUnitOpen,
                dropdownBusinessUnit, preferredBusinessUnits);
    }

    public String selectFirstAvailableDivision(String... preferredDivisions) throws InterruptedException {
        selectAllFromMultiSelect(dropdownDivision, "division", "Select Division");
        return "All Divisions";
    }

    public void enterVIN(String vin) {
        elementUtils.doSendKeysWithClear(inputVIN, vin);
        System.out.println("Entered VIN: " + vin);
    }

    public void enterOperator(String operator) {
        elementUtils.doSendKeysWithClear(inputOperator, operator);
        System.out.println("Entered operator: " + operator);
    }

    public void enterYear(String year) {
        elementUtils.setInputValueWithFallback(inputYear, year, "year");
        System.out.println("Entered year: " + year);
    }

    public void enterMake(String make) {
        elementUtils.doSendKeysWithClear(inputMake, make);
        System.out.println("Entered make: " + make);
    }

    public void enterModel(String model) {
        elementUtils.doSendKeysWithClear(inputModel, model);
        System.out.println("Entered model: " + model);
    }

    public void enterColor(String color) {
        elementUtils.doSendKeysWithClear(inputColor, color);
        System.out.println("Entered color: " + color);
    }

    public void enterFuelEfficiency(String mpg) {
        elementUtils.doSendKeysWithClear(inputFuelEfficiency, mpg);
        System.out.println("Entered fuel efficiency: " + mpg);
    }

    // ===== GROUP METHODS =====

    public void selectGroup(String groupName) throws InterruptedException {
        selectAllGroups();
    }

    public String selectFirstAvailableGroup(String... preferredGroups) throws InterruptedException {
        selectAllGroups();
        return "All Groups";
    }

    public void selectAllGroups() throws InterruptedException {
        waitForInteractableIfVisible(multiSelectGroup);

        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(multiSelectGroup));
        WebElement clickTarget = findMultiSelectOpenTarget(dropdown);

        elementUtils.doClickWeBElement(clickTarget != null ? clickTarget : dropdown);

        WebElement selectAll = wait.until(ExpectedConditions.visibilityOfElementLocated(groupSelectAllCheckbox));

        if (!"true".equalsIgnoreCase(selectAll.getAttribute("aria-checked"))) {
            try {
                elementUtils.doClickWeBElement(selectAll);
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", selectAll);
            }
            Thread.sleep(500);
        }

        closeVisibleMultiSelectPanel();
        System.out.println("Selected all groups successfully.");
    }

    // ===== DEVICE METHODS =====

    public void selectDevice(String deviceName) throws InterruptedException {
        selectFirstAvailableDevice();
    }

    public String selectFirstAvailableDevice(String... preferredDevices) throws InterruptedException {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(multiSelectDevices));
        WebElement clickTarget = findMultiSelectOpenTarget(dropdown);
        elementUtils.doClickWeBElement(clickTarget != null ? clickTarget : dropdown);

        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]")));

        Thread.sleep(1000);

        List<WebElement> options = panel.findElements(By.xpath(
                ".//li[contains(@class,'p-multiselect-item') and not(contains(@class,'p-disabled'))]"
                        + " | .//div[contains(@class,'p-multiselect-item') and not(contains(@class,'p-disabled'))]"));

        if (preferredDevices != null && preferredDevices.length > 0) {
            for (String preferred : preferredDevices) {
                for (WebElement opt : options) {
                    try {
                        String txt = opt.getText().trim();
                        if (txt.equalsIgnoreCase(preferred.trim())) {
                            elementUtils.doClickWeBElement(opt);
                            closeVisibleMultiSelectPanel();
                            System.out.println("Selected Device: " + txt);
                            return txt;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        for (WebElement opt : options) {
            try {
                String txt = opt.getText().trim();
                if (!txt.isEmpty()
                        && !txt.equalsIgnoreCase("Select All")
                        && !txt.equalsIgnoreCase("All")) {
                    elementUtils.doClickWeBElement(opt);
                    closeVisibleMultiSelectPanel();
                    System.out.println("Selected fallback Device: " + txt);
                    return txt;
                }
            } catch (Exception ignored) {
            }
        }

        closeVisibleMultiSelectPanel();
        throw new RuntimeException("No device option available");
    }

    public void selectMaintenanceTemplate(String templateName) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownMaintenanceTemplate, templateName);
    }

    public String selectFirstAvailableMaintenanceTemplate(String... preferredTemplates) throws InterruptedException {
        return elementUtils.selectFirstAvailablePrimeNGDropdownOption(dropdownMaintenanceTemplate, preferredTemplates);
    }

    public String selectFirstAvailableMaintenanceTemplateIfVisible(String... preferredTemplates)
            throws InterruptedException {
        if (!isVisible(dropdownMaintenanceTemplate)) {
            System.out.println("Maintenance Template dropdown is not visible on the current asset form.");
            return "";
        }

        String selectedTemplate = selectFirstAvailableMaintenanceTemplate(preferredTemplates);
        System.out.println("Selected maintenance template: " + selectedTemplate);
        return selectedTemplate;
    }

    // ===== Fixed/Mobile Only — Min/Max Methods =====

    public void enterMin(String min) {
        elementUtils.doSendKeysWithClear(inputMin, min);
        System.out.println("Entered min: " + min);
    }

    public void enterMax(String max) {
        elementUtils.doSendKeysWithClear(inputMax, max);
        System.out.println("Entered max: " + max);
    }

    // ===== Fixed/Mobile Only — Address Details Methods =====

    public void enterCountry(String country) {
        elementUtils.doSendKeysWithClear(inputCountry, country);
        System.out.println("Entered country: " + country);
    }

    public void enterState(String state) {
        elementUtils.doSendKeysWithClear(inputState, state);
        System.out.println("Entered state: " + state);
    }

    public void enterCity(String city) {
        elementUtils.doSendKeysWithClear(inputCity, city);
        System.out.println("Entered city: " + city);
    }

    public void enterZipCode(String zipCode) {
        elementUtils.doSendKeysWithClear(inputZipCode, zipCode);
        System.out.println("Entered zip code: " + zipCode);
    }

    public void enterZone(String zone) {
        elementUtils.doSendKeysWithClear(inputZone, zone);
        System.out.println("Entered zone: " + zone);
    }

    public void enterLat(String lat) {
        elementUtils.doSendKeysWithClear(inputLat, lat);
        System.out.println("Entered latitude: " + lat);
    }

    public void enterLng(String lng) {
        elementUtils.doSendKeysWithClear(inputLng, lng);
        System.out.println("Entered longitude: " + lng);
    }

    public void enterAddress1(String address1) {
        elementUtils.doSendKeysWithClear(inputAddress1, address1);
        System.out.println("Entered address 1: " + address1);
    }

    public void enterAddress2(String address2) {
        elementUtils.doSendKeysWithClear(inputAddress2, address2);
        System.out.println("Entered address 2: " + address2);
    }

    // ===== Organization Hierarchy Methods =====

    public void selectArea(String area) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownArea, area);
    }

    public void selectBusinessUnit(String businessUnit) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownBusinessUnit, businessUnit);
    }

    public void selectDivision(String division) throws InterruptedException {
        selectAllFromMultiSelect(dropdownDivision, "division", "Select Division");
    }

    public void selectOrganizationHierarchyIfAvailable() throws InterruptedException {
        selectOrganizationHierarchyIfAvailable(new String[0], new String[0]);
    }

    public void selectOrganizationHierarchyIfAvailable(String[] preferredAreas, String[] preferredBusinessUnits)
            throws InterruptedException {
        if (!isVisible(dropdownArea)
                && !isVisible(dropdownBusinessUnit)
                && !isVisible(dropdownDivision)) {
            System.out.println("Organization hierarchy section is not visible on the current asset form.");
            return;
        }

        if (isVisible(dropdownArea)) {
            String selectedArea = getSelectedDropdownValue(dropdownArea);
            if (selectedArea.isBlank() || selectedArea.equalsIgnoreCase("Select Area")) {
                selectedArea = selectFirstAvailableArea(preferredAreas);
            }
            System.out.println("Selected area: " + selectedArea);
            waitForInteractableIfVisible(dropdownBusinessUnit);
        }

        if (isVisible(dropdownBusinessUnit)) {
            String selectedBusinessUnit = getSelectedDropdownValue(dropdownBusinessUnit);
            if (selectedBusinessUnit.isBlank()
                    || selectedBusinessUnit.equalsIgnoreCase("Select Business Unit")) {
                selectedBusinessUnit = selectFirstAvailableBusinessUnit(preferredBusinessUnits);
            }
            System.out.println("Selected business unit: " + selectedBusinessUnit);
            waitForHierarchyDivisionIfVisible();
        }

        if (isVisible(dropdownDivision)) {
            String selectedDivision = selectFirstAvailableDivision();
            System.out.println("Selected division: " + selectedDivision);
        }
    }

    public void selectOrganizationHierarchyForFixedAndMobileIfAvailable() throws InterruptedException {
        selectOrganizationHierarchyForFixedAndMobileIfAvailable(new String[0], new String[0]);
    }

    public void selectOrganizationHierarchyForFixedAndMobileIfAvailable(String[] preferredAreas,
            String[] preferredBusinessUnits) throws InterruptedException {
        if (!isVisible(dropdownArea)
                && !isVisible(dropdownBusinessUnit)
                && !isVisible(hierarchyDivisionControl)) {
            System.out.println("Fixed/Mobile organization hierarchy section is not visible on the current asset form.");
            return;
        }

        if (isVisible(dropdownArea)) {
            String selectedArea = getSelectedDropdownValue(dropdownArea);
            if (selectedArea.isBlank() || selectedArea.equalsIgnoreCase("Select Area")) {
                selectedArea = selectFirstAvailableArea(preferredAreas);
            }
            System.out.println("Selected area for Fixed/Mobile: " + selectedArea);
            waitForInteractableIfVisible(dropdownBusinessUnit);
        }

        if (isVisible(dropdownBusinessUnit)) {
            String selectedBusinessUnit = getSelectedDropdownValue(dropdownBusinessUnit);
            if (selectedBusinessUnit.isBlank()
                    || selectedBusinessUnit.equalsIgnoreCase("Select Business Unit")) {
                selectedBusinessUnit = selectFirstAvailableBusinessUnit(preferredBusinessUnits);
            }
            System.out.println("Selected business unit for Fixed/Mobile: " + selectedBusinessUnit);
            waitForHierarchyDivisionIfVisible();
        }

        if (isVisible(hierarchyDivisionControl)) {
            String selectedDivision = selectFirstAvailableHierarchyDivisionForFixedAndMobile();
            System.out.println("Selected division for Fixed/Mobile: " + selectedDivision);
        }
    }

    // ===== Image Upload =====

    public void uploadAssetImage(String filePath) {
        if (filePath == null || filePath.isEmpty())
            return;
        try {
            WebElement fileInput = driver.findElement(inputAssetImage);
            fileInput.sendKeys(filePath);
            Thread.sleep(1000);
            System.out.println("Asset image uploaded: " + filePath);
        } catch (Exception e) {
            System.out.println("uploadAssetImage failed: " + e.getMessage());
        }
    }

    // ===== Action Buttons =====

    public void clickAddButton() throws InterruptedException {
        waitForAddAssetFormReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        elementUtils.safeClick(btnAdd);
        Thread.sleep(2000);
        waitForSubmitToComplete();
        System.out.println("Clicked Add button. URL: " + driver.getCurrentUrl());
    }

    public void clickCancelButton() throws InterruptedException {
        elementUtils.safeClick(btnCancel);
        waitForAssetsPageReady();
        System.out.println("Clicked Cancel button. URL: " + driver.getCurrentUrl());
    }

    // ===== Verification Methods =====

    public boolean isAssetListPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("/asset")
                    && (elementUtils.isElementDisplayed(btnAddAsset)
                            || elementUtils.isElementDisplayed(firstAssetRow));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAddAssetFormDisplayed() {
        try {
            return driver.getCurrentUrl().contains("/asset/asset-add")
                    || elementUtils.isElementDisplayed(inputName);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isToastMessageDisplayed() {
        try {
            WebElement toast = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT))
                    .until(ExpectedConditions.visibilityOfElementLocated(toastMessage));
            return toast.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getToastMessageText() {
        try {
            WebElement toast = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT))
                    .until(ExpectedConditions.visibilityOfElementLocated(toastMessage));
            return toast.getText().trim();
        } catch (Exception e) {
            System.out.println("getToastMessageText failed: " + e.getMessage());
            return "";
        }
    }

    public boolean isAssetVisibleInList(String assetName) {
        if (assetName == null || assetName.isBlank())
            return false;

        By assetByName = By.xpath(
                "//tr[contains(@class,'p-selectable-row')]//*[normalize-space()="
                        + escapeXpathValue(assetName) + "]");
        try {
            List<WebElement> matches = driver.findElements(assetByName);
            for (WebElement match : matches) {
                if (match.isDisplayed())
                    return true;
            }
        } catch (Exception e) {
            System.out.println("isAssetVisibleInList failed: " + e.getMessage());
        }
        return false;
    }

    public void searchAsset(String searchText) throws InterruptedException {
        elementUtils.doSendKeysWithClear(inputSearchAssets, searchText);
        wait.until(driver -> driver.getCurrentUrl().contains("/asset"));
        System.out.println("Searched for asset: " + searchText);
    }

    // =============================
    // GENERIC MULTISELECT HELPERS
    // =============================

    private void selectMultiSelectOption(By multiSelectLocator, String optionText, String fieldName, String placeholder)
            throws InterruptedException {

        if (optionText == null || optionText.trim().isEmpty()) {
            throw new IllegalArgumentException("Option text cannot be blank for " + fieldName);
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForInteractableIfVisible(multiSelectLocator);
                openMultiSelectPanel(multiSelectLocator);

                WebElement panel = wait.until(driver -> getVisibleMultiSelectPanel());
                if (panel == null) {
                    throw new IllegalStateException("Multi-select panel did not open for " + fieldName);
                }

                By optionLocator = By.xpath(
                        ".//*[contains(@class,'p-multiselect-item') and not(contains(@class,'p-disabled'))]"
                                + "[.//span[normalize-space()=" + escapeXpathValue(optionText) + "]"
                                + " or normalize-space()=" + escapeXpathValue(optionText) + "]");

                WebElement option = wait.until(driver -> {
                    try {
                        List<WebElement> options = panel.findElements(optionLocator);
                        for (WebElement opt : options) {
                            if (opt.isDisplayed()) {
                                return opt;
                            }
                        }
                        return null;
                    } catch (StaleElementReferenceException e) {
                        return null;
                    }
                });

                if (option == null) {
                    throw new IllegalStateException("Option not found in " + fieldName + " dropdown: " + optionText);
                }

                elementUtils.doClickWeBElement(option);
                Thread.sleep(400);
                closeVisibleMultiSelectPanel();

                wait.until(driver -> isMultiSelectSelectionApplied(multiSelectLocator, placeholder));
                System.out.println("Selected " + fieldName + ": " + optionText);
                return;

            } catch (Exception e) {
                closeVisibleMultiSelectPanel();
                System.out.println("Attempt " + attempt + " failed while selecting " + fieldName
                        + " option '" + optionText + "'. Error: " + e.getMessage());
                Thread.sleep(500);
            }
        }

        throw new IllegalStateException("Unable to select " + fieldName + " option: " + optionText);
    }

    private String selectFirstMatchingMultiSelectOption(By multiSelectLocator, String fieldName, String placeholder,
            String... preferredOptions) throws InterruptedException {

        if (preferredOptions == null || preferredOptions.length == 0) {
            throw new IllegalArgumentException("Preferred options list is empty for " + fieldName);
        }

        openMultiSelectPanel(multiSelectLocator);
        WebElement panel = wait.until(driver -> getVisibleMultiSelectPanel());

        List<WebElement> options = panel.findElements(By.xpath(
                ".//*[contains(@class,'p-multiselect-item') and not(contains(@class,'p-disabled'))]"));

        for (String preferred : preferredOptions) {
            for (WebElement option : options) {
                try {
                    String text = option.getText().trim();
                    if (text.equalsIgnoreCase(preferred.trim())) {
                        elementUtils.doClickWeBElement(option);
                        Thread.sleep(400);
                        closeVisibleMultiSelectPanel();
                        wait.until(driver -> isMultiSelectSelectionApplied(multiSelectLocator, placeholder));
                        System.out.println("Selected " + fieldName + ": " + text);
                        return text;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        for (WebElement option : options) {
            try {
                String text = option.getText().trim();
                if (!text.isEmpty()
                        && !text.equalsIgnoreCase("Select All")
                        && !text.equalsIgnoreCase("All")) {
                    elementUtils.doClickWeBElement(option);
                    Thread.sleep(400);
                    closeVisibleMultiSelectPanel();
                    wait.until(driver -> isMultiSelectSelectionApplied(multiSelectLocator, placeholder));
                    System.out.println("Selected fallback " + fieldName + ": " + text);
                    return text;
                }
            } catch (Exception ignored) {
            }
        }

        closeVisibleMultiSelectPanel();
        throw new IllegalStateException(
                "No selectable option found for " + fieldName + ". Preferred: " + Arrays.toString(preferredOptions));
    }

    private void selectAllFromMultiSelect(By multiSelectLocator, String fieldName, String placeholderText)
            throws InterruptedException {
        if (isMultiSelectSelectionApplied(multiSelectLocator, placeholderText)) {
            System.out.println("Selection already applied for " + fieldName + ".");
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                openMultiSelectPanel(multiSelectLocator);

                WebElement selectAllCheckbox = wait.until(driver -> {
                    WebElement livePanel = getVisibleMultiSelectPanel();
                    return livePanel == null ? null : findHeaderSelectAllCheckbox(livePanel);
                });

                if (selectAllCheckbox == null) {
                    throw new IllegalStateException("Select-all checkbox not visible in " + fieldName + " dropdown");
                }

                if (!isCheckboxChecked(selectAllCheckbox)) {
                    elementUtils.doClickWeBElement(selectAllCheckbox);
                    wait.until(driver -> {
                        WebElement livePanel = getVisibleMultiSelectPanel();
                        if (livePanel == null) {
                            return false;
                        }
                        WebElement liveCheckbox = findHeaderSelectAllCheckbox(livePanel);
                        return liveCheckbox != null && isCheckboxChecked(liveCheckbox);
                    });
                }

                Thread.sleep(400);
                closeVisibleMultiSelectPanel();
                wait.until(driver -> isMultiSelectSelectionApplied(multiSelectLocator, placeholderText));
                System.out.println("Selected all " + fieldName + " options.");
                return;

            } catch (Exception e) {
                closeVisibleMultiSelectPanel();
                System.out.println("Could not select all " + fieldName + " on attempt "
                        + attempt + ". Error: " + e.getMessage());
                Thread.sleep(400);
            }
        }

        throw new IllegalStateException("Unable to select all " + fieldName + " options.");
    }

    private WebElement openMultiSelectPanel(By multiSelectLocator) throws InterruptedException {
        closeVisibleMultiSelectPanel();

        WebElement multiSelect = waitForInteractableElement(multiSelectLocator);
        if (multiSelect == null) {
            throw new IllegalStateException("Multiselect is not interactable: " + multiSelectLocator);
        }

        WebElement clickTarget = findMultiSelectOpenTarget(multiSelect);
        elementUtils.doClickWeBElement(clickTarget != null ? clickTarget : multiSelect);

        return wait.until(driver -> getVisibleMultiSelectPanel());
    }

    private WebElement waitForVisibleElement(By locator) {
        return wait.until(driver -> findVisibleElement(locator));
    }

    private WebElement waitForInteractableElement(By locator) {
        return wait.until(driver -> {
            WebElement element = findVisibleElement(locator);
            if (element == null) {
                return null;
            }
            return isElementInteractable(element) ? element : null;
        });
    }

    private WebElement findVisibleElement(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        for (WebElement element : elements) {
            try {
                if (element.isDisplayed()) {
                    return element;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findMultiSelectOpenTarget(WebElement multiSelect) {
        List<WebElement> openTargets = multiSelect.findElements(By.xpath(
                ".//div[contains(@class,'p-multiselect-trigger')]"
                        + " | .//div[contains(@class,'p-multiselect-label-container')]"
                        + " | .//div[contains(@class,'p-multiselect-label')]"));

        for (WebElement openTarget : openTargets) {
            try {
                if (openTarget.isDisplayed()) {
                    return openTarget;
                }
            } catch (Exception ignored) {
            }
        }

        return multiSelect;
    }

    private WebElement getVisibleMultiSelectPanel() {
        List<WebElement> panels = driver.findElements(activeMultiSelectPanel);
        for (int index = panels.size() - 1; index >= 0; index--) {
            WebElement panel = panels.get(index);
            try {
                if (panel.isDisplayed()) {
                    return panel;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findHeaderSelectAllCheckbox(WebElement panel) {
        List<WebElement> checkboxes = panel.findElements(By.xpath(
                ".//div[contains(@class,'p-multiselect-header')]//*[@role='checkbox']"));
        for (WebElement checkbox : checkboxes) {
            try {
                if (checkbox.isDisplayed()) {
                    return checkbox;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private boolean isCheckboxChecked(WebElement checkbox) {
        try {
            String ariaChecked = checkbox.getAttribute("aria-checked");
            if ("true".equalsIgnoreCase(ariaChecked)) {
                return true;
            }

            String checkboxClass = checkbox.getAttribute("class");
            return checkboxClass != null && checkboxClass.contains("p-highlight");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isElementInteractable(WebElement element) {
        try {
            if (!element.isDisplayed() || !element.isEnabled()) {
                return false;
            }

            String ariaDisabled = element.getAttribute("aria-disabled");
            if ("true".equalsIgnoreCase(ariaDisabled)) {
                return false;
            }

            String elementClass = element.getAttribute("class");
            return elementClass == null || !elementClass.contains("p-disabled");
        } catch (Exception e) {
            return false;
        }
    }

    private String selectFirstAvailableHierarchyDivisionForFixedAndMobile() throws InterruptedException {
        WebElement divisionControl = waitForVisibleElement(hierarchyDivisionControl);
        if (divisionControl == null) {
            throw new IllegalStateException("Division control is not visible in Organization Hierarchy");
        }

        String controlClass = divisionControl.getAttribute("class");
        if (controlClass != null && controlClass.contains("p-multiselect")) {
            if (!isMultiSelectSelectionApplied(hierarchyDivisionControl, "Select Division")) {
                selectAllFromMultiSelect(hierarchyDivisionControl, "division", "Select Division");
            }
            return "All Divisions";
        }

        String selectedDivision = getSelectedDropdownValue(hierarchyDivisionControl);
        if (selectedDivision.isBlank() || selectedDivision.equalsIgnoreCase("Select Division")) {
            return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(hierarchyDivisionControl);
        }
        return selectedDivision;
    }

    private String getSelectedDropdownValue(By dropdownLocator) {
        try {
            String selectedText = elementUtils.getPrimeNGDropdownSelectedText(dropdownLocator);
            return selectedText == null ? "" : selectedText.trim();
        } catch (Exception e) {
            return "";
        }
    }

    private boolean isMultiSelectSelectionApplied(By multiSelectLocator, String placeholderText) {
        try {
            WebElement multiSelect = waitForVisibleElement(multiSelectLocator);
            if (multiSelect == null) {
                return false;
            }

            List<WebElement> labels = multiSelect.findElements(
                    By.xpath(".//div[contains(@class,'p-multiselect-label')]"));
            for (WebElement label : labels) {
                if (!label.isDisplayed()) {
                    continue;
                }

                String labelText = label.getText() == null ? "" : label.getText().trim();
                String labelClass = label.getAttribute("class");
                boolean isPlaceholder = labelClass != null && labelClass.contains("p-placeholder");

                if (!isPlaceholder
                        && !labelText.isEmpty()
                        && !labelText.equalsIgnoreCase(placeholderText)
                        && !labelText.equalsIgnoreCase("Select")) {
                    return true;
                }

                if (labelText.matches(".*\\d+.*selected.*")) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private void closeVisibleMultiSelectPanel() {
        try {
            List<WebElement> closeButtons = driver.findElements(By.xpath(
                    "//div[contains(@class,'p-multiselect-panel') and not(contains(@style,'display: none'))]"
                            + "//button[contains(@class,'p-multiselect-close')]"));
            for (WebElement closeButton : closeButtons) {
                if (closeButton.isDisplayed()) {
                    elementUtils.doClickWeBElement(closeButton);
                    wait.until(ExpectedConditions.invisibilityOf(closeButton));
                    return;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            elementUtils.pressEscapeKey();
            wait.until(driver -> driver.findElements(activeMultiSelectPanel).isEmpty()
                    || driver.findElements(activeMultiSelectPanel).stream().noneMatch(element -> {
                        try {
                            return element.isDisplayed();
                        } catch (Exception e) {
                            return false;
                        }
                    }));
        } catch (Exception ignored) {
        }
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

    private String resolveBaseUrl() {
        URI currentUri = URI.create(driver.getCurrentUrl());
        StringBuilder baseUrl = new StringBuilder(currentUri.getScheme())
                .append("://")
                .append(currentUri.getHost());
        if (currentUri.getPort() != -1) {
            baseUrl.append(":").append(currentUri.getPort());
        }
        return baseUrl.toString();
    }

    private boolean isVisible(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            for (WebElement element : elements) {
                if (element.isDisplayed()) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("isVisible check failed for locator " + locator + ": " + e.getMessage());
        }
        return false;
    }

    private void waitForAssetsPageReady() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> driver.getCurrentUrl().contains("/asset")
                && !driver.getCurrentUrl().contains("/asset/asset-add")
                && (isVisible(btnAddAsset) || isVisible(firstAssetRow) || isVisible(inputSearchAssets)));
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private void waitForAddAssetFormReady() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> driver.getCurrentUrl().contains("/asset/asset-add")
                && isVisible(inputName)
                && isVisible(dropdownType)
                && isVisible(dropdownTrackingClass));
        waitForInteractableElement(dropdownType);
        waitForInteractableIfVisible(multiSelectGroup);
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private void waitForTypeSelectionToStabilize(String type) {
        wait.until(driver -> type.equalsIgnoreCase(elementUtils.getPrimeNGDropdownSelectedText(dropdownType)));
        elementUtils.waitForDocumentReady();

        if ("Vehicle".equalsIgnoreCase(type)) {
            wait.until(driver -> isVisible(inputVIN) || isVisible(inputFuelEfficiency) || isVisible(dropdownDriver));
        } else if ("Fixed".equalsIgnoreCase(type) || "Mobile".equalsIgnoreCase(type)) {
            wait.until(driver -> isVisible(inputMin) && isVisible(inputMax) && isVisible(inputAddress1));
        }

        waitForInteractableIfVisible(multiSelectGroup);
        waitForInteractableIfVisible(dropdownTrackingClass);
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private void waitForSubmitToComplete() {
        wait.until(driver -> !driver.getCurrentUrl().contains("/asset/asset-add")
                || !isVisible(inputName)
                || isVisible(toastMessage));
        elementUtils.waitForDocumentReady();
        wait.until(driver -> !isVisible(activeDropdownPanel) && !isVisible(activeMultiSelectPanel));
    }

    private void waitForInteractableIfVisible(By locator) {
        if (!isVisible(locator)) {
            return;
        }
        waitForInteractableElement(locator);
    }

    private void waitForHierarchyDivisionIfVisible() {
        By divisionLocator = isVisible(hierarchyDivisionControl) ? hierarchyDivisionControl : dropdownDivision;
        waitForInteractableIfVisible(divisionLocator);
    }
}