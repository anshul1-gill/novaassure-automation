package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

/**
 * Reports Module — Page Object Model
 *
 * ──────────────────────────────────────────────────────
 * PAGE FLOW:
 *   Page 1  /report-category          → Category Listing (9 parent categories)
 *   Page 2  /report-category/parent/child → Sub-Report Listing (Back + "+ Add" per category)
 *   Wizard  /report-category/parent/child → 3-Step "Configure Report" wizard
 *     Step 1: Report Config  — Components, Date Range, Data Source, Time Interval, Items
 *     Step 2: Preview        — Data preview with stats table
 *     Step 3: Finalize       — Report name, description, schedule → Save
 * ──────────────────────────────────────────────────────
 *
 * DESIGN PRINCIPLES (Senior QA / 15 yrs):
 *   • All form fills are data-driven via {@link ReportConfig}
 *   • Locators use ID-first strategy (IDs in HTML are stable)
 *   • Dynamic data (data sources, items) handled generically — first available used if preferred not found
 *   • Date picker reuses exact same pattern as TrackingPage (ngx-daterangepicker + .md-drppicker)
 *   • Multi-strategy fallback for every critical click to avoid flakiness
 *   • Every public method logs its action for traceability
 */
public class Reports {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;

    // ══════════════════════════════════════════════════════════════
    //  INNER CLASS — Report Configuration Data Object
    // ══════════════════════════════════════════════════════════════

    /**
     * Encapsulates all parameters needed to configure a new sub-report in Step 1.
     * Pass an instance of this to {@link #fillReportConfigStep(ReportConfig)}.
     *
     * Data is dynamic by design — data sources and item lists vary by report type
     * and organization. The automation selects the first available option if the
     * preferred value is not found.
     */
    public static class ReportConfig {
        /** Components to enable: any subset of ["Summary", "Table", "Chart", "Map"] */
        public List<String> components;

        /**
         * Preferred data source / data metric name.
         * e.g. "Number of Trips", "Battery Percentage"
         * If null or not found, the first available option is selected.
         */
        public String preferredDataSource;

        /**
         * Preset date range label to click in the ngx-daterangepicker.
         * e.g. "Today", "Yesterday", "Last 7 Days"
         * Defaults to "Today" if null.
         */
        public String dateRangePreset;

        /**
         * Time grain / interval value.
         * e.g. "Hours", "Days", "Weeks", "Month", "Minute"
         * Defaults to "Hours" if null.
         */
        public String timeInterval;

        /**
         * Optional search text to filter the items multiselect.
         * e.g. "LAS6" to filter assets starting with LAS6.
         * If null, no filtering is applied before selecting.
         */
        public String itemSearchText;

        /**
         * Number of items to select from the items multiselect.
         * Minimum 1 (required by the UI).
         */
        public int itemCountToSelect = 1;

        // ── Builder-style convenience factories ──

        public static ReportConfig defaults() {
            ReportConfig c = new ReportConfig();
            c.components         = Arrays.asList("Summary", "Table");
            c.preferredDataSource = null;   // pick first available
            c.dateRangePreset    = "Today";
            c.timeInterval       = "Hours";
            c.itemSearchText     = null;
            c.itemCountToSelect  = 1;
            return c;
        }

        public static ReportConfig with(List<String> components, String dataSource,
                                        String datePreset, String timeInterval,
                                        String itemSearch, int itemCount) {
            ReportConfig c = new ReportConfig();
            c.components          = components;
            c.preferredDataSource = dataSource;
            c.dateRangePreset     = datePreset  != null ? datePreset  : "Today";
            c.timeInterval        = timeInterval != null ? timeInterval : "Hours";
            c.itemSearchText      = itemSearch;
            c.itemCountToSelect   = itemCount > 0 ? itemCount : 1;
            return c;
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Page 1: Category Listing  (/report-category)
    // ══════════════════════════════════════════════════════════════

    private By btnReportsSidebar = By.xpath(
            "//span[normalize-space()='Reports'] | //a[normalize-space()='Reports']");

    private By categoryTableBody = By.xpath(
            "//table//tbody | //div[contains(@class,'p-datatable-tbody')]");

    // All data rows (tr) that carry a category name
    private By allCategoryRows = By.xpath(
            "//table//tbody/tr[.//td] | //div[contains(@class,'p-datatable-tbody')]//tr[.//td]");

    // Row for a given category name
    private By categoryRow(String name) {
        return By.xpath("//tr[.//td[normalize-space()='" + name + "']]");
    }

    // Expand toggle (circle+count button) — first cell of the matching row
    private By expandToggleFor(String name) {
        return By.xpath(
                "//tr[.//td[normalize-space()='" + name + "']]" +
                "/td[1]//*[contains(@class,'expand') or contains(@class,'toggle') " +
                "         or contains(@class,'p-row-toggler') or contains(@class,'chevron')]" +
                " | //tr[.//td[normalize-space()='" + name + "']]/td[1]//button");
    }

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Page 2: Sub-Report Listing (/report-category/parent/child)
    // ══════════════════════════════════════════════════════════════

    // ── Wizard Step 1 confirmation ──
    // After clicking "+" on a category row, the Configure Report wizard opens at
    // /report-category/parent/child. Step 1 shows a Cancel + Next button (no Back).
    // Back button only appears in Steps 2 & 3 of the wizard.
    private By wizardCancelBtn = By.xpath(
            "//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']]");

    private By wizardNextBtn = By.xpath(
            "//button[contains(normalize-space(),'Next') or .//span[normalize-space()='Next']]");

    private By wizardConfigureHeading = By.xpath(
            "//*[contains(normalize-space(),'Configure Report') and (self::h1 or self::h2 or self::h3 or self::div)] | " +
            "//*[contains(normalize-space(),'Report Config') and (contains(@class,'active') or contains(@class,'step'))]");

    // Back button — only present in wizard Step 2 (Preview) and Step 3 (Finalize)
    private By btnBack = By.xpath(
            "//button[.//span[normalize-space()='Back'] or normalize-space()='Back' or " +
            "         .//span[contains(normalize-space(),'Back')]]");

    // "+ Add" button (top-right) — ID-first, then label patterns
    private By btnAddSubReport = By.xpath(
            // PrimeNG p-button-label span (most reliable)
            "//button[.//span[contains(@class,'p-button-label') and " +
            "               (normalize-space()='Add' or normalize-space()='+ Add')]] | " +
            // Fallback: any button whose text contains 'Add' but not 'Back' or 'Cancel'
            "//button[contains(normalize-space(),'Add') " +
            "        and not(contains(normalize-space(),'Back')) " +
            "        and not(contains(normalize-space(),'Cancel'))]");

    private By allChildRows = By.xpath(
            "//table//tbody/tr[.//td] | //div[contains(@class,'p-datatable-tbody')]//tr[.//td]");

    private By childRowByName(String name) {
        return By.xpath(
                "//table//tbody//tr[.//td[normalize-space()='" + name + "']] | " +
                "//div[contains(@class,'p-datatable-tbody')]//tr[.//td[normalize-space()='" + name + "']]");
    }

    // Per-row action buttons in child listing (stable icon-button patterns)
    private By viewBtnFor(String name) {
        return By.xpath("//tr[.//td[normalize-space()='" + name + "']]" +
                "//*[contains(@class,'eye') or contains(@class,'view') or @title='View']");
    }

    private By editBtnFor(String name) {
        return By.xpath("//tr[.//td[normalize-space()='" + name + "']]" +
                "//*[contains(@class,'edit') or contains(@class,'pencil') or contains(@class,'pi-pencil') or @title='Edit']");
    }

    private By deleteBtnFor(String name) {
        return By.xpath("//tr[.//td[normalize-space()='" + name + "']]" +
                "//*[contains(@class,'trash') or contains(@class,'delete') or contains(@class,'pi-trash') or @title='Delete']");
    }

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Wizard Step 1: Report Config (Configure Report)
    // ══════════════════════════════════════════════════════════════

    // Step 1 heading / wizard indicator
    private By step1Indicator = By.xpath(
            "//div[contains(normalize-space(),'Configure Report')] | " +
            "//h2[contains(normalize-space(),'Configure Report')] | " +
            "//*[contains(normalize-space(),'Report Config') and contains(@class,'active')]");

    // Report Components — PrimeNG checkboxes (inputid attributes from HTML)
    private By componentCheckboxBox(String label) {
        return By.xpath(
                // By inputid on hidden input (most stable - IDs are stable)
                "//input[@id='" + label.toLowerCase() + "Checkbox']/following-sibling::div | " +
                // By p-checkbox containing matching label
                "//p-checkbox[.//label[normalize-space()='" + label + "']]//div[contains(@class,'p-checkbox-box')] | " +
                // By label text → sibling p-checkbox
                "//label[normalize-space()='" + label + "']/preceding-sibling::p-checkbox//div[contains(@class,'p-checkbox-box')] | " +
                // By .checkbox-item container
                "//div[contains(@class,'checkbox-item')][.//label[normalize-space()='" + label + "']]" +
                "//div[contains(@class,'p-checkbox-box')]");
    }

    // Date Range picker — ngx-daterangepicker (same as TrackingPage)
    private By dateRangeInput = By.xpath(
            "//app-date-picker[@id='dateRange']//input[@id='input'] | " +
            "//input[@ngxdaterangepickerbootstrap and @placeholder='Select date range'] | " +
            "//span[contains(@class,'ngx-daterangepicker-action')]");

    private By datePickerPanel = By.xpath(
            "//div[contains(@class,'md-drppicker') and not(contains(@style,'display: none'))] | " +
            "//div[contains(@class,'daterangepicker') and not(contains(@style,'display: none'))]");

    private By datePickerOkay = By.xpath(
            "(//button[@type='button' and (normalize-space()='Okay' or normalize-space()='Apply')])[last()]");

    private By datePresetOption(String label) {
        return By.xpath(
                "//div[(contains(@class,'md-drppicker') or contains(@class,'daterangepicker')) and not(contains(@style,'display: none'))]" +
                "//li[normalize-space()='" + label + "'] | " +
                "//div[(contains(@class,'md-drppicker') or contains(@class,'daterangepicker')) and not(contains(@style,'display: none'))]" +
                "//button[normalize-space()='" + label + "']");
    }

    // Data Metric / Data Source — PrimeNG dropdown with id="metricList"
    private By dropdownDataSource = By.xpath(
            "//p-dropdown[@id='metricList'] | //p-dropdown[@formcontrolname='dataSources']");

    // Time Grain / Time Interval — PrimeNG dropdown with id="timeInterval"
    private By dropdownTimeInterval = By.xpath(
            "//p-dropdown[@id='timeInterval'] | //p-dropdown[@formcontrolname='timeInterval']");

    // Select Items — PrimeNG multiselect with id="itemList"
    private By multiSelectItems = By.xpath(
            "//p-multiselect[@id='itemList'] | //p-multiselect[@formcontrolname='entityIds']");

    private By multiSelectFilter = By.xpath(
            "//input[contains(@class,'p-multiselect-filter')]");

    private By multiSelectItemOption = By.xpath(
            "//li[contains(@class,'p-multiselect-item')]");

    // Next → button (Step 1 → Step 2, Step 2 → Step 3)
    private By btnNext = By.xpath(
            "//button[contains(normalize-space(),'Next') or .//span[normalize-space()='Next']]");

    // Cancel button
    private By btnCancel = By.xpath(
            "//button[normalize-space()='Cancel' or .//span[normalize-space()='Cancel']]");

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Wizard Step 2: Preview
    // ══════════════════════════════════════════════════════════════

    private By step2Heading = By.xpath(
            "//*[contains(normalize-space(),'Preview Report') or contains(normalize-space(),'Detailed Report Data')]");

    private By previewSuccessToast = By.xpath(
            "//div[contains(@class,'p-toast-message-success') and " +
            "     contains(normalize-space(),'preview loaded')]");

    private By previewDetailTable = By.xpath(
            "//table//tbody/tr | //div[contains(@class,'p-datatable-tbody')]//tr");

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Wizard Step 3: Finalize
    // ══════════════════════════════════════════════════════════════

    private By step3Heading = By.xpath(
            "//*[contains(normalize-space(),'Finalize')]");

    // Report name input on finalize form (id or formcontrolname)
    private By inputFinalReportName = By.xpath(
            "//input[@id='reportName' or @formcontrolname='reportName' or @id='name' or @formcontrolname='name'] | " +
            "//input[@placeholder='Report Name' or @placeholder='Name']");

    private By inputFinalDescription = By.xpath(
            "//input[@id='description' or @formcontrolname='description'] | " +
            "//textarea[@id='description' or @formcontrolname='description' or @placeholder='Description']");

    // Schedule dropdown or radio group
    private By scheduleDropdown = By.xpath(
            "//p-dropdown[@id='schedule' or @formcontrolname='schedule' or @formcontrolname='scheduleType'] | " +
            "//p-dropdown[contains(@placeholder,'scheduling period') or .//input[@placeholder='Select scheduling period']] | " +
            "//select[@id='schedule']");

    private By btnSaveReport = By.xpath(
            "//button[normalize-space()='Submit' or contains(normalize-space(),'Submit') " +
            "        or normalize-space()='Save' or normalize-space()='Save Report' " +
            "        or normalize-space()='Create' or normalize-space()='Finish' " +
            "        or .//span[normalize-space()='Submit'] or .//span[normalize-space()='Save']]");

    // ══════════════════════════════════════════════════════════════
    //  LOCATORS — Common / Shared
    // ══════════════════════════════════════════════════════════════

    private By toastAny = By.xpath(
            "//div[contains(@class,'p-toast-message')]");

    private By toastSuccess = By.xpath(
            "//div[contains(@class,'p-toast-message-success')]");

    private By loadingSpinner = By.xpath(
            "//div[contains(@class,'p-progress-spinner')] | //p-progressspinner | " +
            "//div[contains(@class,'loading-overlay')]");

    private By confirmYesBtn = By.xpath(
            "//p-confirmdialog//button[.//span[normalize-space()='Yes']] | " +
            "//div[contains(@class,'p-confirm-dialog')]//button[.//span[normalize-space()='Yes']] | " +
            "(//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'])[last()]");

    // ══════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ══════════════════════════════════════════════════════════════

    public Reports(WebDriver driver) {
        this.driver       = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait         = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    // ══════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ══════════════════════════════════════════════════════════════

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void safeClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        try { el.click(); } catch (Exception e) { jsClick(el); }
    }

    private boolean isVisible(By locator, int timeoutSec) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void log(String msg) {
        System.out.println("[Reports] " + msg);
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Page 1: Category Listing
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks "Reports" in the sidebar and waits for the category listing.
     */
    public void navigateToReportsModule() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(btnReportsSidebar));
        safeClick(btnReportsSidebar);
        Thread.sleep(2000);
        waitForLoadingToComplete();
        log("Navigated to Reports. URL: " + driver.getCurrentUrl());
    }

    /**
     * Returns true when the Reports category listing has loaded
     * (the category table body or Back button confirms we're on the right page).
     */
    public boolean isReportsPageLoaded() {
        waitForLoadingToComplete();
        return isVisible(allCategoryRows, 10);
    }

    /**
     * Returns the number of visible category rows (parent-level only).
     */
    public int getCategoryCount() {
        try {
            waitForLoadingToComplete();
            return driver.findElements(allCategoryRows).size();
        } catch (Exception e) { return 0; }
    }

    /**
     * Returns true if a parent category with the given name is visible.
     */
    public boolean isCategoryVisible(String name) {
        return isVisible(categoryRow(name), 5);
    }

    /**
     * Clicks the "+" Action button in the last column of a category row
     * to navigate to /report-category/parent/child.
     * Falls back to clicking the category name cell if the last-cell button fails.
     */
    public void clickActionAddForCategory(String categoryName) throws InterruptedException {
        String urlBefore = driver.getCurrentUrl();
        wait.until(ExpectedConditions.visibilityOfElementLocated(categoryRow(categoryName)));

        // Primary: click the last-cell button (the green "+")
        try {
            By btn = By.xpath(
                "//tr[.//td[normalize-space()='" + categoryName + "']]//td[last()]//button");
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(btn));
            try { el.click(); } catch (Exception e) { jsClick(el); }
        } catch (Exception e) {
            // Fallback: click the row name cell itself
            log("Last-cell button not found — clicking category name cell.");
            By nameCell = By.xpath(
                "//tr[.//td[normalize-space()='" + categoryName + "']]" +
                "//td[normalize-space()='" + categoryName + "']");
            safeClick(nameCell);
        }

        Thread.sleep(2000);
        waitForLoadingToComplete();
        log("Category click → URL: " + driver.getCurrentUrl() + " (was: " + urlBefore + ")");
    }

    /**
     * Clicks the expand toggle (circle+count) on a category row to reveal
     * sub-reports inline in the parent listing.
     */
    public void expandCategory(String categoryName) throws InterruptedException {
        try {
            safeClick(expandToggleFor(categoryName));
            Thread.sleep(1500);
            log("Expanded category: " + categoryName);
        } catch (Exception e) {
            log("Expand toggle not found for '" + categoryName + "': " + e.getMessage().split("\n")[0]);
        }
    }

    /**
     * Returns true if a sub-report name is visible inline under a parent category
     * after calling {@link #expandCategory(String)}.
     */
    public boolean isSubReportVisibleInParent(String subName) {
        try {
            By loc = By.xpath("//td[normalize-space()='" + subName + "']");
            return isVisible(loc, 5);
        } catch (Exception e) { return false; }
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Page 2: Sub-Report Listing
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns true when the Configure Report wizard (Step 1) has loaded.
     *
     * IMPORTANT: Clicking "+" on a parent category row directly opens the
     * 3-step wizard at /report-category/parent/child — there is NO intermediate
     * child listing page. Step 1 shows Cancel + Next buttons (no Back button).
     *
     * Checks (in order of reliability):
     *   1. Next button (always present in wizard)
     *   2. Cancel button (present in Step 1)
     *   3. "Configure Report" heading
     */
    public boolean isChildListingLoaded() {
        return isWizardStep1Loaded();
    }

    /**
     * Named alias for isChildListingLoaded() — checks for wizard Step 1.
     */
    public boolean isWizardStep1Loaded() {
        // Primary: Next button is always present in Step 1
        if (isVisible(wizardNextBtn, 8)) {
            log("Wizard Step 1 confirmed via Next button.");
            return true;
        }
        // Fallback: Cancel button
        if (isVisible(wizardCancelBtn, 3)) {
            log("Wizard Step 1 confirmed via Cancel button.");
            return true;
        }
        // Fallback: heading text
        if (isVisible(wizardConfigureHeading, 3)) {
            log("Wizard Step 1 confirmed via Configure Report heading.");
            return true;
        }
        log("Wizard Step 1 NOT detected. URL: " + driver.getCurrentUrl());
        return false;
    }

    /**
     * Returns the number of sub-report rows in the child listing.
     */
    public int getChildReportCount() {
        try {
            waitForLoadingToComplete();
            return driver.findElements(allChildRows).size();
        } catch (Exception e) { return 0; }
    }

    /**
     * Returns true if a sub-report with the given name exists in the child listing.
     */
    public boolean isReportInChildListing(String name) {
        return isVisible(childRowByName(name), 8);
    }

    /**
     * Clicks the Back button to return to the category listing.
     */
    public void clickBack() throws InterruptedException {
        safeClick(btnBack);
        Thread.sleep(2000);
        waitForLoadingToComplete();
        log("Clicked Back. URL: " + driver.getCurrentUrl());
    }

    /**
     * Clicks "+ Add" on the child listing page to open the 3-step wizard.
     * Uses multi-strategy fallback for robustness.
     */
    public void clickAddSubReport() throws InterruptedException {
        log("Current URL before '+ Add': " + driver.getCurrentUrl());

        // Strategy 1: p-button-label span text = 'Add' or '+ Add'
        try {
            By s1 = By.xpath(
                "//button[.//span[contains(@class,'p-button-label') and " +
                "(normalize-space()='Add' or normalize-space()='+ Add')]]");
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(s1));
            log("'+ Add' button text: '" + btn.getText().trim() + "'");
            try { btn.click(); } catch (Exception e) { jsClick(btn); }
            Thread.sleep(1500);
            log("Clicked '+ Add' via strategy 1.");
            return;
        } catch (Exception e) {
            log("Strategy 1 failed: " + e.getMessage().split("\n")[0]);
        }

        // Strategy 2: any button containing 'Add' but not 'Back' or 'Cancel'
        try {
            By s2 = By.xpath(
                "//button[contains(normalize-space(),'Add') " +
                "        and not(contains(normalize-space(),'Back')) " +
                "        and not(contains(normalize-space(),'Cancel'))]");
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(s2));
            log("Strategy 2 matched: '" + btn.getText().trim() + "'");
            try { btn.click(); } catch (Exception e) { jsClick(btn); }
            Thread.sleep(1500);
            log("Clicked '+ Add' via strategy 2.");
            return;
        } catch (Exception e) {
            log("Strategy 2 failed: " + e.getMessage().split("\n")[0]);
        }

        throw new RuntimeException("[Reports] Could not find '+ Add' button. URL: " + driver.getCurrentUrl());
    }

    /**
     * Clicks the edit (pencil) icon for the given sub-report in the child listing.
     */
    public void clickEditReport(String name) throws InterruptedException {
        safeClick(editBtnFor(name));
        Thread.sleep(1500);
        log("Clicked Edit for: " + name);
    }

    /**
     * Clicks the LAST edit (pencil) button in the child report listing.
     * Uses the user-specified XPath: (//button[.//span[contains(@class,'pi-pencil')]])[last()]
     * This targets the most recently created / last visible report row.
     */
    public void clickEditLastReport() throws InterruptedException {
        By lastPencil = By.xpath(
                "(//button[.//span[contains(@class,'pi-pencil')]])[last()]");
        log("Clicking last pencil (edit) button in listing.");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(lastPencil));
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
        Thread.sleep(2000);
        waitForLoadingToComplete();
        log("Clicked last pencil button. URL: " + driver.getCurrentUrl());
    }

    /**
     * In the edit wizard (Step 1 pre-filled), changes ONLY the Data Source / Metric
     * to the specified value, then advances through all 3 wizard steps and saves.
     *
     * Assumptions:
     *  • The wizard opens at Step 1 (Configure Report) with existing values pre-filled.
     *  • Only the data source needs to change; all other Step-1 fields keep their values.
     *  • Step 3 (Finalize) retains the existing report name and description.
     *
     * @param dataSource The exact label of the data source to select (e.g. "Battery Percentage").
     */
    public void editAndChangeDataSource(String dataSource) throws InterruptedException {
        log("Edit wizard — changing data source to: " + dataSource);

        // Step 1: Change the Data Source / Metric only
        selectDataSource(dataSource);
        Thread.sleep(500);

        // Advance to Step 2 (Preview)
        clickNextFromConfig();
        Thread.sleep(1500);
        waitForLoadingToComplete();

        // Advance to Step 3 (Finalize) — name/description already populated
        clickNextFromPreview();
        Thread.sleep(1000);

        // Submit / Save
        clickSaveReport();
        log("Edit wizard — saved with data source: " + dataSource);
    }

    /**
     * Clicks the delete (trash) icon for the given sub-report in the child listing.
     */
    public void clickDeleteReport(String name) throws InterruptedException {
        safeClick(deleteBtnFor(name));
        Thread.sleep(1000);
        log("Clicked Delete for: " + name);
    }

    /**
     * Confirms a deletion dialog (browser alert or PrimeNG confirm dialog).
     */
    public void confirmDelete() throws InterruptedException {
        try { driver.switchTo().alert().accept(); Thread.sleep(1000); return; }
        catch (Exception ignored) { }
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(confirmYesBtn));
            try { btn.click(); } catch (Exception e) { jsClick(btn); }
            log("Confirmed delete via dialog.");
            Thread.sleep(2000);
        } catch (Exception e) {
            log("No confirm dialog detected: " + e.getMessage().split("\n")[0]);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Wizard Step 1: Report Config
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns true when the "Configure Report" step 1 form is loaded.
     */
    public boolean isConfigStepLoaded() {
        return isVisible(step1Indicator, 10);
    }

    /**
     * Fills all fields in Step 1 "Configure Report" using the given {@link ReportConfig}.
     *
     * Order:
     *   1. Select Report Components (checkboxes)
     *   2. Set Date Range (ngx-daterangepicker preset)
     *   3. Select Data Metric / Data Source (PrimeNG dropdown)
     *   4. Select Time Grain / Interval (PrimeNG dropdown)
     *   5. Select Items (PrimeNG multiselect)
     */
    public void fillReportConfigStep(ReportConfig config) throws InterruptedException {
        waitForLoadingToComplete();

        // 1. Report Components
        if (config.components != null && !config.components.isEmpty()) {
            for (String comp : config.components) {
                selectComponentIfUnchecked(comp);
            }
        }
        Thread.sleep(500);

        // 2. Date Range — reuse TrackingPage ngx-daterangepicker pattern
        if (config.dateRangePreset != null && !config.dateRangePreset.isBlank()) {
            selectDateRangePreset(config.dateRangePreset);
        }

        // 3. Data Source / Data Metric
        selectDataSource(config.preferredDataSource);
        Thread.sleep(500);

        // 4. Time Interval
        if (config.timeInterval != null && !config.timeInterval.isBlank()) {
            selectTimeInterval(config.timeInterval);
        }
        Thread.sleep(500);

        // 5. Select Items
        selectItems(config.itemSearchText, config.itemCountToSelect);
    }

    /**
     * Selects a Report Component checkbox (Summary / Table / Chart / Map)
     * only if it is not already checked.
     */
    public void selectComponentIfUnchecked(String label) throws InterruptedException {
        try {
            By loc = componentCheckboxBox(label);
            WebElement box = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(loc));
            String cls = box.getAttribute("class");
            boolean checked = cls != null &&
                    (cls.contains("p-checkbox-checked") || cls.contains("p-highlight"));
            if (!checked) {
                try { box.click(); } catch (Exception e) { jsClick(box); }
                Thread.sleep(400);
                log("Selected component: " + label);
            } else {
                log("Component already selected: " + label);
            }
        } catch (Exception e) {
            log("Component checkbox '" + label + "' not found: " + e.getMessage().split("\n")[0]);
        }
    }

    /**
     * Selects a preset date range in the ngx-daterangepicker.
     * Reuses the exact same JS pattern as TrackingPage for consistency.
     *
     * @param preset e.g. "Today", "Yesterday", "Last 7 Days"
     */
    public void selectDateRangePreset(String preset) throws InterruptedException {
        log("Selecting date range preset: " + preset);
        try {
            // Check if picker panel is already open
            boolean pickerOpen = isVisible(datePickerPanel, 2);
            if (!pickerOpen) {
                // Try clicking the calendar icon trigger first
                try {
                    By iconTrigger = By.xpath("//app-date-picker[@id='dateRange']//span[contains(@class,'ngx-daterangepicker-action')] | //span[contains(@class,'ngx-daterangepicker-action') and .//*[contains(@class,'pi-calendar')]]");
                    WebElement icon = wait.until(ExpectedConditions.elementToBeClickable(iconTrigger));
                    try { icon.click(); } catch (Exception e) { jsClick(icon); }
                    Thread.sleep(600);
                    pickerOpen = isVisible(datePickerPanel, 2);
                } catch (Exception e) {
                    log("Calendar icon click failed, trying input field click: " + e.getMessage().split("\n")[0]);
                }
            }

            if (!pickerOpen) {
                // Try clicking the input field itself as a fallback
                try {
                    By inputTrigger = By.xpath("//app-date-picker[@id='dateRange']//input[@id='input']");
                    WebElement input = wait.until(ExpectedConditions.elementToBeClickable(inputTrigger));
                    try { input.click(); } catch (Exception e) { jsClick(input); }
                    Thread.sleep(600);
                    pickerOpen = isVisible(datePickerPanel, 2);
                } catch (Exception e) {
                    log("Input field click failed: " + e.getMessage().split("\n")[0]);
                }
            }

            if (!pickerOpen) {
                log("WARNING: Date picker panel not visible — skipping date range selection.");
                return;
            }

            // Click the preset label in the ranges sidebar
            By presetLoc = datePresetOption(preset);
            WebElement option = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(presetLoc));
            try { option.click(); } catch (Exception e) { jsClick(option); }
            Thread.sleep(500);
            log("Clicked preset: " + preset);

            // Click Okay/Apply if still visible
            if (isVisible(datePickerPanel, 2)) {
                try {
                    WebElement ok = driver.findElement(datePickerOkay);
                    if (ok.isEnabled()) {
                        try { ok.click(); } catch (Exception e) { jsClick(ok); }
                        Thread.sleep(300);
                    }
                } catch (Exception ignored) { }
            }

        } catch (Exception e) {
            log("Date range selection failed: " + e.getMessage());
        }
    }

    /**
     * Selects an option from the Data Metric / Data Source PrimeNG dropdown.
     *
     * When {@code preferredSource} is null → selects the FIRST available option.
     * Reuses ElementUtils' robust click target detection logic.
     */
    public void selectDataSource(String preferredSource) throws InterruptedException {
        log("Selecting data source: " + (preferredSource != null ? preferredSource : "FIRST AVAILABLE"));

        try {
            if (preferredSource != null && !preferredSource.isBlank()) {
                elementUtils.selectPrimeNGDropdownOption(dropdownDataSource, preferredSource);
                log("Data source selected: " + preferredSource);
            } else {
                String selected = elementUtils.selectFirstAvailablePrimeNGDropdownOption(dropdownDataSource);
                log("Data source selected (first available): " + selected);
            }
            Thread.sleep(500);
        } catch (Exception e) {
            log("Dropdown selection via ElementUtils failed: " + e.getMessage());
            // Last-resort fallback logic
            try {
                WebElement dd = wait.until(ExpectedConditions.presenceOfElementLocated(dropdownDataSource));
                // Find inner div or trigger inside p-dropdown
                WebElement trigger = dd.findElement(By.xpath(
                        ".//div[contains(@class,'p-dropdown')] | .//*[contains(@class,'p-dropdown-trigger')]"));
                jsClick(trigger);
                Thread.sleep(600);
                By firstOption = By.xpath("(//ul[contains(@class,'p-dropdown-items')]//li[contains(@class,'p-dropdown-item') and not(contains(@class,'p-disabled'))])[1]");
                WebElement first = wait.until(ExpectedConditions.elementToBeClickable(firstOption));
                log("Fallback selection of first option: " + first.getText());
                jsClick(first);
                Thread.sleep(500);
            } catch (Exception ex) {
                log("Fallback dropdown selection failed completely: " + ex.getMessage());
            }
        }
    }

    /**
     * Selects an option from the Time Grain / Time Interval PrimeNG dropdown.
     * e.g. "Hours", "Days", "Weeks"
     */
    public void selectTimeInterval(String interval) throws InterruptedException {
        log("Selecting time interval: " + interval);
        try {
            elementUtils.selectPrimeNGDropdownOption(dropdownTimeInterval, interval);
            log("Time interval selected: " + interval);
        } catch (Exception e) {
            log("Time interval '" + interval + "' selection failed: " + e.getMessage().split("\n")[0]);
        }
        Thread.sleep(300);
    }

    /**
     * Selects items from the "Select Items" PrimeNG multiselect.
     *
     * @param searchText  Optional text to filter items (e.g. "LAS6"). Pass null to skip filtering.
     * @param countToSelect Number of items to select (minimum 1 required by UI).
     *
     * Generic by design — item lists vary by org and report type.
     */
    public void selectItems(String searchText, int countToSelect) throws InterruptedException {
        log("Selecting " + countToSelect + " item(s)" +
                (searchText != null ? " with filter '" + searchText + "'" : ""));
        try {
            // Open the multiselect
            WebElement ms = wait.until(ExpectedConditions.elementToBeClickable(multiSelectItems));
            try { ms.click(); } catch (Exception e) { jsClick(ms); }
            Thread.sleep(600);

            // Search/filter if requested
            if (searchText != null && !searchText.isBlank()) {
                try {
                    WebElement filter = new WebDriverWait(driver, Duration.ofSeconds(4))
                            .until(ExpectedConditions.elementToBeClickable(multiSelectFilter));
                    filter.clear();
                    filter.sendKeys(searchText);
                    Thread.sleep(500);
                    log("Filter applied: " + searchText);
                } catch (Exception e) {
                    log("Multiselect filter not found — proceeding without filter.");
                }
            }

            // Select the first N visible items
            List<WebElement> items = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(multiSelectItemOption));

            int selected = 0;
            for (WebElement item : items) {
                if (selected >= countToSelect) break;
                if (!item.isDisplayed()) continue;
                String itemText = item.getText().trim();
                // Check if already selected
                String cls = item.getAttribute("class");
                boolean alreadySelected = cls != null && cls.contains("p-highlight");
                if (!alreadySelected) {
                    try { item.click(); } catch (Exception e) { jsClick(item); }
                    Thread.sleep(300);
                    log("Selected item: '" + itemText + "'");
                    selected++;
                }
            }
            log("Total items selected: " + selected);

            // Close multiselect by clicking outside
            try {
                ((JavascriptExecutor) driver).executeScript("document.body.click();");
                Thread.sleep(300);
            } catch (Exception ignored) { }

        } catch (Exception e) {
            log("Item selection failed: " + e.getMessage().split("\n")[0]);
        }
    }

    /**
     * Clicks the "Next →" button to advance from Step 1 → Step 2.
     *
     * The button may be disabled if form validation fails (e.g. Data Source not selected).
     * Uses JS click as fallback in case of interception.
     */
    public void clickNextFromConfig() throws InterruptedException {
        log("Clicking Next (Step 1 → Step 2). Current URL: " + driver.getCurrentUrl());

        // Strategy 1: wait for clickable and click
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.elementToBeClickable(wizardNextBtn));
            log("Next button text: '" + btn.getText().trim() + "' | disabled: " + btn.getAttribute("disabled"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
            Thread.sleep(300);
            try { btn.click(); } catch (Exception e) { jsClick(btn); }
        } catch (Exception e) {
            // Strategy 2: find by presence (not clickable) and JS-click directly
            log("Next button not clickable via WebDriverWait — trying JS click. Error: " + e.getMessage().split("\n")[0]);
            try {
                WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.presenceOfElementLocated(wizardNextBtn));
                String disabledAttr = btn.getAttribute("disabled");
                log("Next button found via presence. disabled attr: " + disabledAttr);
                jsClick(btn);
            } catch (Exception ex) {
                log("Next button not found at all: " + ex.getMessage().split("\n")[0]);
                throw ex;
            }
        }

        Thread.sleep(3000);
        waitForLoadingToComplete();
        log("After Next click. URL: " + driver.getCurrentUrl());
    }

    /**
     * Fills the "Configure Report" step specifically for Custom Reports.
     * This report type does not have a single Data Source dropdown, but rather 4 multiselects.
     */
    public void fillCustomReportConfigStep(ReportConfig config) throws InterruptedException {
        waitForLoadingToComplete();

        // 1. Report Components
        if (config.components != null && !config.components.isEmpty()) {
            for (String comp : config.components) {
                selectComponentIfUnchecked(comp);
            }
        }
        Thread.sleep(500);

        // 2. Date Range
        if (config.dateRangePreset != null && !config.dateRangePreset.isBlank()) {
            selectDateRangePreset(config.dateRangePreset);
        }

        // 3. Time Interval
        if (config.timeInterval != null && !config.timeInterval.isBlank()) {
            selectTimeInterval(config.timeInterval);
        }
        Thread.sleep(500);

        // 4. Custom Criteria (Select items from each multiselect)
        selectMultiSelectByPlaceholder("Select assets", config.itemCountToSelect);
        selectMultiSelectByPlaceholder("Select asset groups", config.itemCountToSelect);
        selectMultiSelectByPlaceholder("Select geofences", config.itemCountToSelect);
        selectMultiSelectByPlaceholder("Select event types", config.itemCountToSelect);
    }

    /**
     * Helper to select items from a PrimeNG multiselect identified by its placeholder text.
     */
    public void selectMultiSelectByPlaceholder(String placeholder, int countToSelect) {
        log("Selecting " + countToSelect + " items for multiselect with placeholder: " + placeholder);
        try {
            // Find the multiselect containing the placeholder text
            By msLoc = By.xpath("//p-multiselect[.//span[contains(text(), '" + placeholder + "')] or .//div[contains(text(), '" + placeholder + "')] or contains(@placeholder, '" + placeholder + "')] | //div[contains(@class,'p-multiselect') and contains(.,'" + placeholder + "')]");
            WebElement ms = wait.until(ExpectedConditions.elementToBeClickable(msLoc));
            try { ms.click(); } catch (Exception e) { jsClick(ms); }
            Thread.sleep(600);

            // Wait for options to appear
            By itemOptionLoc = By.xpath("//li[contains(@class,'p-multiselect-item')]");
            java.util.List<WebElement> items = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(itemOptionLoc));

            int selected = 0;
            for (WebElement item : items) {
                if (selected >= countToSelect) break;
                if (!item.isDisplayed()) continue;
                
                String cls = item.getAttribute("class");
                boolean alreadySelected = cls != null && cls.contains("p-highlight");
                if (!alreadySelected) {
                    try { item.click(); } catch (Exception e) { jsClick(item); }
                    Thread.sleep(300);
                    selected++;
                }
            }
            log("Total items selected for '" + placeholder + "': " + selected);

            // Close multiselect by clicking outside
            try {
                ((JavascriptExecutor) driver).executeScript("document.body.click();");
                Thread.sleep(300);
            } catch (Exception ignored) { }

        } catch (Exception e) {
            log("Failed to select items for " + placeholder + ": " + e.getMessage().split("\n")[0]);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Wizard Step 2: Preview
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns true when the Preview Report step is displayed.
     */
    public boolean isPreviewStepLoaded() {
        return isVisible(step2Heading, 12);
    }

    /**
     * Returns true if the "Report preview loaded successfully" toast is visible.
     */
    public boolean isPreviewSuccessToastVisible() {
        return isVisible(previewSuccessToast, 8);
    }

    /**
     * Returns the number of rows in the Detailed Report Data table on the preview page.
     */
    public int getPreviewDataRowCount() {
        try {
            return driver.findElements(previewDetailTable).size();
        } catch (Exception e) { return 0; }
    }

    /**
     * Clicks "Next →" to advance from Step 2 (Preview) → Step 3 (Finalize).
     */
    public void clickNextFromPreview() throws InterruptedException {
        safeClick(btnNext);
        Thread.sleep(2000);
        waitForLoadingToComplete();
        log("Clicked Next (Step 2 → Step 3).");
    }

    /**
     * Clicks "Back" on the Preview step to return to Step 1 (Config).
     */
    public void clickBackFromPreview() throws InterruptedException {
        safeClick(btnBack);
        Thread.sleep(1500);
        log("Clicked Back on Preview step.");
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Wizard Step 3: Finalize
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns true when the Finalize step is displayed.
     */
    public boolean isFinalizeStepLoaded() {
        return isVisible(step3Heading, 10);
    }

    /**
     * Fills in the final report name on the Finalize step form.
     */
    public void enterFinalReportName(String name) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(inputFinalReportName));
            elementUtils.doSendKeysWithClear(inputFinalReportName, name);
            log("Entered final report name: " + name);
        } catch (Exception e) {
            log("Final report name field not found: " + e.getMessage().split("\n")[0]);
        }
    }

    /**
     * Fills in the description on the Finalize step form.
     */
    public void enterFinalDescription(String description) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(inputFinalDescription));
            elementUtils.doSendKeysWithClear(inputFinalDescription, description);
            log("Entered description: " + description);
        } catch (Exception e) {
            log("Description field not found: " + e.getMessage().split("\n")[0]);
        }
    }

    /**
     * Toggles the "Enable Automated Report" input switch on the Finalize step.
     */
    public void enableAutomatedReport() throws InterruptedException {
        By switchLoc = By.xpath("//div[contains(@class,'p-inputswitch')] | //p-inputswitch");
        WebElement sw = wait.until(ExpectedConditions.elementToBeClickable(switchLoc));
        String cls = sw.getAttribute("class");
        boolean isChecked = cls != null && cls.contains("p-inputswitch-checked");
        if (!isChecked) {
            log("Toggling automated report switch to enabled.");
            try { sw.click(); } catch (Exception e) { jsClick(sw); }
            Thread.sleep(800);
        } else {
            log("Automated report switch is already enabled.");
        }
    }

    /**
     * Selects the scheduling period from the dropdown on the Finalize step.
     * e.g., "Weekly (Monday)", "Daily", "Monthly (Last Day)"
     */
    public void selectSchedulingPeriod(String period) throws InterruptedException {
        log("Selecting scheduling period: " + period);
        try {
            elementUtils.selectPrimeNGDropdownOption(scheduleDropdown, period);
            log("Scheduling period selected via ElementUtils: " + period);
        } catch (Exception e) {
            log("ElementUtils dropdown selection failed: " + e.getMessage() + ". Trying fallback click.");
            try {
                WebElement dd = wait.until(ExpectedConditions.elementToBeClickable(scheduleDropdown));
                jsClick(dd);
                Thread.sleep(600);
                By option = By.xpath("//ul[contains(@class,'p-dropdown-items')]//li[normalize-space()='" + period + "' or contains(normalize-space(),'" + period + "')]");
                WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(option));
                jsClick(opt);
                Thread.sleep(400);
                log("Scheduling period selected via fallback click: " + period);
            } catch (Exception ex) {
                log("Fallback scheduling period selection failed: " + ex.getMessage());
            }
        }
    }

    /**
     * Fills the automated report schedule details (Scheduling Time, Recipients list, and Additional Emails).
     * This is required by the UI when automated reports are enabled to satisfy form validation.
     */
    public void fillAutomatedReportScheduleDetails(String timeText, String recipientSearch, String additionalEmails) throws InterruptedException {
        // 1. Fill Scheduling Time (UTC)
        try {
            By timeInputLoc = By.xpath("//input[@placeholder='Select time'] | //p-calendar//input");
            WebElement timeInput = wait.until(ExpectedConditions.elementToBeClickable(timeInputLoc));
            timeInput.clear();
            timeInput.sendKeys(timeText);
            timeInput.sendKeys(org.openqa.selenium.Keys.TAB);
            Thread.sleep(400);
            log("Entered scheduling time: " + timeText);
        } catch (Exception e) {
            log("Failed to fill scheduling time: " + e.getMessage());
        }

        // 2. Select Recipients (Select from list)
        try {
            By recipientsLoc = By.xpath("//p-multiselect[contains(@placeholder,'recipients') or @formcontrolname='recipientIds']");
            WebElement ms = wait.until(ExpectedConditions.elementToBeClickable(recipientsLoc));
            try { ms.click(); } catch (Exception e) { jsClick(ms); }
            Thread.sleep(800);

            // Select the first visible recipient option
            By optLoc = By.xpath("//li[contains(@class,'p-multiselect-item')][1]");
            WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(optLoc));
            String name = opt.getText().trim();
            try { opt.click(); } catch (Exception e) { jsClick(opt); }
            Thread.sleep(400);
            log("Selected recipient from list: " + name);

            // Close multiselect overlay
            ((JavascriptExecutor) driver).executeScript("document.body.click();");
            Thread.sleep(400);
        } catch (Exception e) {
            log("Failed to select recipient from list, will rely on additional emails: " + e.getMessage());
        }

        // 3. Fill Additional Emails (comma-separated)
        if (additionalEmails != null && !additionalEmails.isBlank()) {
            try {
                By emailsLoc = By.xpath("//textarea[contains(@placeholder,'alice@company.com') or @formcontrolname='additionalEmails']");
                WebElement textarea = wait.until(ExpectedConditions.visibilityOfElementLocated(emailsLoc));
                textarea.clear();
                textarea.sendKeys(additionalEmails);
                log("Entered additional emails: " + additionalEmails);
                Thread.sleep(400);
            } catch (Exception e) {
                log("Failed to fill additional emails: " + e.getMessage());
            }
        }
    }

    /**
     * Clicks the Save / Finish button on the Finalize step to create the report.
     * After this, the browser should redirect back to the child listing page.
     */
    public void clickSaveReport() throws InterruptedException {
        safeClick(btnSaveReport);
        Thread.sleep(3000);
        waitForLoadingToComplete();
        log("Clicked Save Report. URL: " + driver.getCurrentUrl());
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — Toast & Loading
    // ══════════════════════════════════════════════════════════════

    /** Returns true if any toast notification is visible. */
    public boolean isToastVisible() { return isVisible(toastAny, 5); }

    /** Returns true if a success (green) toast is visible. */
    public boolean isSuccessToastVisible() { return isVisible(toastSuccess, 5); }

    /**
     * Waits for any page loading spinner to disappear.
     * Safe to call any time — silently ignores if spinner is not present.
     */
    public void waitForLoadingToComplete() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.invisibilityOfElementLocated(loadingSpinner));
        } catch (Exception ignored) { }
    }

    /** Returns the current browser URL — convenience helper for test assertion messages. */
    public String getCurrentUrl() {
        try { return driver.getCurrentUrl(); } catch (Exception e) { return "unknown"; }
    }
}
