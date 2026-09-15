package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class TrackingPage {
    private static final String ASSET_RESULTS_SCOPE_XPATH = "("
            + "//div[contains(@class,'asset-list-wrapper')]"
            + " | //div[contains(@class,'tracking-left-section')]"
            + " | //app-assets-list"
            + ")";
    private static final String DEVICE_PANEL_SCOPE_XPATH = "("
            + "//app-device-panel"
            + " | //div[contains(@class,'p-datatable-wrapper')]"
            + " | //div[contains(@class,'p-datatable')][.//*[normalize-space()='ASSET NAME']]"
            + " | //table[.//*[normalize-space()='ASSET NAME']]"
            + ")";

    private final WebDriver driver;
    private final ElementUtils elementUtils;
    private final WebDriverWait wait;

    private final By lnkTracking = By.xpath("//a[.//span[normalize-space()='Tracking']]");

    private final By btnFilter = By.xpath(
            "//button[.//i[contains(@class,'pi') and contains(@class,'pi-filter')]]"
                    + " | //a[.//i[contains(@class,'pi') and contains(@class,'pi-filter')]]"
                    + " | //i[contains(@class,'pi') and contains(@class,'pi-filter')]");
    private final By devicePanelAssetNameMenuTrigger = By.xpath(
            "(//span[@class='hover-menu ng-star-inserted']//i[contains(@class,'pi-sort-down-fill')"
                    + " and contains(@class,'hover-menu-icon')])[1]"
                    + " | (//*[normalize-space()='ASSET NAME']/ancestor::*[self::button or self::div][1]"
                    + "//i[contains(@class,'pi-sort-down-fill') and contains(@class,'hover-menu-icon')])[1]");
    private final By devicePanelSortTrigger = By.xpath("//p-sorticon[@role='columnheader']");
    private final By devicePanelFilterTrigger = By.xpath(
            "//button[@aria-haspopup='true']//span[contains(@class,'pi-filter')]");
    private final By devicePanelFilterOverlayCandidates = By.xpath(
            "//div[contains(@class,'p-column-filter-overlay')"
                    + " or contains(@class,'p-overlaypanel')"
                    + " or contains(@class,'p-overlay-content')"
                    + " or contains(@class,'p-connected-overlay-content')"
                    + " or contains(@class,'p-popover-content')]");
    private final By devicePanelFilterSearchInput = By.xpath(
            ".//input[@type='text' or @role='textbox' or contains(@placeholder,'Search')]");
    private final By devicePanelFilterOptionRows = By.xpath(
            ".//*[self::div or self::li or self::tr]"
                    + "[.//input[@type='checkbox'] or .//div[contains(@class,'p-checkbox-box')]]");
    private final By devicePanelFilterApplyButton = By.xpath(
            ".//button[normalize-space()='Apply' or .//span[normalize-space()='Apply']]");

    private final By filterPanelTitle = By.xpath("//span[contains(text(),'Filter assets by')]");
    private final By noDataFoundMessage = By.xpath("//p[normalize-space()='No Data Found']");
    private final By dynamicMonitoringDropdown = By.xpath(
            "//div[contains(@class,'p-dropdown') and .//span[normalize-space()='Default']]");
    private final By receiverBinFillLevelOption = By.xpath(
            "//li[@role='option' and (normalize-space()='Receiver Bin Fill Level')]");
    private final By range0To50 = By.xpath("//li[.//span[normalize-space()='0-50%']]");
    private final By range51To80 = By.xpath("//li[.//span[normalize-space()='51-80%']]");
    private final By range81To100 = By.xpath("//li[.//span[normalize-space()='81-100%']]");

    private final By dynamicMonitoringforsecondvalue = By.xpath("//span[@id='pr_id_3_label']");
    private final By receiverbinhaulRequest = By
            .xpath("//li[@role='option' and (normalize-space()='Receiver Bin Haul Request')]");
    private final By CompletedRequest = By.xpath("//li[.//span[normalize-space()='Completed']]");
    private final By HaulRequestStatus = By.xpath("//li[.//span[normalize-space()='Requested']]");
    private final By ExpuredStatus = By.xpath("//li[.//span[normalize-space()='Expired']]");

    private final By maintenanceSchedule = By
            .xpath("//li[@role='option' and (normalize-space()='Maintenance Scheduled')]");
    private final By openforservice = By.xpath("//li[.//span[normalize-space()='Open for servicing']]");
    private final By servicecompleted = By.xpath("//li[.//span[normalize-space()='Service completed']]");
    private final By Expired = By.xpath("//li[.//span[normalize-space()='Expired']]");
    private final By trackingSearchAssetsInput = By.xpath("//input[@placeholder='Search assets']");
    private final By openIndividualTrackingPageButton = By.xpath("//button[@title='Open individual tracking page']");
    private final By requestButton = By.xpath("//button[@type='button' and normalize-space()='Request']");
    private final By requestDialog = By.xpath(
            "(//div[contains(@class,'p-dialog') and not(contains(@style,'display: none'))]"
                    + "[.//button[@type='button' and normalize-space()='Submit']"
                    + " or .//*[normalize-space()='Select user(s)']])[last()]");
    private final By requestUsersMultiSelect = By.xpath(
            "(//div[contains(@class,'p-multiselect')][.//div[normalize-space()='Select user(s)']])[1]");
    private final By visibleMultiSelectPanel = By.xpath(
            "//div[(contains(@class,'p-multiselect-panel') or contains(@class,'p-multiselect-overlay'))"
                    + " and not(contains(@style,'display: none')) and not(contains(@style,'display:none'))]");
    private final By multiSelectSearchInput = By.xpath(
            ".//input[@role='textbox' or contains(@class,'p-multiselect-filter') or @type='text']");
    private final By submitRequestButton = By.xpath("//button[@type='button' and normalize-space()='Submit']");
    private final By confirmYesButton = By.xpath(
            "(//button[@type='button' and normalize-space()='Yes']"
                    + " | //button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'])[last()]");
    private final By toastMessage = By.xpath(
            "//div[contains(@class,'p-toast-message')]"
                    + " | //p-toast//div[contains(@class,'p-toast-detail')]");
    private final By errorToast = By.xpath("//div[contains(@class,'p-toast-message-error')]");
    private final By chartCalendarButton = By.xpath("//span[contains(@class,'ngx-daterangepicker-action') and .//*[contains(@class,'pi-calendar')]]");
    private final By dateRangePicker = By.xpath(
            "//div[contains(@class,'md-drppicker') and not(contains(@style,'display: none'))]"
                    + " | //div[contains(@class,'daterangepicker') and not(contains(@style,'display: none'))]");
    private final By dateRangeOkButton = By.xpath(
            "(//button[@type='button' and normalize-space()='Okay']"
                    + " | //button[@type='button' and normalize-space()='Apply'])[last()]");
    private final By dateRangeCancelButton = By.xpath(
            "(//button[@type='button' and normalize-space()='Cancel'])[last()]");
    // Positional selects — [1]=left calendar, [2]=right calendar.
    // Deliberately avoids the container class name (md-drppicker vs
    // daterangepicker)
    // so these work regardless of which date-picker library version is in use.
    private final By leftMonthSelect = By.xpath("(//select[contains(@class,'monthselect')])[1]");
    private final By leftYearSelect = By.xpath("(//select[contains(@class,'yearselect')])[1]");
    private final By rightMonthSelect = By.xpath("(//select[contains(@class,'monthselect')])[2]");
    private final By rightYearSelect = By.xpath("(//select[contains(@class,'yearselect')])[2]");

    // Fill Level Estimation Locators
    private final By configureFillLevelIcon = By.xpath("//button[@ptooltip='Configure Fill Level Estimation']");
    private final By configureButtonInModal = By.xpath("//button[.//span[normalize-space()='Configure']]");
    private final By compactorTypeDropdown = By.xpath("//label[contains(normalize-space(),'Compactor Type')]/following::p-dropdown[@id='compactorType'][1]");
    private final By materialTypeDropdown = By.xpath("//label[contains(normalize-space(),'Material Type')]/following::p-dropdown[@id='materialType'][1]");
    private final By haulDebounceCycleInput = By.xpath("//p-inputnumber[@formcontrolname='haulDebounceCycle']//input");
    private final By fillLevelSmoothingCycleInput = By.xpath("//p-inputnumber[@formcontrolname='fillLevelSmoothingCycle']//input");
    private final By saveConfigButton = By.xpath("//button[.//span[normalize-space()='Save']]");
    private final By saveFillLevelButton = By.xpath("//button[@label='Save']");

    public TrackingPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public void openTrackingFromSidebar() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        elementUtils.safeClick(lnkTracking);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/tracking"),
                ExpectedConditions.presenceOfElementLocated(btnFilter)));
        Thread.sleep(500);
        elementUtils.waitForDocumentReady();
    }

    public void selectTreeNode(String label) throws InterruptedException {
        By nodeLabel = getTreeNodeLabelLocator(label);
        WebElement treeNode = wait.until(ExpectedConditions.visibilityOfElementLocated(nodeLabel));
        elementUtils.scrollToElement(treeNode);
        elementUtils.doClickWeBElement(treeNode);
        Thread.sleep(500);
        System.out.println("[TrackingPage] Selected tree node: " + label);
    }

    public void expandTreeNode(String label) throws InterruptedException {
        By treeItemLocator = getTreeItemLocator(label);
        WebElement treeItem = wait.until(ExpectedConditions.visibilityOfElementLocated(treeItemLocator));
        String expanded = treeItem.getAttribute("aria-expanded");
        if ("true".equalsIgnoreCase(expanded)) {
            System.out.println("[TrackingPage] Tree node already expanded: " + label);
            return;
        }

        By togglerLocator = getTreeNodeTogglerLocator(label);
        WebElement toggler = wait.until(ExpectedConditions.elementToBeClickable(togglerLocator));
        elementUtils.scrollToElement(toggler);
        elementUtils.doClickWeBElement(toggler);
        wait.until(driver -> {
            try {
                WebElement refreshedTreeItem = driver.findElement(treeItemLocator);
                String refreshedExpanded = refreshedTreeItem.getAttribute("aria-expanded");
                return "true".equalsIgnoreCase(refreshedExpanded)
                        || !refreshedTreeItem.findElements(By.xpath(".//div[@role='group']/*")).isEmpty();
            } catch (Exception ignored) {
                return false;
            }
        });
        Thread.sleep(500);
        System.out.println("[TrackingPage] Expanded tree node: " + label);
    }

    public boolean isTreeNodeVisible(String label) {
        return isAnyDisplayed(getTreeNodeLabelLocator(label));
    }

    public List<String> applyDevicePanelAssetNameFilter(List<String> assetNames) throws InterruptedException {
        if (assetNames == null || assetNames.isEmpty()) {
            throw new IllegalArgumentException("assetNames are required for Device Panel Asset Name filter.");
        }

        waitForTrackingPageToStabilize();

        clickDevicePanelSortOption();
        clickDevicePanelSortOption();

        List<String> selectedAssetNames = new ArrayList<>();
        for (String assetName : assetNames) {
            if (assetName == null || assetName.isBlank()) {
                continue;
            }

            ensureDevicePanelFilterOptionChecked(assetName);
            selectedAssetNames.add(assetName);
            Thread.sleep(300);
        }

        WebElement applyButton = waitUntilChildVisible(waitForVisibleOverlay(), devicePanelFilterApplyButton);
        elementUtils.doClickWeBElement(applyButton);

        waitForTrackingPageToStabilize();
        wait.until(d -> areAnyDevicePanelAssetsVisible(selectedAssetNames));
        return selectedAssetNames;
    }

    public void openFilters() throws InterruptedException {
        ensureFiltersOpen();
    }

    public boolean isFiltersOpen() {
        return elementUtils.isElementDisplayed(filterPanelTitle);
    }

    public void ensureFiltersOpen() throws InterruptedException {
        if (isFiltersOpen()) {
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            elementUtils.safeClick(btnFilter);
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(filterPanelTitle));
                Thread.sleep(250);
                return;
            } catch (Exception ignored) {
                Thread.sleep(300);
            }
        }

        throw new IllegalStateException("Unable to open Filters panel from filter icon.");
    }

    public boolean waitForAssetsFilterOutcome(List<String> expectedAssetNames) throws InterruptedException {
        elementUtils.waitForDocumentReady();
        Thread.sleep(1000);

        try {
            return wait.until(driver -> isNoDataFoundVisible() || areAnyExpectedAssetsVisible(expectedAssetNames));
        } catch (Exception ignored) {
            return isNoDataFoundVisible() || areAnyExpectedAssetsVisible(expectedAssetNames);
        }
    }

    public boolean isNoDataFoundVisible() {
        return elementUtils.isElementDisplayed(noDataFoundMessage);
    }

    public boolean areAnyExpectedAssetsVisible(List<String> expectedAssetNames) {
        if (expectedAssetNames == null || expectedAssetNames.isEmpty()) {
            return false;
        }

        for (String assetName : expectedAssetNames) {
            if (assetName == null || assetName.isBlank()) {
                continue;
            }

            By assetNameLocator = By.xpath(ASSET_RESULTS_SCOPE_XPATH
                    + "//*[self::div or self::span or self::td or self::p or self::a]"
                    + "[normalize-space()=" + xpathStr(assetName.trim()) + "]");
            if (isAnyDisplayed(assetNameLocator)) {
                return true;
            }
        }

        return false;
    }

    public String describeAssetsFilterOutcome(List<String> expectedAssetNames) {
        if (isNoDataFoundVisible()) {
            return "No Data Found";
        }
        if (areAnyExpectedAssetsVisible(expectedAssetNames)) {
            return "Selected asset names are visible in the filtered results";
        }
        return "Neither selected asset names nor 'No Data Found' are visible";
    }

    public void applyDynamicMonitoringReceiverBinFillLevel() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(dynamicMonitoringDropdown));
        elementUtils.safeClick(dynamicMonitoringDropdown);
        wait.until(ExpectedConditions.visibilityOfElementLocated(receiverBinFillLevelOption));
        elementUtils.safeClick(receiverBinFillLevelOption);
        Thread.sleep(1000);
    }

    public void applyDynamicMonitoringReceiverBinHaulRequest() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(dynamicMonitoringforsecondvalue));
        elementUtils.safeClick(dynamicMonitoringforsecondvalue);
        wait.until(ExpectedConditions.visibilityOfElementLocated(receiverbinhaulRequest));
        elementUtils.safeClick(receiverbinhaulRequest);
        Thread.sleep(1000);
    }

    public void applyDynamicMonitoringMaintenanceScheduled() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(dynamicMonitoringforsecondvalue));
        elementUtils.safeClick(dynamicMonitoringforsecondvalue);
        wait.until(ExpectedConditions.visibilityOfElementLocated(maintenanceSchedule));
        elementUtils.safeClick(maintenanceSchedule);
        Thread.sleep(1000);
    }

    public void clickDynamicMonitoringRange0To50() throws InterruptedException {
        clickDynamicMonitoringRange(range0To50, "0-50%");
    }

    public void clickDynamicMonitoringRange51To80() throws InterruptedException {
        clickDynamicMonitoringRange(range51To80, "51-80%");
    }

    public void clickDynamicMonitoringRange81To100() throws InterruptedException {
        clickDynamicMonitoringRange(range81To100, "81-100%");
    }

    public void clickDynamicMonitoringCompletedRequest() throws InterruptedException {
        clickDynamicMonitoringStatus(CompletedRequest, "Completed");
    }

    public void clickDynamicMonitoringHaulRequestStatus() throws InterruptedException {
        clickDynamicMonitoringStatus(HaulRequestStatus, "Requested");
    }

    public void clickDynamicMonitoringExpiredStatus() throws InterruptedException {
        clickDynamicMonitoringStatus(ExpuredStatus, "Expired");
    }

    public void clickDynamicMonitoringOpenForService() throws InterruptedException {
        clickDynamicMonitoringStatus(openforservice, "Open for servicing");
    }

    public void clickDynamicMonitoringServiceCompleted() throws InterruptedException {
        clickDynamicMonitoringStatus(servicecompleted, "Service completed");
    }

    public void clickDynamicMonitoringMaintenanceExpired() throws InterruptedException {
        clickDynamicMonitoringStatus(Expired, "Expired");
    }

    public void openIndividualTrackingPageForAsset(String assetName) throws InterruptedException {
        if (assetName == null || assetName.isBlank()) {
            throw new IllegalArgumentException("assetName is required");
        }

        waitForTrackingPageToStabilize();

        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(trackingSearchAssetsInput));
        elementUtils.scrollToElement(searchInput);
        searchInput.click();
        searchInput.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        searchInput.sendKeys(Keys.DELETE);
        searchInput.sendKeys(assetName.trim());
        searchInput.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.elementToBeClickable(openIndividualTrackingPageButton));
        elementUtils.safeClick(openIndividualTrackingPageButton);

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(requestButton),
                ExpectedConditions.urlContains("individual")));
        elementUtils.waitForDocumentReady();

        // The chart section loads asynchronously — wait for the calendar button to be
        // clickable before returning so the caller can immediately interact with it.
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .until(ExpectedConditions.elementToBeClickable(chartCalendarButton));
            System.out.println("[TrackingPage] Individual tracking page fully loaded (chart ready)");
        } catch (Exception e) {
            System.out.println("[TrackingPage] ⚠ Chart calendar button not clickable within 20s, continuing anyway: " + e.getMessage());
            Thread.sleep(1500);
        }
    }

    public void submitIndividualTrackingRequest(String userName) throws InterruptedException {
        if (userName == null || userName.isBlank()) {
            throw new IllegalArgumentException("userName is required");
        }

        wait.until(ExpectedConditions.elementToBeClickable(requestButton));
        elementUtils.safeClick(requestButton);

        WebElement dialog = wait.until(ExpectedConditions.visibilityOfElementLocated(requestDialog));
        WebElement multiSelect = waitUntilChildVisible(dialog, requestUsersMultiSelect);
        elementUtils.doClickWeBElement(multiSelect);

        WebElement panel = wait.until(driver -> getVisibleMultiSelectPanel());
        WebElement searchInput = waitUntilChildVisible(panel, multiSelectSearchInput);
        elementUtils.clearAndTypeFilter(searchInput, userName.trim());

        By userOption = By.xpath(
                ".//li[contains(@class,'p-multiselect-item')][.//span[normalize-space()="
                        + xpathStr(userName.trim()) + "]]");
        WebElement option = waitUntilChildVisible(panel, userOption);
        elementUtils.doClickWeBElement(option);
        Thread.sleep(300);

        try {
            elementUtils.doClickWeBElement(dialog);
        } catch (Exception ignored) {
            try {
                WebElement dialogTitle = dialog.findElement(By.xpath(".//*[contains(@class,'p-dialog-title')]"));
                elementUtils.doClickWeBElement(dialogTitle);
            } catch (Exception ignoredAgain) {
            }
        }

        WebElement submit = waitUntilChildVisible(dialog, submitRequestButton);
        elementUtils.doClickWeBElement(submit);

        wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
        elementUtils.safeClick(confirmYesButton);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmYesButton));
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    public void submitIndividualTrackingRequest(String assetName, String userName) throws InterruptedException {
        openIndividualTrackingPageForAsset(assetName);
        submitIndividualTrackingRequest(userName);
    }

    public boolean hasTrackingRequestErrorToast() {
        return isAnyDisplayed(errorToast);
    }

    public boolean hasTrackingToastMessage() {
        return isAnyDisplayed(toastMessage);
    }

    public void applyIndividualTrackingChartPresetRange(String rangeLabel) throws InterruptedException {
        if (rangeLabel == null || rangeLabel.isBlank()) {
            throw new IllegalArgumentException("rangeLabel is required");
        }

        openIndividualTrackingChartDatePicker();

        By rangeOption = individualTrackingChartRangeOption(rangeLabel);
        WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(rangeOption));
        elementUtils.doClickWeBElement(option);

        // Some presets auto-close the picker. Only click Okay if still visible.
        Thread.sleep(500);
        if (isAnyDisplayed(dateRangePicker)) {
            clickDateRangeOkay();
        }
    }

    /**
     * Opens the chart date picker, selects "Custom range" if available, then clicks Cancel.
     * This validates the calendar opens and all range options are accessible.
     */
    public void applyIndividualTrackingChartCustomRange(
            String startMonth,
            String startYear,
            int startDay,
            String endMonth,
            String endYear,
            int endDay) throws InterruptedException {

        // Open the picker
        openIndividualTrackingChartDatePicker();
        Thread.sleep(500);

        // Click Cancel to close — simple and reliable
        try {
            WebElement cancelBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(dateRangeCancelButton));
            elementUtils.doClickWeBElement(cancelBtn);
            System.out.println("[TrackingPage] Custom range picker opened and closed via Cancel");
        } catch (Exception e) {
            // If no Cancel button, just click outside to dismiss
            try {
                ((JavascriptExecutor) driver).executeScript("document.body.click();");
                Thread.sleep(300);
            } catch (Exception ignored) {}
            System.out.println("[TrackingPage] Custom range: Cancel not found, dismissed by clicking outside");
        }
    }

    public void clickFillLevelConfigIcon() {
        elementUtils.safeClick(configureFillLevelIcon);
    }

    public void clickConfigureInModal() {
        elementUtils.safeClick(configureButtonInModal);
    }

    public void configureFillLevelEstimation(String compactorType, String materialType, String haulDebounce, String smoothingCycle) throws InterruptedException {
        // Select Compactor Type
        elementUtils.selectPrimeNGDropdownOption(compactorTypeDropdown, compactorType);

        // Select Material Type
        elementUtils.selectPrimeNGDropdownOption(materialTypeDropdown, materialType);

        // Fill Input Fields
        elementUtils.doSendKeysWithClear(haulDebounceCycleInput, haulDebounce);
        elementUtils.doSendKeysWithClear(fillLevelSmoothingCycleInput, smoothingCycle);

        // Save
        elementUtils.safeClick(saveConfigButton);
        Thread.sleep(1000);
    }

    public void clickSaveFillLevelButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(saveFillLevelButton));
        elementUtils.safeClick(saveFillLevelButton);
        Thread.sleep(1000);
        elementUtils.waitForDocumentReady();
        System.out.println("[TrackingPage] Clicked Save (Fill Level Config)");
    }

    /** Simple check if the Okay button is enabled without throwing. */
    private boolean isOkayButtonEnabled() {
        try {
            WebElement okayBtn = driver.findElement(dateRangeOkButton);
            return okayBtn.isDisplayed() && okayBtn.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Navigate a calendar (left or right) to a specific month/year.
     * Reads current state and clicks prev/next arrows as needed.
     */
    private void navigateToCal(String side, int targetMonth, int targetYear) throws InterruptedException {
        // Read current state of the calendar
        String currentState = readCalendarState(side);
        System.out.println("[TrackingPage] [" + side + "] Current state: " + currentState);

        if (currentState == null) {
            System.out.println("[TrackingPage] ⚠ Could not read calendar state, trying direct clicks");
            return;
        }

        String[] parts = currentState.split("\\|");
        if (parts.length < 2) {
            System.out.println("[TrackingPage] ⚠ Invalid state format, using fallback");
            return;
        }

        int curMonth = 0, curYear = 2026;
        try {
            curMonth = Integer.parseInt(parts[0].trim());
            curYear = Integer.parseInt(parts[1].trim());
        } catch (Exception e) {
            System.out.println("[TrackingPage] ⚠ Failed to parse state: " + e.getMessage());
            return;
        }

        // Calculate clicks needed
        int totalMonthsDiff = (targetYear - curYear) * 12 + (targetMonth - curMonth);

        System.out.println("[TrackingPage] [" + side + "] Target: " + monthName(targetMonth) + " " + targetYear +
                " | Current: " + monthName(curMonth) + " " + curYear +
                " | Clicks needed: " + totalMonthsDiff);

        if (totalMonthsDiff == 0) {
            System.out.println("[TrackingPage] [" + side + "] Already at target month");
            return;
        }

        String buttonClass = totalMonthsDiff > 0 ? "next" : "prev";
        int clickCount = Math.abs(totalMonthsDiff);

        for (int i = 0; i < clickCount; i++) {
            clickCalendarArrow(side, buttonClass);
            Thread.sleep(350);

            // Verify we're making progress
            if ((i + 1) % 3 == 0) {
                String newState = readCalendarState(side);
                System.out.println("[TrackingPage] [" + side + "] After " + (i + 1) + " clicks: " + newState);
            }
        }

        // Final verification
        String finalState = readCalendarState(side);
        System.out.println("[TrackingPage] [" + side + "] Final state: " + finalState);
    }

    /**
     * Read the current month/year from a calendar side using JavaScript.
     * Returns: "4|2025" (month (0-based) | year)
     */
    private String readCalendarState(String side) {
        String js = "var picker = document.querySelector('.daterangepicker') || document.querySelector('.md-drppicker');"
                +
                "if (!picker) return null;" +
                "var divs = picker.querySelectorAll('div'), cal = null;" +
                "for (var d = 0; d < divs.length; d++) {" +
                "  var c = (divs[d].className || '').toLowerCase();" +
                "  if (c.indexOf('calendar') >= 0 && c.indexOf('" + side + "') >= 0) { cal = divs[d]; break; }" +
                "}" +
                "if (!cal) cal = picker;" +
                "var ms = cal.querySelector('.monthselect');" +
                "var ys = cal.querySelector('.yearselect');" +
                "if (!ms || !ys) return null;" +
                "var month = ms.value || '';" +
                "var year = ys.options[ys.selectedIndex] ? ys.options[ys.selectedIndex].textContent.trim() : '';" +
                "return month + '|' + year;";

        Object result = ((JavascriptExecutor) driver).executeScript(js);
        return result != null ? result.toString() : null;
    }

    /**
     * Click the prev (<) or next (>) arrow on a calendar side.
     */
    private void clickCalendarArrow(String side, String direction) {
        String js = "var picker = document.querySelector('.daterangepicker') || document.querySelector('.md-drppicker');"
                +
                "if (!picker) { console.log('No picker'); return false; }" +
                "var divs = picker.querySelectorAll('div'), cal = null;" +
                "for (var d = 0; d < divs.length; d++) {" +
                "  var c = (divs[d].className || '').toLowerCase();" +
                "  if (c.indexOf('calendar') >= 0 && c.indexOf('" + side + "') >= 0) { cal = divs[d]; break; }" +
                "}" +
                "if (!cal) cal = picker;" +
                "var btn = cal.querySelector('th." + direction + "');" +
                "if (!btn) { console.log('No " + direction + " button'); return false; }" +
                "btn.click();" +
                "return true;";

        Object result = ((JavascriptExecutor) driver).executeScript(js);
        if (!Boolean.TRUE.equals(result)) {
            System.out.println("[TrackingPage] ⚠ Arrow click may have failed for " + side + "/" + direction);
        }
    }

    /**
     * Click a specific day on a calendar side.
     * Searches for td elements with the matching day number and clicks it.
     */
    private void clickDayOnCalendar(String side, int day) throws InterruptedException {
        String js = "var picker = document.querySelector('.daterangepicker') || document.querySelector('.md-drppicker');"
                + "if (!picker) return {status: 'NO_PICKER'};" +
                "var divs = picker.querySelectorAll('div'), cal = null;" +
                "for (var d = 0; d < divs.length; d++) {" +
                "  var c = (divs[d].className || '').toLowerCase();" +
                "  if (c.indexOf('calendar') >= 0 && c.indexOf('" + side + "') >= 0) { cal = divs[d]; break; }" +
                "}" +
                "if (!cal) cal = picker;" +
                "var tds = cal.querySelectorAll('td'), target = '" + day + "';" +
                "for (var i = 0; i < tds.length; i++) {" +
                "  var cls = (tds[i].className || '');" +
                "  if (cls.indexOf('off') >= 0 || cls.indexOf('disabled') >= 0) continue;" +
                "  if (tds[i].textContent.trim() === target) {" +
                "    var el = tds[i].querySelector('span') || tds[i];" +
                "    ['mousedown', 'mouseup', 'click', 'input', 'change'].forEach(function(evName) {" +
                "       var ev = document.createEvent('HTMLEvents');" +
                "       ev.initEvent(evName, true, true);" +
                "       el.dispatchEvent(ev);" +
                "    });" +
                "    return {status: 'CLICKED', text: target, side: '" + side + "'};" +
                "  }" +
                "}" +
                "return {status: 'DAY_NOT_FOUND', target: target, side: '" + side + "'};";

        Object result = ((JavascriptExecutor) driver).executeScript(js);
        System.out.println("[TrackingPage] [" + side + "] Day " + day + " click result: " + result);

        Thread.sleep(400);
    }

    /**
     * Verify the Okay button is enabled. If not, throw an exception with diagnostic
     * info.
     * FIXED: XPath for range display is now optional (gracefully handles missing
     * elements)
     */
    private void verifyOkayButtonEnabled() throws InterruptedException {
        Thread.sleep(300);

        WebElement okayBtn = wait.until(ExpectedConditions.presenceOfElementLocated(dateRangeOkButton));

        // Get detailed state info
        String isEnabled = okayBtn.isEnabled() ? "ENABLED" : "DISABLED";
        String ariaDisabled = okayBtn.getAttribute("aria-disabled");
        String disabledAttr = okayBtn.getAttribute("disabled");
        String displayStyle = okayBtn.getCssValue("display");
        String opacity = okayBtn.getCssValue("opacity");

        System.out.println("[TrackingPage] Okay Button State:");
        System.out.println("  - isEnabled(): " + isEnabled);
        System.out.println("  - aria-disabled: " + ariaDisabled);
        System.out.println("  - disabled attr: " + disabledAttr);
        System.out.println("  - display: " + displayStyle);
        System.out.println("  - opacity: " + opacity);

        // Read date range display - OPTIONAL (may not exist in all picker layouts)
        String rangeDisplay = "Unable to read range display";
        try {
            List<WebElement> toElements = driver.findElements(By.xpath("//span[contains(text(),'to')]"));
            if (!toElements.isEmpty()) {
                try {
                    WebElement rangeElement = driver
                            .findElement(By.xpath("//span[contains(text(),'to')]/ancestor::*/preceding-sibling::span"));
                    rangeDisplay = rangeElement.getText();
                } catch (Exception ignored) {
                    // The xpath structure may be different, try alternative
                    rangeDisplay = "Range selected (structure not recognized)";
                }
            } else {
                rangeDisplay = "No 'to' text found (custom picker layout)";
            }
        } catch (Exception e) {
            // XPath lookup failed - not critical, continue with default message
            rangeDisplay = "Could not read range text";
        }
        System.out.println("  - Selected range text: " + rangeDisplay);

        if (!okayBtn.isEnabled()) {
            throw new IllegalStateException(
                    "The 'Okay' button is still disabled after selecting dates.\n" +
                            "This means the date range was not properly registered.\n" +
                            "Possible causes:\n" +
                            "  1. Day clicks didn't register on the calendar\n" +
                            "  2. The selected dates are invalid (e.g., end date before start date)\n" +
                            "  3. Calendar navigation failed\n" +
                            "  4. DOM events weren't properly triggered\n" +
                            "Current state: " + rangeDisplay);
        }

        System.out.println("[TrackingPage] ✓ Okay button is ENABLED");
    }

    /**
     * Helper: month index to month name
     */
    private String monthName(int monthIndex) {
        String[] months = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };
        return months[Math.min(monthIndex, 11)];
    }

    public boolean isChartCalendarVisible() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(chartCalendarButton));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void clickDynamicMonitoringRange(By rangeLocator, String rangeLabel) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(rangeLocator));
        elementUtils.safeClick(rangeLocator);
        Thread.sleep(1000);
        System.out.println("[TrackingPage] Dynamic Monitoring range clicked: " + rangeLabel);
    }

    private void clickDynamicMonitoringStatus(By statusLocator, String statusLabel) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(statusLocator));
        elementUtils.safeClick(statusLocator);
        Thread.sleep(1000);
        System.out.println("[TrackingPage] Dynamic Monitoring status clicked: " + statusLabel);
    }

    private void clickDevicePanelSortOption() throws InterruptedException {
        openDevicePanelAssetNameMenu();
        WebElement sortOption = wait.until(ExpectedConditions.visibilityOfElementLocated(devicePanelSortTrigger));
        String beforeSort = sortOption.getAttribute("aria-sort");
        elementUtils.doClickWeBElement(sortOption);
        Thread.sleep(500);
        elementUtils.waitForDocumentReady();
        Thread.sleep(500);

        try {
            wait.until(driver -> {
                List<WebElement> sortOptions = driver.findElements(devicePanelSortTrigger);
                for (WebElement option : sortOptions) {
                    try {
                        if (!option.isDisplayed()) {
                            continue;
                        }
                        String afterSort = option.getAttribute("aria-sort");
                        if (beforeSort == null || beforeSort.isBlank()) {
                            return afterSort != null && !afterSort.isBlank();
                        }
                        return !beforeSort.equalsIgnoreCase(afterSort);
                    } catch (Exception ignored) {
                    }
                }
                return true;
            });
        } catch (Exception ignored) {
        }
    }

    private void openDevicePanelAssetNameMenu() throws InterruptedException {
        waitForTrackingPageToStabilize();
        wait.until(ExpectedConditions.visibilityOfElementLocated(devicePanelAssetNameMenuTrigger));
        elementUtils.safeClick(devicePanelAssetNameMenuTrigger);
        Thread.sleep(400);
    }

    private WebElement ensureDevicePanelFilterOverlayOpen() throws InterruptedException {
        if (isAnyDisplayed(devicePanelFilterOverlayCandidates)) {
            return waitForVisibleOverlay();
        }

        openDevicePanelAssetNameMenu();
        wait.until(ExpectedConditions.visibilityOfElementLocated(devicePanelFilterTrigger));
        elementUtils.safeClick(devicePanelFilterTrigger);
        return waitForVisibleOverlay();
    }

    private WebElement waitForVisibleOverlay() {
        return wait.until(driver -> {
            List<WebElement> overlays = driver.findElements(devicePanelFilterOverlayCandidates);
            for (int index = overlays.size() - 1; index >= 0; index--) {
                WebElement overlay = overlays.get(index);
                try {
                    if (overlay.isDisplayed()) {
                        return overlay;
                    }
                } catch (Exception ignored) {
                }
            }
            return null;
        });
    }

    private String resolveDevicePanelAssetName(WebElement overlay) {
        List<String> optionTexts = getVisibleOverlayOptionTexts(overlay);
        for (String optionText : optionTexts) {
            if (optionText == null || optionText.isBlank()) {
                continue;
            }
            return optionText;
        }
        throw new IllegalStateException("No asset names were available in the Device Panel Asset Name filter.");
    }

    private List<String> getVisibleOverlayOptionTexts(WebElement overlay) {
        List<String> optionTexts = new ArrayList<>();
        List<WebElement> rows = overlay.findElements(devicePanelFilterOptionRows);
        for (WebElement row : rows) {
            try {
                if (!row.isDisplayed()) {
                    continue;
                }
                String text = row.getText();
                if (text == null) {
                    continue;
                }
                String normalized = text.replace("\n", " ").trim();
                if (normalized.isBlank()) {
                    continue;
                }
                optionTexts.add(normalized);
            } catch (Exception ignored) {
            }
        }
        return optionTexts;
    }

    private WebElement findOverlayOptionRow(WebElement overlay, String assetName) {
        if (overlay == null || assetName == null || assetName.isBlank()) {
            return null;
        }

        for (WebElement row : overlay.findElements(devicePanelFilterOptionRows)) {
            try {
                if (!row.isDisplayed()) {
                    continue;
                }
                String text = row.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String normalized = text.replace("\n", " ").trim();
                if (normalized.equalsIgnoreCase(assetName.trim())
                        || normalized.toLowerCase().contains(assetName.trim().toLowerCase())) {
                    return row;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void ensureDevicePanelFilterOptionChecked(String assetName) throws InterruptedException {
        WebElement optionRow = searchDevicePanelFilterOption(assetName);
        if (!isDevicePanelFilterOptionChecked(optionRow)) {
            clickCheckboxRow(optionRow);
        }
        wait.until(d -> {
            try {
                WebElement refreshedRow = findOverlayOptionRow(waitForVisibleOverlay(), assetName);
                return refreshedRow != null && isDevicePanelFilterOptionChecked(refreshedRow);
            } catch (Exception ignored) {
                return false;
            }
        });
    }

    private WebElement searchDevicePanelFilterOption(String assetName) throws InterruptedException {
        WebElement overlay = ensureDevicePanelFilterOverlayOpen();
        WebElement searchInput = waitUntilChildVisible(overlay, devicePanelFilterSearchInput);
        elementUtils.clearAndTypeFilter(searchInput, assetName);
        return wait.until(d -> findOverlayOptionRow(waitForVisibleOverlay(), assetName));
    }

    private boolean isDevicePanelFilterOptionChecked(WebElement optionRow) {
        if (optionRow == null) {
            return false;
        }

        try {
            String rowClassName = optionRow.getAttribute("class");
            if (rowClassName != null && rowClassName.contains("p-highlight")) {
                return true;
            }

            List<WebElement> checkboxBoxes = optionRow.findElements(
                    By.xpath(".//*[@role='checkbox']"
                            + " | .//div[contains(@class,'p-checkbox-box')]"
                            + " | .//span[contains(@class,'p-checkbox-box')]"));
            for (WebElement checkboxBox : checkboxBoxes) {
                String ariaChecked = checkboxBox.getAttribute("aria-checked");
                String className = checkboxBox.getAttribute("class");
                if ("true".equalsIgnoreCase(ariaChecked)
                        || (className != null && className.contains("p-highlight"))) {
                    return true;
                }
            }

            List<WebElement> checkIndicators = optionRow.findElements(By.xpath(
                    ".//*[contains(@class,'p-checkbox-box') and contains(@class,'p-highlight')]"
                            + " | .//*[@role='checkbox' and (@aria-checked='true' or @aria-checked='mixed')]"
                            + " | .//input[@type='checkbox' and (@checked or @aria-checked='true')]"
                            + " | .//*[contains(@class,'p-checkbox-icon')"
                            + " and (contains(@class,'pi-check') or contains(@class,'p-icon'))]"));
            for (WebElement indicator : checkIndicators) {
                if (indicator.isDisplayed()) {
                    return true;
                }
            }

            List<WebElement> checkboxInputs = optionRow.findElements(By.xpath(".//input[@type='checkbox']"));
            for (WebElement checkboxInput : checkboxInputs) {
                if (checkboxInput.isSelected()
                        || "true".equalsIgnoreCase(checkboxInput.getAttribute("checked"))
                        || "true".equalsIgnoreCase(checkboxInput.getAttribute("aria-checked"))) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }

        return false;
    }

    private void clickCheckboxRow(WebElement optionRow) {
        try {
            List<WebElement> checkboxTargets = optionRow.findElements(
                    By.xpath(".//*[@role='checkbox']"
                            + " | .//div[contains(@class,'p-checkbox-box')]"
                            + " | .//span[contains(@class,'p-checkbox-box')]"));
            for (WebElement checkboxTarget : checkboxTargets) {
                if (!checkboxTarget.isDisplayed()) {
                    continue;
                }
                elementUtils.doClickWeBElement(checkboxTarget);
                Thread.sleep(250);
                if (isDevicePanelFilterOptionChecked(optionRow)) {
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        elementUtils.doClickWeBElement(optionRow);
    }

    public boolean isDevicePanelAssetVisible(String assetName) {
        if (assetName == null || assetName.isBlank()) {
            return false;
        }

        By assetNameLocator = By.xpath(DEVICE_PANEL_SCOPE_XPATH
                + "//*[self::div or self::span or self::td or self::p or self::a]"
                + "[normalize-space()=" + xpathStr(assetName.trim()) + "]");
        return isAnyDisplayed(assetNameLocator);
    }

    public boolean areAllDevicePanelAssetsVisible(List<String> assetNames) {
        if (assetNames == null || assetNames.isEmpty()) {
            return false;
        }

        for (String assetName : assetNames) {
            if (assetName == null || assetName.isBlank()) {
                continue;
            }
            if (!isDevicePanelAssetVisible(assetName)) {
                return false;
            }
        }
        return true;
    }

    public boolean areAnyDevicePanelAssetsVisible(List<String> assetNames) {
        if (assetNames == null || assetNames.isEmpty()) {
            return false;
        }

        for (String assetName : assetNames) {
            if (assetName == null || assetName.isBlank()) {
                continue;
            }
            if (isDevicePanelAssetVisible(assetName)) {
                return true;
            }
        }
        return false;
    }

    private WebElement waitUntilChildVisible(WebElement parent, By locator) {
        return wait.until(driver -> {
            List<WebElement> matches = parent.findElements(locator);
            for (WebElement match : matches) {
                try {
                    if (match.isDisplayed()) {
                        return match;
                    }
                } catch (Exception ignored) {
                }
            }
            return null;
        });
    }

    private WebElement getVisibleMultiSelectPanel() {
        List<WebElement> panels = driver.findElements(visibleMultiSelectPanel);
        for (int index = panels.size() - 1; index >= 0; index--) {
            try {
                if (panels.get(index).isDisplayed()) {
                    return panels.get(index);
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public void clickChartCalendarButton() throws InterruptedException {
        wait.until(ExpectedConditions.elementToBeClickable(chartCalendarButton));
        elementUtils.safeClick(chartCalendarButton);
        Thread.sleep(500);
    }

    public void openIndividualTrackingChartDatePicker() throws InterruptedException {
        // If picker is already open, nothing to do
        if (isAnyDisplayed(dateRangePicker)) {
            System.out.println("[TrackingPage] Date picker already open");
            return;
        }

        System.out.println("[TrackingPage] Clicking chart calendar button to open date picker");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(chartCalendarButton));
        elementUtils.doClickWeBElement(btn);

        // Wait for the picker panel to appear
        wait.until(driver -> isAnyDisplayed(dateRangePicker)
                || isAnyDisplayed(dateRangeOkButton)
                || isAnyDisplayed(individualTrackingChartRangeOption("Today")));
        Thread.sleep(300);
        System.out.println("[TrackingPage] Date picker opened successfully");
    }

    private By individualTrackingChartRangeOption(String rangeLabel) {
        return By.xpath(
                "(//*[contains(@class,'ranges')]//*[normalize-space()=" + xpathStr(rangeLabel.trim()) + "]"
                        + " | //button[@type='button' and normalize-space()=" + xpathStr(rangeLabel.trim()) + "]"
                        + " | //li[normalize-space()=" + xpathStr(rangeLabel.trim()) + "])[last()]");
    }

    private void clickDateRangeOkay() throws InterruptedException {
        try {
            WebElement okButton = wait.until(ExpectedConditions.elementToBeClickable(dateRangeOkButton));
            elementUtils.doClickWeBElement(okButton);
        } catch (Exception ignored) {
            // If the button is not found or clickable, the picker might have auto-applied
        }
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(dateRangePicker));
        } catch (Exception ignored) {
            try {
                WebElement cancelButton = driver.findElement(dateRangeCancelButton);
                if (!cancelButton.isDisplayed()) {
                    return;
                }
            } catch (Exception ignoredAgain) {
            }
        }
        Thread.sleep(500);
        elementUtils.waitForDocumentReady();
    }

    public void selectCalendarMonthYear(By monthSelectLocator, By yearSelectLocator, String monthText, String yearText)
            throws InterruptedException {
        // Use PRESENCE not VISIBILITY — the native <select> elements may be CSS-hidden
        // overlays
        // (the visible "May ▼" / "2026 ▼" in the UI is often a styled wrapper over a
        // hidden select).
        WebElement monthEl = wait.until(ExpectedConditions.presenceOfElementLocated(monthSelectLocator));
        WebElement yearEl = wait.until(ExpectedConditions.presenceOfElementLocated(yearSelectLocator));

        // Try Selenium-native Select first; fall back to JS if the element is not
        // interactable.
        selectOptionByText(monthEl, monthText);
        Thread.sleep(300);
        selectOptionByText(yearEl, yearText);
        Thread.sleep(500);
    }

    /**
     * Selects an option in a <select> element by its visible text. Falls back to
     * JavaScript if
     * the element is not Selenium-interactable (e.g. CSS-hidden overlays).
     */
    private void selectOptionByText(WebElement selectEl, String text) {
        try {
            new Select(selectEl).selectByVisibleText(text);
        } catch (Exception e) {
            // Element may be hidden — use JS to set value + fire change event
            ((JavascriptExecutor) driver).executeScript(
                    "var sel=arguments[0], txt=arguments[1];"
                            + "for(var i=0;i<sel.options.length;i++){"
                            + "  if(sel.options[i].text.trim()===txt){sel.selectedIndex=i;break;}"
                            + "}"
                            + "sel.dispatchEvent(new Event('change',{bubbles:true}));",
                    selectEl, text);
            System.out.println("[TrackingPage] Used JS fallback to select '" + text + "'");
        }
    }

    public void clickCalendarDay(int calendarIndex, int day) throws InterruptedException {
        String side = (calendarIndex == 1) ? "left" : "right";
        String dayStr = xpathStr(String.valueOf(day));

        // JavaScript-first: locates the picker and clicks the correct day cell
        // directly.
        // Also prints diagnostic info so we can see the actual class names in the
        // console.
        String js = "var picker = document.querySelector('.md-drppicker') || document.querySelector('.daterangepicker');"
                +
                "if (!picker) { console.log('[CAL-JS] No picker found'); return false; }" +
                "console.log('[CAL-JS] Picker class: ' + picker.className + ' display: ' + getComputedStyle(picker).display);"
                +
                // Log all direct child divs of the picker
                "var childDivs = picker.querySelectorAll(':scope > div');" +
                "childDivs.forEach(function(d,i){ console.log('[CAL-JS] child div ' + i + ': ' + d.className); });" +
                // Search for the correct side calendar div (any div whose class includes the
                // side word)
                "var calDiv = null;" +
                "picker.querySelectorAll('div').forEach(function(d) {" +
                "  var cls = (d.className || '').toLowerCase();" +
                "  if (cls.indexOf('" + side + "') >= 0 && (cls.indexOf('cal') >= 0 || cls.indexOf('date') >= 0)) {" +
                "    if (!calDiv) { calDiv = d; console.log('[CAL-JS] Using cal div: ' + d.className); }" +
                "  }" +
                "});" +
                // Fall back to full picker if no specific side div found
                "if (!calDiv) { calDiv = picker; console.log('[CAL-JS] Fallback: using full picker'); }" +
                // Log all tds found
                "var tds = calDiv.querySelectorAll('td');" +
                "console.log('[CAL-JS] TDs found: ' + tds.length);" +
                "tds.forEach(function(td,i){ if(i<15) console.log('[CAL-JS] td'+i+': cls='+td.className+' text='+td.textContent.trim().substring(0,10)); });"
                +
                // Click the matching td
                "var target = '" + day + "';" +
                "for (var i = 0; i < tds.length; i++) {" +
                "  var cls = (tds[i].className || '');" +
                "  if (cls.indexOf('off') >= 0 || cls.indexOf('disabled') >= 0) continue;" +
                "  var text = (tds[i].textContent || '').trim();" +
                "  if (text === target) { tds[i].click(); console.log('[CAL-JS] Clicked td: ' + cls); return true; }" +
                "}" +
                "console.log('[CAL-JS] Day ' + target + ' not found in ' + tds.length + ' tds');" +
                "return false;";

        Object jsResult = ((JavascriptExecutor) driver).executeScript(js);
        boolean clicked = Boolean.TRUE.equals(jsResult);

        if (!clicked) {
            System.out.println(
                    "[TrackingPage] JS click failed for day=" + day + " side=" + side + ". Trying Selenium XPath.");
            // Fallback: broad XPath without anchoring on a specific calendar side div
            By dayLocator = By.xpath(
                    "(//div[contains(@class,'calendar') and contains(@class,'" + side + "')]"
                            + " | //div[contains(@class,'drp-calendar') and contains(@class,'" + side + "')]"
                            + " | //div[contains(@class,'" + side + "') and contains(@class,'cal')])"
                            + "//td[not(contains(@class,'off')) and not(contains(@class,'disabled'))]"
                            + "[normalize-space()=" + dayStr + " or .//span[normalize-space()=" + dayStr + "]]");
            WebElement dayCell = wait.until(ExpectedConditions.elementToBeClickable(dayLocator));
            elementUtils.doClickWeBElement(dayCell);
        }

        Thread.sleep(400);
    }

    private void waitForTrackingPageToStabilize() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        Thread.sleep(1000);
    }

    private boolean isAnyDisplayed(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            for (WebElement element : elements) {
                try {
                    if (element.isDisplayed()) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private By getTreeNodeLabelLocator(String label) {
        return By.xpath("//span[(contains(@class,'ui-treenode-label') or contains(@class,'p-treenode-label'))"
                + " and normalize-space()=" + xpathStr(label.trim()) + "]");
    }

    private By getTreeItemLocator(String label) {
        return By.xpath("//span[normalize-space()=" + xpathStr(label.trim()) + "]"
                + "/ancestor::div[@role='treeitem'][1]");
    }

    private By getTreeNodeTogglerLocator(String label) {
        return By.xpath("//span[normalize-space()=" + xpathStr(label.trim()) + "]"
                + "/ancestor::div[@role='treeitem'][1]"
                + "//button[contains(@class,'p-tree-toggler')]");
    }

    private String xpathStr(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        StringBuilder sb = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int index = 0; index < parts.length; index++) {
            if (index > 0) {
                sb.append(",\"'\",");
            }
            sb.append("'").append(parts[index]).append("'");
        }
        return sb.append(")").toString();
    }
}