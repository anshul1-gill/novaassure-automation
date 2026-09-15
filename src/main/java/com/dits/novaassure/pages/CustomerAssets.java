package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;

public class CustomerAssets extends CustomerAssetsBase {

    private static final String NO_RESULTS_FRAGMENT = "no result";
    private final CustomerAssetsListing listing;

    // ─── Asset Details ───────────────────────────────────────────────────────────
    private final By inputName = By.xpath("//input[@id='field-0']");
    private final By dropdownType = By.xpath(
            "//label[contains(normalize-space(),'Type')]/parent::div"
                    + "//*[contains(@class,'p-dropdown') and contains(@class,'p-component')][1]"
                    + " | //label[contains(normalize-space(),'Type')]/following-sibling::p-dropdown"
                    + "//*[contains(@class,'p-dropdown') and contains(@class,'p-component')][1]");
    private final By dropdownTrackingClass = By.xpath(
            "//label[contains(text(),'Tracking Class')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Tracking Class')]/parent::div//p-dropdown");
    private final By multiSelectGroup = By.xpath(
            "//p-multiselect[@id='field-9']"
                    + " | //label[contains(normalize-space(),'Group') or contains(normalize-space(),'Groups')]"
                    + "/following::p-multiselect[1]");

    private final By multiSelectDevices = By.xpath(
            "//label[contains(normalize-space(),'Devices')]/following::p-multiselect[1]");

    private final By visibleMultiSelectPanel = By.xpath(
            "//div[contains(@class,'p-multiselect-panel')"
                    + "      and not(contains(@style,'display: none'))"
                    + "      and not(contains(@style,'display:none'))]");

    private final By panelHeaderCheckboxBox = By.xpath(
            ".//div[contains(@class,'p-multiselect-header')]"
                    + "//div[@role='checkbox' and contains(@class,'p-checkbox-box')]");
    private static final By MULTISELECT_TRIGGER = By.xpath(
            ".//div[contains(@class,'p-multiselect-trigger')]"
                    + " | .//span[contains(@class,'p-multiselect-trigger-icon')]");

    private final By inputOdometer = By.xpath(
            "//input[@id='field-10']"
                    + " | //label[contains(normalize-space(),'Odometer')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(normalize-space(),'Odometer')]/parent::div//input[not(@type='hidden')]");
    private final By inputSerial = By.xpath("//input[@id='field-11']");
    private final By inputAccountId = By.xpath(
            "//input[@id='field-12']"
                    + " | //label[contains(normalize-space(),'Account ID')]/following-sibling::input"
                    + " | //label[contains(normalize-space(),'Account ID')]/parent::div//input[not(@type='hidden')]");
    private final By inputDescription = By.xpath(
            "//textarea[contains(@class,'rounded')]"
                    + " | //label[contains(text(),'Description')]/following-sibling::textarea"
                    + " | //label[contains(text(),'Description')]/parent::div//textarea");
    private final By dropdownDriver = By.xpath(
            "//label[contains(text(),'Driver')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Driver')]/parent::div//p-dropdown"
                    + " | //label[contains(text(),'Driver')]/parent::div//*[contains(@class,'p-dropdown')]");
    private final By inputVIN = By.xpath("//input[@id='field-17']");
    private final By inputOperator = By.xpath("//input[@id='field-18']");
    private final By inputYear = By.xpath(
            "//label[contains(normalize-space(),'Year')]/parent::div"
                    + "//input[@type='text' and @autocomplete='off' and contains(@class,'p-inputtext')]"
                    + " | //label[contains(text(),'Year')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(text(),'Year')]/parent::div//p-inputnumber//input");
    private final By inputMake = By.xpath("//input[@id='field-20']");
    private final By inputModel = By.xpath("//input[@id='field-21']");
    private final By inputColor = By.xpath("//input[@id='field-22']");
    private final By inputFuelEfficiency = By.xpath("//input[@id='field-24']");
    private final By dropdownMaintenanceTemplate = By.xpath(
            "//label[contains(text(),'Maintenance Template')]/following-sibling::p-dropdown"
                    + " | //label[contains(text(),'Maintenance Template')]/parent::div//p-dropdown"
                    + " | //label[contains(text(),'Maintenance Template')]/parent::div//*[contains(@class,'p-dropdown')]");

    // ─── Fixed/Mobile only ───────────────────────────────────────────────────────
    private final By inputMin = By.xpath("//input[@id='field-14']");
    private final By inputMax = By.xpath("//input[@id='field-15']");
    private final By inputCountry = By.xpath("//input[@id='field-26']");
    private final By inputState = By.xpath("//input[@id='field-27']");
    private final By inputCity = By.xpath("//input[@id='field-28']");
    private final By inputZipCode = By.xpath(
            "//label[contains(text(),'Zip Code')]/following-sibling::p-inputnumber//input"
                    + " | //label[contains(text(),'Zip Code')]/parent::div//p-inputnumber//input");
    private final By inputZone = By.xpath("//input[@id='field-30']");
    private final By inputLat = By.xpath("//input[@id='field-31']");
    private final By inputLng = By.xpath("//input[@id='field-32']");
    private final By inputAddress1 = By.xpath("//input[@id='field-33']");
    private final By inputAddress2 = By.xpath("//input[@id='field-34']");

    // ─── Custom Fields ─────────────────────────────────────────────────────────
    private final By inputPowerUnitMake = By.xpath("//input[@id='field-35']");
    private final By inputPowerUnitSerial = By.xpath("//input[@id='field-36']");
    private final By inputCustomerName = By.xpath("//input[@id='field-37']");
    private final By inputCompactorMfgr = By.xpath("//input[@id='field-38']");
    private final By inputCustomBusinessUnit = By.xpath("//input[@id='field-39']");
    private final By inputDivisionOrganization = By.xpath("//input[@id='field-40']");
    private final By inputRoute = By.xpath("//input[@id='field-41']");
    private final By inputSize = By.xpath("//input[@id='field-42']");
    private final By inputCustomArea = By.xpath("//input[@id='field-43']");

    // ─── Organisation Hierarchy ──────────────────────────────────────────────────
    private final By dropdownArea = By.xpath(
            "//label[contains(normalize-space(),'Area')]/parent::div//*[contains(@class,'p-dropdown')][1]");
    private final By dropdownBusinessUnit = By.xpath(
            "//label[contains(normalize-space(),'Business Unit')]/parent::div//*[contains(@class,'p-dropdown')][1]");
    private final By dropdownDivision = By.xpath(
            "//label[contains(normalize-space(),'Division')]/parent::div"
                    + "//*[contains(@class,'p-multiselect') and contains(@class,'p-component')][1]");
    private final By hierarchyDivisionControl = By.xpath(
            "(//*[normalize-space()='Organization Hierarchy'])[1]"
                    + "/following::label[contains(normalize-space(),'Division')][1]"
                    + "/parent::div//*[contains(@class,'p-dropdown') or contains(@class,'p-multiselect')][1]");

    // ─── Asset Detail Page — Accordion sections ─────────────────────────────────
    private final By accordionGeneralInfo = By.xpath("//a[@id='p-accordiontab-0']");
    private final By accordionVehicleDetails = By.xpath("//a[@id='p-accordiontab-1']");
    private final By accordionCustomFields = By.xpath("//a[@id='p-accordiontab-2']");

    // ─── Other ───────────────────────────────────────────────────────────────────
    private final By inputAssetImage = By.xpath("//p-fileupload//input[@type='file']");
    private final By btnAdd = By.xpath(
            "//button[.//span[normalize-space()='Add'] and contains(@class,'p-button')]"
                    + " | //button[normalize-space()='Add' and contains(@class,'p-button')]");
    private final By btnEdit = By.xpath("//button[.//span[normalize-space()='Edit']]"
            + " | //span[normalize-space()='Edit']/ancestor::button[1]");
    private final By btnUpdate = By.xpath("//button[.//span[normalize-space()='Update']]"
            + " | //span[normalize-space()='Update']/ancestor::button[1]"
            + " | //button[@type='submit' and normalize-space()='Update']");
    private final By btnDelete = By.xpath("//button[.//span[normalize-space()='Delete']]"
            + " | //span[normalize-space()='Delete']/ancestor::button[1]"
            + " | //button[@title='Delete']");
    private final By confirmYesButton = By.xpath(
            "(//div[contains(@class,'p-dialog') or contains(@class,'p-confirm-dialog') or contains(@class,'p-confirmdialog') or contains(@class,'p-confirmdialog')]"
                    + "//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'"
                    + " or .//span[normalize-space()='Confirm'] or normalize-space()='Confirm'"
                    + " or .//span[normalize-space()='Delete'] or normalize-space()='Delete'])[last()]");
    private final By btnCancel = By.xpath(
            "//button[.//span[normalize-space()='Cancel'] and contains(@class,'p-button-outlined')]"
                    + " | //button[normalize-space()='Cancel']");
    private final By toastMessage = By.xpath(
            "//p-toast//div[contains(@class,'p-toast-message')]"
                    + " | //div[contains(@class,'p-toast')]//div[contains(@class,'p-toast-detail')]");
    private final By activeDropdownPanel = By.xpath(
            "//div[contains(@class,'p-dropdown-panel') and not(contains(@style,'display: none'))]");

    // ════════════════════════════════════════════════════════════════════════════
    // Constructor
    // ════════════════════════════════════════════════════════════════════════════

    public CustomerAssets(WebDriver driver) {
        super(driver);
        this.listing = new CustomerAssetsListing(driver);
    }

    public void navigateToAssets() throws InterruptedException {
        listing.navigateToAssets();
    }

    public void clickAddAsset() throws InterruptedException {
        listing.clickAddAsset();
        waitForAddAssetFormReady();
    }

    public void openFreshAddAssetForm() throws InterruptedException {
        navigateToAssets();
        clickAddAsset();
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Asset Details fields
    // ════════════════════════════════════════════════════════════════════════════

    public void enterName(String name) {
        elementUtils.doSendKeysWithClear(inputName, name);
        log("Entered asset name: " + name);
    }

    public void selectType(String type) throws InterruptedException {
        log("Selecting type: " + type);
        elementUtils.waitForPrimeNGPanelsToClose();
        elementUtils.selectPrimeNGDropdownOption(dropdownType, type);
        waitForTypeSelectionToStabilize(type);
        log("Selected type: " + type);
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
        log("Entered odometer: " + odometer);
    }

    public void enterSerial(String serial) {
        elementUtils.doSendKeysWithClear(inputSerial, serial);
        log("Entered serial: " + serial);
    }

    public void enterAccountId(String accountId) {
        elementUtils.setInputValueWithFallback(inputAccountId, accountId, "account ID");
        log("Entered account ID: " + accountId);
    }

    public void enterDescription(String description) {
        elementUtils.doSendKeysWithClear(inputDescription, description);
        log("Entered description: " + description);
    }

    public void selectDriver(String driverName) throws InterruptedException {
        elementUtils.selectSearchablePrimeNGDropdownOption(dropdownDriver, driverName, driverName);
    }

    public String selectFirstAvailableDriver(String... preferredDrivers) throws InterruptedException {
        return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(dropdownDriver, preferredDrivers);
    }

    public void enterVIN(String vin) {
        elementUtils.doSendKeysWithClear(inputVIN, vin);
        log("Entered VIN: " + vin);
    }

    public void enterOperator(String operator) {
        elementUtils.doSendKeysWithClear(inputOperator, operator);
        log("Entered operator: " + operator);
    }

    public void enterYear(String year) {
        elementUtils.setInputValueWithFallback(inputYear, year, "year");
        log("Entered year: " + year);
    }

    public void enterMake(String make) {
        elementUtils.doSendKeysWithClear(inputMake, make);
        log("Entered make: " + make);
    }

    public void enterModel(String model) {
        elementUtils.doSendKeysWithClear(inputModel, model);
        log("Entered model: " + model);
    }

    public void enterColor(String color) {
        elementUtils.doSendKeysWithClear(inputColor, color);
        log("Entered color: " + color);
    }

    public void enterFuelEfficiency(String mpg) {
        elementUtils.doSendKeysWithClear(inputFuelEfficiency, mpg);
        log("Entered fuel efficiency: " + mpg);
    }

    public void selectGroup(String groupName) throws InterruptedException {
        if (groupName == null || groupName.isBlank()) {
            return;
        }
        log("selectGroup: using stable select-all Group logic (ignoring specific group name). Requested: " + groupName);
        selectAllGroups();
    }

    public String selectFirstAvailableGroup(String... preferredGroups) throws InterruptedException {
        if (trySelectAllGroups()) {
            return "All Groups";
        }
        return "N/A";
    }

    public void selectAllGroups() throws InterruptedException {
        trySelectAllGroups();
    }

    private boolean trySelectAllGroups() throws InterruptedException {
        By groupDropdownTrigger = By.xpath(
                "//label[normalize-space()='Group']/following-sibling::p-multiselect"
                        + "//div[contains(@class,'p-multiselect-trigger')]");
        By groupDropdownTriggerFallback = By.xpath(
                "//label[normalize-space()='Group']/parent::div//p-multiselect"
                        + "//div[contains(@class,'p-multiselect-trigger')]");

        By clickTarget = isVisible(groupDropdownTrigger)
                ? groupDropdownTrigger
                : (isVisible(groupDropdownTriggerFallback) ? groupDropdownTriggerFallback : multiSelectGroup);
        if (!isVisible(clickTarget)) {
            log("Group multiselect not visible — skipping.");
            return false;
        }

        try {
            closeVisiblePanel();

            WebElement trigger = wait.until(ExpectedConditions.elementToBeClickable(clickTarget));
            jsClick(trigger);

            // Wait for overlay (PrimeNG renders it outside the host DOM)
            WebElement panel = wait.until(driver -> getVisiblePanel());
            if (panel == null) {
                log("Group multiselect panel did not open — skipping.");
                return false;
            }
            sleep(350);

            if (panelShowsNoResults(panel)) {
                log("Group shows 'No results found' — skipping and moving to next field.");
                closeVisiblePanel();
                elementUtils.pressTabKey();
                return false;
            }

            By selectAllCheckbox = By.xpath(
                    ".//div[contains(@class,'p-multiselect-header')]//div[@role='checkbox']");
            WebElement checkbox = waitUntilChildVisible(panel, selectAllCheckbox,
                    "Select-all checkbox not found in Group panel header");

            if (!isChecked(checkbox)) {
                jsClick(checkbox);
                wait.until(driver -> {
                    try {
                        WebElement livePanel = getVisiblePanel();
                        if (livePanel == null) {
                            return true;
                        }
                        List<WebElement> boxes = livePanel.findElements(selectAllCheckbox);
                        return !boxes.isEmpty() && isChecked(boxes.get(0));
                    } catch (StaleElementReferenceException e) {
                        return false;
                    }
                });
                sleep(350);
            } else {
                log("Group select-all already checked.");
            }

            closeVisiblePanel();
            waitForMultiSelectFilled(multiSelectGroup, "Group");
            log("Selected all Group successfully.");
            return true;
        } catch (Exception e) {
            closeVisiblePanel();
            log("Group select-all failed — proceeding without Group selection. " + e.getMessage());
            return false;
        }
    }

    public void selectDevice(String deviceName) throws InterruptedException {
        log("selectDevice: selecting all (individual device selection not yet supported).");
        selectAllDevices();
    }

    /** Selects all devices and returns the sentinel "All Devices". */
    public String selectFirstAvailableDevice(String... preferredDevices) throws InterruptedException {
        selectAllDevices();
        return "All Devices";
    }

    /** Clicks select-all in the Device multiselect panel. */
    public void selectAllDevices() throws InterruptedException {
        if (!isVisible(multiSelectDevices)) {
            log("Device multiselect not visible — skipping.");
            return;
        }
        selectAllInMultiSelect(multiSelectDevices, "Devices");
    }

    private void selectAllInMultiSelect(By multiSelectLocator, String fieldName) throws InterruptedException {

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openMultiSelectPanel(multiSelectLocator, fieldName);
                if (panelShowsNoResults(panel)) {
                    log(fieldName + " shows 'No results found' — skipping and moving to next field.");
                    closeVisiblePanel();
                    elementUtils.pressTabKey();
                    return;
                }

                WebElement checkboxBox = waitUntilChildVisible(panel, panelHeaderCheckboxBox,
                        "Select-all checkbox not found in " + fieldName + " panel header");

                if (isChecked(checkboxBox)) {
                    log(fieldName + " select-all already checked.");
                    closeVisiblePanel();
                    return;
                }

                jsClick(checkboxBox);

                wait.until(driver -> {
                    try {
                        WebElement livePanel = getVisiblePanel();
                        if (livePanel == null)
                            return true; // panel closed = done
                        List<WebElement> boxes = livePanel.findElements(panelHeaderCheckboxBox);
                        return !boxes.isEmpty() && isChecked(boxes.get(0));
                    } catch (StaleElementReferenceException e) {
                        return false;
                    }
                });

                sleep(350);

                closeVisiblePanel();

                waitForMultiSelectFilled(multiSelectLocator, fieldName);
                log("Selected all " + fieldName + " successfully.");
                return;

            } catch (Exception e) {
                closeVisiblePanel();
                log("Attempt " + attempt + " failed selecting all " + fieldName + ": " + e.getMessage());
                sleep(500);
            }
        }
        throw new IllegalStateException("Unable to select all " + fieldName + " after 3 attempts.");
    }

    private boolean panelShowsNoResults(WebElement panel) {
        if (panel == null) {
            return false;
        }
        try {
            List<WebElement> messages = panel.findElements(By.xpath(
                    ".//*[contains(@class,'p-multiselect-empty-message') or contains(@class,'p-dropdown-empty-message')]"));
            for (WebElement message : messages) {
                try {
                    if (!message.isDisplayed()) {
                        continue;
                    }
                    String text = message.getText();
                    if (text != null && text.trim().toLowerCase().contains(NO_RESULTS_FRAGMENT)) {
                        return true;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private WebElement openMultiSelectPanel(By multiSelectLocator, String fieldName)
            throws InterruptedException {

        // Dismiss any stray panel first
        closeVisiblePanel();

        WebElement host = waitForVisible(multiSelectLocator,
                "Multiselect host not visible: " + fieldName);

        // Prefer the trigger chevron; fall back to label-container, then host
        WebElement trigger = findFirstVisible(host, MULTISELECT_TRIGGER);
        if (trigger == null) {
            trigger = findFirstVisible(host, By.xpath(
                    ".//div[contains(@class,'p-multiselect-label-container')]"));
        }

        WebElement clickTarget = (trigger != null) ? trigger : host;
        jsClick(clickTarget); // JS click avoids "element not interactable" edge cases

        // Wait for the panel to appear
        WebElement panel = wait.until(driver -> getVisiblePanel());
        if (panel == null) {
            throw new IllegalStateException(
                    "Multiselect panel did not open for: " + fieldName);
        }
        sleep(200); // brief settle for Angular animation
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Panel helpers
    // ════════════════════════════════════════════════════════════════════════════
    private WebElement getVisiblePanel() {
        List<WebElement> panels = driver.findElements(visibleMultiSelectPanel);
        for (int i = panels.size() - 1; i >= 0; i--) {
            try {
                if (panels.get(i).isDisplayed())
                    return panels.get(i);
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private void closeVisiblePanel() {
        try {
            WebElement panel = getVisiblePanel();
            if (panel == null)
                return;

            List<WebElement> closeButtons = panel.findElements(
                    By.xpath(".//button[contains(@class,'p-multiselect-close')]"));

            for (WebElement btn : closeButtons) {
                try {
                    if (btn.isDisplayed()) {
                        jsClick(btn);

                        shortWait.until(driver -> getVisiblePanel() == null);
                        return;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        try {
            elementUtils.pressEscapeKey();
            shortWait.until(driver -> getVisiblePanel() == null);
        } catch (Exception ignored) {
        }
    }

    private void waitForMultiSelectFilled(By multiSelectLocator, String fieldName) {
        WebDriverWait quickWait = new WebDriverWait(driver, Duration.ofSeconds(2));
        try {
            quickWait.until(driver -> {
                try {
                    WebElement host = findFirstVisible(null, multiSelectLocator);
                    if (host == null)
                        return true;
                    List<WebElement> labels = host.findElements(By.xpath(
                            ".//*[contains(@class,'p-multiselect-token-label')"
                                    + "   or contains(@class,'p-multiselect-label')]"));
                    for (WebElement lbl : labels) {
                        try {
                            if (!lbl.isDisplayed())
                                continue;
                            String cls = lbl.getAttribute("class");
                            String text = lbl.getText().trim();
                            boolean isPlaceholder = cls != null && cls.contains("p-placeholder");
                            if (!isPlaceholder && !text.isEmpty()
                                    && !text.equalsIgnoreCase("Select")
                                    && !text.toLowerCase().startsWith("select ")) {
                                return true;
                            }
                            // "N items selected" pattern
                            if (text.matches(".*\\d+.*"))
                                return true;
                        } catch (StaleElementReferenceException e) {
                            return false;
                        }
                    }
                    return false;
                } catch (Exception e) {
                    return false;
                }
            });
        } catch (Exception e) {
            log("waitForMultiSelectFilled timed out for " + fieldName + " — proceeding.");
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Maintenance Template
    // ════════════════════════════════════════════════════════════════════════════

    public void selectMaintenanceTemplate(String templateName) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownMaintenanceTemplate, templateName);
    }

    public String selectFirstAvailableMaintenanceTemplate(String... preferredTemplates) throws InterruptedException {
        return elementUtils.selectFirstAvailablePrimeNGDropdownOption(dropdownMaintenanceTemplate, preferredTemplates);
    }

    public String selectFirstAvailableMaintenanceTemplateIfVisible(String... preferredTemplates)
            throws InterruptedException {
        if (!isVisible(dropdownMaintenanceTemplate)) {
            log("Maintenance Template dropdown not visible — skipping.");
            return "";
        }
        String selected = selectFirstAvailableMaintenanceTemplate(preferredTemplates);
        log("Selected maintenance template: " + selected);
        return selected;
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Fixed / Mobile only
    // ════════════════════════════════════════════════════════════════════════════

    public void enterMin(String min) {
        elementUtils.setInputValueWithFallback(inputMin, min, "min");
        log("Entered min: " + min);
    }

    public void enterMax(String max) {
        elementUtils.setInputValueWithFallback(inputMax, max, "max");
        log("Entered max: " + max);
    }

    public void enterCountry(String country) {
        elementUtils.doSendKeysWithClear(inputCountry, country);
    }

    public void enterState(String state) {
        elementUtils.doSendKeysWithClear(inputState, state);
    }

    public void enterCity(String city) {
        elementUtils.doSendKeysWithClear(inputCity, city);
    }

    public void enterZipCode(String zip) {
        elementUtils.doSendKeysWithClear(inputZipCode, zip);
    }

    public void enterZone(String zone) {
        elementUtils.doSendKeysWithClear(inputZone, zone);
    }

    public void enterLat(String lat) {
        elementUtils.doSendKeysWithClear(inputLat, lat);
    }

    public void enterLng(String lng) {
        elementUtils.doSendKeysWithClear(inputLng, lng);
    }

    public void enterAddress1(String addr) {
        elementUtils.doSendKeysWithClear(inputAddress1, addr);
    }

    public void enterAddress2(String addr) {
        elementUtils.doSendKeysWithClear(inputAddress2, addr);
    }

    public void fillCustomFieldsIfAvailable(
            String powerUnitMake,
            String powerUnitSerial,
            String customerName,
            String compactorMfgr,
            String businessUnit,
            String divisionOrganization,
            String route,
            String size,
            String area) {
        fillCustomFieldsDynamically(
                powerUnitMake,
                powerUnitSerial,
                customerName,
                compactorMfgr,
                businessUnit,
                divisionOrganization,
                route,
                size,
                area);
    }

    /**
     * Fills whatever Custom Fields are present on the form (min 1, max ~10) without
     * hardcoding each field locator. It detects visible inputs/textarea with
     * id='field-XX' where XX >= 35 (Custom Fields section), then fills in order
     * using the provided values.
     */
    public void fillCustomFieldsDynamically(String... values) {
        try {
            expandAccordionIfCollapsed(accordionCustomFields, "Custom Fields");
        } catch (Exception ignored) {
        }

        List<WebElement> customInputs = getVisibleCustomFieldInputs();
        if (customInputs.isEmpty()) {
            log("Custom Fields not visible — skipping.");
            return;
        }

        int filled = 0;
        int valueIndex = 0;
        for (WebElement input : customInputs) {
            String next = null;
            while (valueIndex < (values == null ? 0 : values.length)) {
                String candidate = values[valueIndex++];
                if (candidate != null && !candidate.isBlank()) {
                    next = candidate;
                    break;
                }
            }

            if (next == null) {
                break;
            }

            if (!isInteractable(input)) {
                continue;
            }

            forceSetTextInput(input, next);
            filled++;
        }

        log("Filled Custom Fields dynamically. Found=" + customInputs.size() + ", Filled=" + filled);
    }

    private List<WebElement> getVisibleCustomFieldInputs() {
        List<WebElement> found = new ArrayList<>();
        try {
            List<WebElement> candidates = driver.findElements(
                    By.cssSelector("input[id^='field-'], textarea[id^='field-']"));
            for (WebElement el : candidates) {
                try {
                    if (el == null || !el.isDisplayed()) continue;
                    Integer idx = parseFieldIndex(el.getAttribute("id"));
                    if (idx == null) continue;
                    if (idx < 35) continue; // Custom Fields start at field-35
                    found.add(el);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        found.sort(Comparator.comparingInt(el -> {
            Integer idx = parseFieldIndex(safeAttr(el, "id"));
            return idx == null ? Integer.MAX_VALUE : idx;
        }));
        return found;
    }

    private Integer parseFieldIndex(String id) {
        try {
            if (id == null) return null;
            String trimmed = id.trim();
            if (!trimmed.startsWith("field-")) return null;
            return Integer.parseInt(trimmed.substring("field-".length()));
        } catch (Exception ignored) {
        }
        return null;
    }

    private String safeAttr(WebElement el, String name) {
        try {
            return el.getAttribute(name);
        } catch (Exception ignored) {
        }
        return "";
    }

    private boolean isInteractable(WebElement el) {
        try {
            if (el == null || !el.isDisplayed()) return false;
            if (!el.isEnabled()) return false;
            String disabled = el.getAttribute("disabled");
            if (disabled != null) return false;
            String ariaDisabled = el.getAttribute("aria-disabled");
            return !"true".equalsIgnoreCase(ariaDisabled);
        } catch (Exception ignored) {
        }
        return false;
    }

    private void forceSetTextInput(WebElement input, String value) {
        try {
            elementUtils.scrollToElement(input);
        } catch (Exception ignored) {
        }

        String next = value == null ? "" : value;
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                    input, next);
        } catch (Exception ignored) {
            try {
                input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
                input.sendKeys(Keys.DELETE);
                input.sendKeys(next);
            } catch (Exception ignored2) {
            }
        }

        try {
            input.sendKeys(Keys.TAB);
        } catch (Exception ignored) {
        }
        try {
            sleep(Constants.Waits.BRIEF);
        } catch (Exception ignored) {
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Organisation Hierarchy
    // ════════════════════════════════════════════════════════════════════════════

    public String selectFirstAvailableArea(String... preferred) throws InterruptedException {
        return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(dropdownArea, preferred);
    }

    public String selectFirstAvailableBusinessUnit(String... preferred) throws InterruptedException {
        return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(dropdownBusinessUnit, preferred);
    }

    public String selectFirstAvailableDivision(String... preferred) throws InterruptedException {
        selectAllInMultiSelect(dropdownDivision, "Division");
        return "All Divisions";
    }

    public void selectArea(String area) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownArea, area);
    }

    public void selectBusinessUnit(String businessUnit) throws InterruptedException {
        elementUtils.selectPrimeNGDropdownOption(dropdownBusinessUnit, businessUnit);
    }

    public void selectDivision(String division) throws InterruptedException {
        selectAllInMultiSelect(dropdownDivision, "Division");
    }

    public void selectOrganizationHierarchyIfAvailable() throws InterruptedException {
        selectOrganizationHierarchyIfAvailable(new String[0], new String[0]);
    }

    public void selectOrganizationHierarchyIfAvailable(String[] preferredAreas,
            String[] preferredBusinessUnits) throws InterruptedException {

        if (!isVisible(dropdownArea) && !isVisible(dropdownBusinessUnit) && !isVisible(dropdownDivision)) {
            log("Organization hierarchy section not visible — skipping.");
            return;
        }
        elementUtils.waitForPrimeNGPanelsToClose();

        if (isVisible(dropdownArea)) {
            String v = getDropdownValue(dropdownArea);
            if (v.isBlank() || v.equalsIgnoreCase("Select Area"))
                v = selectFirstAvailableArea(preferredAreas);
            log("Selected area: " + v);
            waitForVisibleIfPresent(dropdownBusinessUnit);
        }

        if (isVisible(dropdownBusinessUnit)) {
            String v = getDropdownValue(dropdownBusinessUnit);
            if (v.isBlank() || v.equalsIgnoreCase("Select Business Unit"))
                v = selectFirstAvailableBusinessUnit(preferredBusinessUnits);
            log("Selected business unit: " + v);
            waitForHierarchyDivisionIfVisible();
        }

        if (isVisible(dropdownDivision)) {
            log("Selected division: " + selectFirstAvailableDivision());
        }
    }

    public void selectOrganizationHierarchyForFixedAndMobileIfAvailable() throws InterruptedException {
        selectOrganizationHierarchyForFixedAndMobileIfAvailable(new String[0], new String[0]);
    }

    public void selectOrganizationHierarchyForFixedAndMobileIfAvailable(String[] preferredAreas,
            String[] preferredBusinessUnits) throws InterruptedException {

        if (!isVisible(dropdownArea) && !isVisible(dropdownBusinessUnit) && !isVisible(hierarchyDivisionControl)) {
            log("Fixed/Mobile hierarchy section not visible — skipping.");
            return;
        }
        elementUtils.waitForPrimeNGPanelsToClose();

        if (isVisible(dropdownArea)) {
            String v = getDropdownValue(dropdownArea);
            if (v.isBlank() || v.equalsIgnoreCase("Select Area"))
                v = selectFirstAvailableArea(preferredAreas);
            log("Selected area (Fixed/Mobile): " + v);
            waitForVisibleIfPresent(dropdownBusinessUnit);
        }

        if (isVisible(dropdownBusinessUnit)) {
            String v = getDropdownValue(dropdownBusinessUnit);
            if (v.isBlank() || v.equalsIgnoreCase("Select Business Unit"))
                v = selectFirstAvailableBusinessUnit(preferredBusinessUnits);
            log("Selected business unit (Fixed/Mobile): " + v);
            waitForHierarchyDivisionIfVisible();
        }

        if (isVisible(hierarchyDivisionControl)) {
            log("Selected division (Fixed/Mobile): " + selectFirstAvailableHierarchyDivisionForFixedAndMobile());
        }
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Image / Buttons
    // ════════════════════════════════════════════════════════════════════════════

    public void uploadAssetImage(String filePath) {
        if (filePath == null || filePath.isEmpty())
            return;
        try {
            driver.findElement(inputAssetImage).sendKeys(filePath);
            sleep(1000);
            log("Asset image uploaded: " + filePath);
        } catch (Exception e) {
            log("uploadAssetImage failed: " + e.getMessage());
        }
    }

    public void clickAddButton() throws InterruptedException {
        waitForAddAssetFormReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        elementUtils.safeClick(btnAdd);
        sleep(2000);
        waitForSubmitToComplete();
        log("Clicked Add button. URL: " + driver.getCurrentUrl());
    }

    public boolean isAssetDetailPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("/asset/assets-detail")
                    && (isVisible(btnEdit) || isVisible(btnDelete));
        } catch (Exception e) {
            return false;
        }
    }

    public void waitForAssetDetailPageReady() {
        wait.until(driver -> driver.getCurrentUrl().contains("/asset/assets-detail")
                || (isVisible(btnEdit) && isVisible(btnDelete)));
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    public void expandAllDetailSections() throws InterruptedException {
        waitForAssetDetailPageReady();
        expandAccordionIfCollapsed(accordionGeneralInfo, "General Information");
        expandAccordionIfCollapsed(accordionVehicleDetails, "Vehicle Details");
        expandAccordionIfCollapsed(accordionCustomFields, "Custom Fields");
        sleep(Constants.Waits.MEDIUM);
        log("Expanded all detail accordion sections.");
    }

    private void expandAccordionIfCollapsed(By accordionLocator, String sectionName) {
        try {
            WebElement tab = driver.findElement(accordionLocator);
            if (!tab.isDisplayed()) {
                log(sectionName + " accordion not visible — skipping.");
                return;
            }
            String ariaExpanded = tab.getAttribute("aria-expanded");
            if (!"true".equalsIgnoreCase(ariaExpanded)) {
                jsClick(tab);
                log("Expanded section: " + sectionName);
            } else {
                log("Section already expanded: " + sectionName);
            }
        } catch (Exception e) {
            log(sectionName + " accordion not found — skipping. " + e.getMessage());
        }
    }

    public void clickEditButton() throws InterruptedException {
        elementUtils.waitForPrimeNGPanelsToClose();
        wait.until(ExpectedConditions.elementToBeClickable(btnEdit));
        elementUtils.safeClick(btnEdit);
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        log("Clicked Edit button. URL: " + driver.getCurrentUrl());
    }

    public void clickUpdateButton() throws InterruptedException {
        elementUtils.waitForPrimeNGPanelsToClose();
        wait.until(ExpectedConditions.presenceOfElementLocated(btnUpdate));

        // Wait briefly for the Update button to become enabled (it can be disabled while validations run).
        try {
            shortWait.until(driver -> !isUpdateButtonDisabled());
        } catch (Exception ignored) {
        }

        if (isUpdateButtonDisabled()) {
            throw new IllegalStateException(
                    "Update button is disabled; cannot submit update. URL: " + driver.getCurrentUrl());
        }

        WebElement updateBtn = null;
        try {
            updateBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(btnUpdate));
            elementUtils.scrollToElement(updateBtn);
            updateBtn.click();
        } catch (Exception clickEx) {
            try {
                if (updateBtn == null) {
                    updateBtn = driver.findElement(btnUpdate);
                }
                elementUtils.scrollToElement(updateBtn);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", updateBtn);
            } catch (Exception jsEx) {
                throw new IllegalStateException(
                        "Failed to click Update button. URL: " + driver.getCurrentUrl() + " | " + jsEx.getMessage(),
                        jsEx);
            }
        }
        sleep(1200);
        waitForSaveToComplete();
        log("Clicked Update button. URL: " + driver.getCurrentUrl());
    }

    public void clickUpdateExpectValidationError() throws InterruptedException {
        elementUtils.waitForPrimeNGPanelsToClose();
        wait.until(ExpectedConditions.presenceOfElementLocated(btnUpdate));

        if (isUpdateButtonDisabled()) {
            log("Update button disabled — treating as validation-blocked update.");
            sleep(Constants.Waits.BRIEF);
            return;
        }

        elementUtils.safeClick(btnUpdate);
        sleep(Constants.Waits.BRIEF);

        // If update succeeded unexpectedly, fail fast (we expected a validation failure).
        if (isAssetDetailPageDisplayed()) {
            throw new IllegalStateException(
                    "Expected validation failure, but Update appears to have succeeded. URL: " + driver.getCurrentUrl());
        }

        try {
            shortWait.until(driver -> hasAnyValidationError() || isToastMessageDisplayed());
        } catch (Exception ignored) {
        }
    }

    public boolean isUpdateButtonDisabled() {
        try {
            WebElement btn = findFirstVisible(null, btnUpdate);
            if (btn == null) {
                return true;
            }

            if (!btn.isEnabled()) {
                return true;
            }

            String disabledAttr = btn.getAttribute("disabled");
            if (disabledAttr != null) {
                return true;
            }

            String ariaDisabled = btn.getAttribute("aria-disabled");
            if ("true".equalsIgnoreCase(ariaDisabled)) {
                return true;
            }

            String cls = btn.getAttribute("class");
            if (cls != null) {
                String lower = cls.toLowerCase();
                if (lower.contains("p-disabled") || lower.contains("disabled")) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public void clickAddExpectValidationError() throws InterruptedException {
        waitForAddAssetFormReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        wait.until(ExpectedConditions.elementToBeClickable(btnAdd));
        elementUtils.safeClick(btnAdd);
        sleep(Constants.Waits.BRIEF);

        if (isAssetDetailPageDisplayed()) {
            throw new IllegalStateException(
                    "Expected validation failure, but Add appears to have succeeded. URL: " + driver.getCurrentUrl());
        }

        try {
            shortWait.until(driver -> hasAnyValidationError() || isToastMessageDisplayed());
        } catch (Exception ignored) {
        }
    }

    public void forceSetName(String value) throws InterruptedException {
        forceSetTextInput(inputName, value);
    }

    public void forceSetAddress1(String value) throws InterruptedException {
        forceSetTextInput(inputAddress1, value);
    }

    public void forceSetZipCode(String value) throws InterruptedException {
        forceSetTextInput(inputZipCode, value);
    }

    public void forceSetLat(String value) throws InterruptedException {
        forceSetTextInput(inputLat, value);
    }

    public void forceSetLng(String value) throws InterruptedException {
        forceSetTextInput(inputLng, value);
    }

    public void forceSetVIN(String value) throws InterruptedException {
        forceSetTextInput(inputVIN, value);
    }

    public void forceSetYear(String value) throws InterruptedException {
        forceSetTextInput(inputYear, value);
    }

    public Integer getNameMaxLength() {
        return getMaxLength(inputName);
    }

    public String getNameValue() {
        return getInputValue(inputName);
    }

    private void forceSetTextInput(By locator, String value) throws InterruptedException {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        try {
            jsClick(input);
        } catch (Exception ignored) {
        }

        try {
            input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
            input.sendKeys(Keys.DELETE);
        } catch (Exception ignored) {
        }

        // Always set value via JS + events (works even when app prevents normal clearing).
        String next = value == null ? "" : value;
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                input, next);

        // Blur to trigger validation
        try {
            input.sendKeys(Keys.TAB);
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private Integer getMaxLength(By locator) {
        try {
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            String raw = el.getAttribute("maxlength");
            if (raw == null || raw.isBlank()) return null;
            return Integer.parseInt(raw.trim());
        } catch (Exception ignored) {
        }
        return null;
    }

    private String getInputValue(By locator) {
        try {
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            String v = el.getAttribute("value");
            return v == null ? "" : v;
        } catch (Exception ignored) {
        }
        return "";
    }

    public boolean hasAnyValidationError() {
        try {
            List<WebElement> errorText = driver.findElements(By.cssSelector(
                    ".p-error, .p-inline-message-error, .p-message-error, .p-inline-message-text"));
            for (WebElement el : errorText) {
                try {
                    if (el.isDisplayed()) {
                        String t = el.getText();
                        if (t != null && !t.trim().isEmpty()) {
                            return true;
                        }
                    }
                } catch (Exception ignored) {
                }
            }

            List<WebElement> ariaInvalid = driver.findElements(By.cssSelector(
                    "input[aria-invalid='true'], textarea[aria-invalid='true'], select[aria-invalid='true']"));
            for (WebElement el : ariaInvalid) {
                try {
                    if (el.isDisplayed()) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }

            List<WebElement> ngInvalidTouched = driver.findElements(By.cssSelector(
                    "input.ng-invalid.ng-touched, textarea.ng-invalid.ng-touched,"
                            + " input.ng-invalid.ng-dirty, textarea.ng-invalid.ng-dirty,"
                            + " .p-invalid"));
            for (WebElement el : ngInvalidTouched) {
                try {
                    if (el.isDisplayed()) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public void clickDeleteButtonAndConfirmIfPresent() throws InterruptedException {
        elementUtils.waitForPrimeNGPanelsToClose();
        wait.until(ExpectedConditions.elementToBeClickable(btnDelete));
        elementUtils.safeClick(btnDelete);
        sleep(300);

        // Browser alert confirm (if any)
        try {
            driver.switchTo().alert().accept();
            log("Accepted browser alert for Delete.");
            elementUtils.waitForDocumentReady();
            return;
        } catch (Exception ignored) {
        }

        // PrimeNG confirm dialog
        try {
            if (isVisible(confirmYesButton)) {
                elementUtils.safeClick(confirmYesButton);
                log("Confirmed Delete in dialog.");
            }
        } catch (Exception ignored) {
        }

        waitForSaveToComplete();
    }

    public void clickCancelButton() throws InterruptedException {
        elementUtils.safeClick(btnCancel);
        listing.waitForAssetsPageReady();
        log("Clicked Cancel button. URL: " + driver.getCurrentUrl());
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Verification / Query
    // ════════════════════════════════════════════════════════════════════════════

    public boolean isAssetListPageDisplayed() {
        return listing.isAssetListPageDisplayed();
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
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getToastMessageText() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage))
                    .getText().trim();
        } catch (Exception e) {
            log("getToastMessageText failed: " + e.getMessage());
            return "";
        }
    }

    public boolean isAssetVisibleInList(String assetName) {
        return listing.isAssetVisibleInList(assetName);
    }

    public void searchAsset(String searchText) throws InterruptedException {
        listing.searchAsset(searchText);
    }

    public int getDisplayedAssetRowCount() {
        return listing.getDisplayedAssetRowCount();
    }

    // ════════════════════════════════════════════════════════════════════════════
    // Listing Page Actions (Active toggle, checkbox select, Actions menu)
    // ════════════════════════════════════════════════════════════════════════════

    public void toggleAssetActiveFromListing(String assetName, boolean confirmYes) throws InterruptedException {
        listing.toggleAssetActiveFromListing(assetName, confirmYes);
    }

    public void selectAssetCheckboxFromListing(String assetName) throws InterruptedException {
        listing.selectAssetCheckboxFromListing(assetName);
    }

    public void selectAssetsForBulkActions(String... assetNames) throws InterruptedException {
        listing.selectAssetsForBulkActions(assetNames);
    }

    public void searchAndSelectAssetsFromListing(String searchText, int minCount) throws InterruptedException {
        listing.searchAndSelectAssetsFromListing(searchText, minCount);
    }

    public void searchAndSelectAllAssetsFromListing(String searchText, int minCount) throws InterruptedException {
        listing.searchAndSelectAllAssetsFromListing(searchText, minCount);
    }

    /**
     * Selects all currently-visible rows via the header select-all checkbox, without
     * applying any search filter. Use this when no filter key is available (e.g., isolated
     * test runs where {@code @BeforeClass} setup has been commented out).
     *
     * @param minCount minimum number of visible rows required before selection
     */
    public void selectAllVisibleAssetsFromListing(int minCount) throws InterruptedException {
        listing.selectAllVisibleAssetsFromListing(minCount);
    }

    public void bulkDeleteAssetsBySearch(String searchText, int minCount) throws InterruptedException {
        listing.bulkDeleteAssetsBySearch(searchText, minCount);
    }

    public void openActionsMenu() throws InterruptedException {
        listing.openActionsMenu();
    }

    public boolean isActionsMenuDisplayed() {
        return listing.isActionsMenuDisplayed();
    }

    public void openViewGroupedAssetsFromActions() throws InterruptedException {
        listing.openViewGroupedAssetsFromActions();
    }

    public void openBulkActionRequestFromActions() throws InterruptedException {
        listing.openBulkActionRequestFromActions();
    }

    public void openBulkActionUploadFromActions() throws InterruptedException {
        listing.openBulkActionUploadFromActions();
    }

    public void bulkUploadFile(String absoluteFilePath) throws InterruptedException {
        listing.bulkUploadFile(absoluteFilePath);
    }

    public void bulkDeleteSelectedAssetsFromActions() throws InterruptedException {
        listing.bulkDeleteSelectedAssetsFromActions();
    }

    public void submitRequestSelectAllNotifyUsers() throws InterruptedException {
        listing.submitRequestSelectAllNotifyUsers();
    }

    public void openAssetRowFromList(String assetName) throws InterruptedException {
        listing.openAssetRowFromList(assetName);
    }

    public void openEditForAsset(String assetName) throws InterruptedException {
        openAssetRowFromList(assetName);
        clickEditButton();
        waitForAddAssetFormReady();
    }

    public void deleteAssetFromList(String assetName) throws InterruptedException {
        openAssetRowFromList(assetName);
        clickDeleteButtonAndConfirmIfPresent();
        navigateToAssets();
        searchAsset(assetName);
        sleep(600);
        if (isAssetVisibleInList(assetName)) {
            throw new IllegalStateException("Asset still visible after delete: " + assetName);
        }
        log("Deleted asset: " + assetName);
    }

    private String getDropdownValue(By locator) {
        try {
            String text = elementUtils.getPrimeNGDropdownSelectedText(locator);
            return text == null ? "" : text.trim();
        } catch (Exception e) {
            return "";
        }
    }

    private String selectFirstAvailableHierarchyDivisionForFixedAndMobile() throws InterruptedException {
        WebElement ctrl = findFirstVisible(null, hierarchyDivisionControl);
        if (ctrl == null)
            throw new IllegalStateException("Division control not visible in Organization Hierarchy");

        String cls = ctrl.getAttribute("class");
        if (cls != null && cls.contains("p-multiselect")) {
            selectAllInMultiSelect(hierarchyDivisionControl, "Division");
            return "All Divisions";
        }
        String selected = getDropdownValue(hierarchyDivisionControl);
        if (selected.isBlank() || selected.equalsIgnoreCase("Select Division")) {
            return elementUtils.selectFirstAvailableSearchablePrimeNGDropdownOption(hierarchyDivisionControl);
        }
        return selected;
    }

    private void waitForAddAssetFormReady() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> driver.getCurrentUrl().contains("/asset/asset-add")
                && isVisible(inputName)
                && isVisible(dropdownType)
                && isVisible(dropdownTrackingClass));
        waitForVisibleIfPresent(dropdownType);
        waitForVisibleIfPresent(multiSelectGroup);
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
        waitForVisibleIfPresent(multiSelectGroup);
        waitForVisibleIfPresent(dropdownTrackingClass);
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private void waitForSubmitToComplete() {
        wait.until(driver -> !driver.getCurrentUrl().contains("/asset/asset-add")
                || !isVisible(inputName)
                || isVisible(toastMessage));
        elementUtils.waitForDocumentReady();
        wait.until(driver -> !isVisible(activeDropdownPanel) && getVisiblePanel() == null);
    }

    private void waitForSaveToComplete() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> isVisible(toastMessage) || isAssetListPageDisplayed() || !isVisible(inputName));
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private void waitForHierarchyDivisionIfVisible() {
        By loc = isVisible(hierarchyDivisionControl) ? hierarchyDivisionControl : dropdownDivision;
        waitForVisibleIfPresent(loc);
    }
}
