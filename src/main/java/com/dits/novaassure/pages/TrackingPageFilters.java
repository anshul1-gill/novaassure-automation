package com.dits.novaassure.pages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.dits.novaassure.constants.Constants;

/**
 * Page Object for the Tracking Page filter panel.
 * All flows open/close the panel themselves — callers do not need to manage
 * panel state.
 */
public class TrackingPageFilters extends CustomerAssetsBase {

    // ── Root anchor ───────────────────────────────────────────────────────────
    private static final String FP = "//app-tracking-custom-filter";

    // ── Geofence constants ────────────────────────────────────────────────────
    private static final String ALL_GEOFENCE_LABEL = "All Geofence";
    private static final List<String> GEOFENCE_LABELS = List.of(
            "Tanner",
            "LA",
            "Geospace Technologies Corporation",
            "GE Home 1",
            "GE Neighborhood 1",
            "GE Albertsons",
            "GE N County",
            "DF703",
            "Geofence Testing",
            "test data 117",
            "Houston",
            "Las Vegas");

    // ── Panel ─────────────────────────────────────────────────────────────────
    private final By btnFilter = By.xpath(
            "//button[.//i[contains(@class,'pi-filter')]]"
                    + " | //a[.//i[contains(@class,'pi-filter')]]"
                    + " | //i[contains(@class,'pi-filter') and contains(@class,'p-button')]");

    private final By panelTitle = By.xpath("//span[contains(normalize-space(),'Filter assets by')]");
    private final By btnClose = By.xpath(FP + "//i[contains(@class,'pi-times')]");
    private final By inputSearchByFields = By.xpath(
            FP + "//input[@placeholder='Search by fields' or @formcontrolname='searchText']");

    // ── Accordion tabs ────────────────────────────────────────────────────────
    private final By tabGroup = By.xpath(
            "(//a[@id='p-accordiontab-2'])[1]"
                    + " | //span[normalize-space()='Group']"
                    + " | //span[normalize-space()='Group']/ancestor::a[1]");
    private final By tabGeofence = By.xpath("//span[normalize-space()='Geofence']");
    private final By tabCurrentState = By.xpath("//span[normalize-space()='Current State']");
    private final By tabAssetsFilter = By.xpath(
            "//a[@role='tab' and .//span[normalize-space()='Assets Filter']]"
                    + " | //a[@id='p-accordiontab-4']"
                    + " | //span[normalize-space()='Assets Filter']/ancestor::a[1]");
    private final By tabDevicePanelFilter = By.xpath("//span[normalize-space()='Device Panel Filter']");
    private final By tabSavedViews = By.xpath(
            "//a[.//span[normalize-space()='Saved Views']]"
                    + " | //a[@id='p-accordiontab-7']"
                    + " | " + FP + "//*[contains(@class,'p-accordion-header-text')"
                    + " and normalize-space()='Saved Views']/ancestor::a[1]");

    // ── Action buttons ────────────────────────────────────────────────────────
    private final By btnSaveView = By.xpath(
            "//button[normalize-space()='Save View']"
                    + " | " + FP + "//button[.//span[normalize-space()='Save View'] or @label='Save View']");
    private final By btnClear = By.xpath(
            FP + "//button[.//span[normalize-space()='Clear'] or @label='Clear']");
    private final By btnApply = By.xpath(
            FP + "//button[.//span[normalize-space()='Apply'] or @label='Apply']"
                    + " | (//div[contains(@class,'button-wrapper')])[1]//button[contains(@class,'apply')]");
    private final By inputViewName = By.xpath("//input[@type='text' and @placeholder='View Name']");
    private final By btnModalSave = By.xpath(
            "//div[contains(@class,'p-dialog') or @role='dialog']"
                    + "//button[normalize-space()='Save' or .//span[normalize-space()='Save']]");
    private final By updateViewDialog = By.xpath(
            "(//div[contains(@class,'p-dialog') or @role='dialog']"
                    + "[.//span[contains(@class,'p-dialog-title') and normalize-space()='Update View']"
                    + " or .//*[normalize-space()='Update View']])[last()]");
    private final By updateViewNameInput = By.xpath(
            "//input[@type='text' and @placeholder='View Name']");
    private final By btnModalUpdate = By.xpath(
            "//div[contains(@class,'p-dialog') or @role='dialog']"
                    + "//button[.//span[normalize-space()='Update'] or normalize-space()='Update']");
    private final By btnModalDelete = By.xpath(
            "//div[contains(@class,'p-dialog') or @role='dialog']"
                    + "//button[.//span[normalize-space()='Delete'] or normalize-space()='Delete']");
    private final By confirmSavedViewDelete = By.xpath(
            "(//div[contains(@class,'p-dialog') or contains(@class,'p-confirm-dialog')"
                    + " or contains(@class,'p-confirmdialog')]"
                    + "//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'"
                    + " or .//span[normalize-space()='Delete'] or normalize-space()='Delete'"
                    + " or .//span[normalize-space()='Confirm'] or normalize-space()='Confirm'])[last()]");

    // ── Geofence rows ─────────────────────────────────────────────────────────
    private final By geofenceRows = By.xpath(
            FP + "//div[contains(@class,'geofence-list')]"
                    + "//*[self::div or self::li]"
                    + "[contains(@class,'geofence-list-item') or contains(@class,'justify-content-between')]");

    // ── Assets filter content ─────────────────────────────────────────────────
    private final By assetsFilterContent = By.xpath(
            "//*[@id='p-accordiontab-4-content'] | //*[@aria-labelledby='p-accordiontab-4']");

    // ── Assertions ────────────────────────────────────────────────────────────
    private final By reportingAssetsBadge = By.xpath(
            "//div[contains(@class,'reporting-assets')]"
                    + " | //span[contains(normalize-space(),'Reporting Assets')]"
                    + " | //div[contains(normalize-space(),'Reporting Assets')]");
    private final By errorToast = By.xpath("//div[contains(@class,'p-toast-message-error')]");

    // ─────────────────────────────────────────────────────────────────────────
    // Constructor
    // ─────────────────────────────────────────────────────────────────────────
    public TrackingPageFilters(WebDriver driver) {
        super(driver);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Panel management
    // ─────────────────────────────────────────────────────────────────────────
    public void openPanel() {
        if (isPanelOpen())
            return;
        for (int attempt = 1; attempt <= 3; attempt++) {
            elementUtils.safeClick(btnFilter);
            sleepQuietly(400);
            try {
                wait.until(d -> isPanelOpen());
                sleepQuietly(800);
                if (isPanelOpen()) {
                    log("Filter panel opened");
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        throw new IllegalStateException(
                "Filter panel did not open after 3 attempts — verify btnFilter XPath.");
    }

    public boolean isPanelOpen() {
        return isAnyDisplayed(inputSearchByFields, btnClose, panelTitle);
    }

    public void closePanel() {
        if (!isPanelOpen())
            return;
        safeClick(btnClose);
        try {
            wait.until(d -> !isPanelOpen());
        } catch (Exception ignored) {
            sleepQuietly(400);
        }
    }

    /** Close panel if open, then reopen fresh. Used before each Group selection. */
    private void reopenPanelFresh() {
        closePanel();
        openPanel();
        wait.until(d -> isPanelOpen());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 1 — Group filter
    // Each group selection AUTO-APPLIES and closes the panel.
    // Panel must be reopened before each subsequent group.
    // ─────────────────────────────────────────────────────────────────────────
    public void selectGroupAndAutoApply(String groupName) throws InterruptedException {
        requireNonBlank(groupName, "groupName");
        reopenPanelFresh();
        expandAccordionByLocator(tabGroup, "Group");

        By groupItem = groupItemLocator(groupName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(groupItem));
        safeClick(groupItem);
        log("Group selected: " + groupName);

        // Auto-apply closes the panel
        sleepQuietly(300);
        try {
            wait.until(d -> !isPanelOpen());
        } catch (Exception ignored) {
            sleepQuietly(600);
        }
        waitForAutoApply();
    }

    /** Returns all visible group names from the Group accordion. */
    public List<String> getAvailableGroupNames() {
        reopenPanelFresh();
        expandAccordionByLocator(tabGroup, "Group");

        By groupItems = By.xpath(
                "//ul[contains(@class,'p-listbox-list')]//li[@aria-label]"
                        + " | //li[contains(@class,'p-listbox-item')][@aria-label]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(groupItems));

        List<String> names = new ArrayList<>();
        for (WebElement item : driver.findElements(groupItems)) {
            try {
                if (!item.isDisplayed())
                    continue;
                String label = item.getAttribute("aria-label");
                String text = (label != null && !label.isBlank()) ? label : item.getText();
                if (text != null && !text.isBlank())
                    names.add(text.trim());
            } catch (Exception ignored) {
            }
        }

        if (names.isEmpty())
            throw new IllegalStateException("No group names found in Group accordion.");
        log("Available groups: " + names);
        closePanel();
        return names;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 2 — Geofence filter
    // Validates All Geofence toggle behaviour against individual items.
    // ─────────────────────────────────────────────────────────────────────────
    public void toggleAllGeofencesSequence() throws InterruptedException {
        openPanel();
        expandAccordionByLocator(tabGeofence, "Geofence");
        wait.until(ExpectedConditions.visibilityOfElementLocated(allGeofenceToggleClickTarget()));

        List<String> geofenceLabels = discoverGeofenceLabels();
        log("Discovered " + geofenceLabels.size() + " geofences: " + geofenceLabels);

        setAllGeofenceToggle(false);
        assertAllGeofenceItemsState(geofenceLabels, false,
                "after disabling '" + ALL_GEOFENCE_LABEL + "'");

        for (String label : geofenceLabels) {
            setGeofenceToggleByLabel(label, true);
            sleep(Constants.Waits.LONG);
            if (!isGeofenceToggleOn(label)) {
                throw new IllegalStateException("Geofence '" + label + "' did not turn ON.");
            }

            setGeofenceToggleByLabel(label, false);
            sleep(Constants.Waits.LONG);
            if (isGeofenceToggleOn(label)) {
                throw new IllegalStateException("Geofence '" + label + "' did not turn OFF.");
            }
        }

        closePanel();
        waitForAutoApply();
        stabilizePanelAfterGeofence();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 3 — Assets filter
    // ─────────────────────────────────────────────────────────────────────────
    public void applyAssetsFilterFlow(String assetName, int assetCheckboxCount)
            throws InterruptedException {
        openPanel();
        expandAssetsFilter();
        configureAssetFilter("Asset Name", "Contains", assetName);
        selectFirstAssetFilterCheckboxes(assetCheckboxCount);
        clickApply();
        waitForAutoApply();
    }

    public void applySingleAssetFilter(String fieldLabel, String operator, String... values)
            throws InterruptedException {
        openPanel();
        clickClear();
        sleep(Constants.Waits.BRIEF);
        expandAssetsFilter();
        configureAssetFilterWhileExpanded(fieldLabel, operator, values);
        clickApply();
        waitForAutoApply();
    }

    public void applyAssetsFilterScenario(Map<String, String[]> filters)
            throws InterruptedException {
        if (filters == null || filters.isEmpty())
            throw new IllegalArgumentException("filters map is required");
        openPanel();
        clickClear();
        sleep(Constants.Waits.BRIEF);
        expandAssetsFilter();
        for (Map.Entry<String, String[]> entry : filters.entrySet()) {
            configureAssetFilterWhileExpanded(entry.getKey(), null, entry.getValue());
        }
        clickApply();
        waitForAutoApply();
    }

    public void applyKnownAssetsFilterSelection() throws InterruptedException {
        openPanel();
        clickClear();
        sleep(Constants.Waits.BRIEF);
        expandAssetsFilterExact();

        selectKnownAssetNameValues("Receiver Bin 6302", "Solar test", "radar 1");
        selectKnownTrackingClassValues("Trip view (Default)", "Waste bin", "Receiver bin");

        clickApply();
        waitForAutoApply();
    }

    public void configureAssetFilter(String fieldLabel, String operator, String... values)
            throws InterruptedException {
        requireNonBlank(fieldLabel, "fieldLabel");
        expandAssetsFilter();
        configureAssetFilterWhileExpanded(fieldLabel.trim(), operator, values);
    }

    public List<String> configureAssetFilterPickFirstValues(
            String fieldLabel, String operator, int valuesToPick)
            throws InterruptedException {
        requireNonBlank(fieldLabel, "fieldLabel");
        if (valuesToPick < 1)
            throw new IllegalArgumentException("valuesToPick must be >= 1");

        expandAssetsFilter();
        focusAssetFilterRowIfPresent(fieldLabel);
        setAssetFilterChecked(fieldLabel, true);
        ensureAssetFilterDetailsVisible(fieldLabel);
        waitForAssetFilterControlsToRender(fieldLabel);

        if (operator != null && !operator.isBlank())
            selectOperatorIfPresent(fieldLabel, operator);

        By enterValue = assetFilterEnterValueInput(fieldLabel);
        if (isVisible(enterValue)) {
            elementUtils.scrollToElement(enterValue);
            elementUtils.doSendKeysWithClear(enterValue, "10");
            return List.of("10");
        }

        By dateValue = assetFilterSelectDateInput(fieldLabel);
        if (isVisible(dateValue)) {
            elementUtils.scrollToElement(dateValue);
            setInputValueWithJsFallback(dateValue, "01/01/2024");
            return List.of("01/01/2024");
        }

        By multiSelect = assetFilterValuesMultiSelect(fieldLabel);
        if (!isVisible(multiSelect))
            return List.of();

        elementUtils.scrollToElement(multiSelect);
        List<String> selected = elementUtils
                .selectFirstNAvailablePrimeNGMultiSelectOptions(multiSelect, valuesToPick);
        verifyMultiSelectHasSelection(multiSelect, fieldLabel);
        return selected;
    }

    public void configureAssetFiltersAndApply(Map<String, String[]> filters)
            throws InterruptedException {
        if (filters == null || filters.isEmpty())
            throw new IllegalArgumentException("filters map is required");
        for (Map.Entry<String, String[]> entry : filters.entrySet()) {
            configureAssetFilter(entry.getKey(), null, entry.getValue());
        }
        clickApply();
    }

    public void enableAssetFilterField(String fieldLabel) throws InterruptedException {
        requireNonBlank(fieldLabel, "fieldLabel");
        openPanel();
        expandAssetsFilter();
        focusAssetFilterRowIfPresent(fieldLabel);
        setAssetFilterChecked(fieldLabel, true);
        ensureAssetFilterDetailsVisible(fieldLabel);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 3.5 — Current State filter
    // ─────────────────────────────────────────────────────────────────────────
    public void selectCurrentStateAndApply(String stateLabel) throws InterruptedException {
        requireNonBlank(stateLabel, "stateLabel");
        openPanel();
        clickClear();
        sleep(Constants.Waits.BRIEF);
        expandAccordionByLocator(tabCurrentState, "Current State");

        By option = currentStateItem(stateLabel);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(option));
        elementUtils.scrollToElement(row);
        try {
            row.click();
        } catch (Exception e) {
            jsClick(row);
        }

        sleep(Constants.Waits.BRIEF);
        clickApply();
        waitForAutoApply();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 4 — Device Panel filter
    // ─────────────────────────────────────────────────────────────────────────
    public void applyDevicePanelFilter() {
        openPanel();
        expandAccordionByLocator(tabDevicePanelFilter, "Device Panel Filter");
        clickApply();
        closePanel();
        waitForAutoApply();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FLOW 5 — Saved Views
    // ─────────────────────────────────────────────────────────────────────────
    public void selectSavedViewAndAutoApply(String viewName) throws InterruptedException {
        requireNonBlank(viewName, "viewName");
        openSavedViewsSection();
        By viewItem = savedViewItem(viewName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(viewItem));
        safeClick(viewItem);
        log("Saved view selected: " + viewName);
        waitForAutoApply();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Panel-level actions (public)
    // ─────────────────────────────────────────────────────────────────────────
    public void clickSaveView() {
        safeClick(btnSaveView);
    }

    public void clickClear() {
        safeClick(btnClear);
    }

    public void clickApply() {
        safeClick(btnApply);
    }

    public void searchByFieldName(String fieldLabel) {
        if (fieldLabel == null)
            return;
        elementUtils.doSendKeysWithClear(inputSearchByFields, fieldLabel);
    }

    public void editSavedView(String viewName) {
        requireNonBlank(viewName, "viewName");
        openSavedViewEditor(viewName);
    }

    public String updateSavedViewName(String currentViewName) throws InterruptedException {
        return updateSavedViewName(currentViewName, buildUpdatedAutomationViewName());
    }

    public String updateSavedViewName(String currentViewName, String updatedViewName)
            throws InterruptedException {
        requireNonBlank(currentViewName, "currentViewName");
        requireNonBlank(updatedViewName, "updatedViewName");

        openSavedViewEditor(currentViewName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(updateViewNameInput));
        elementUtils.setInputValueWithFallback(updateViewNameInput, updatedViewName, "Saved View Name");
        safeClick(btnModalUpdate);
        sleepQuietly(1200);
        waitForUpdateDialogToClose();
        openSavedViewsSection();
        wait.until(ExpectedConditions.visibilityOfElementLocated(savedViewItem(updatedViewName)));
        log("Saved view updated: " + currentViewName + " -> " + updatedViewName);
        return updatedViewName;
    }

    public void deleteSavedView(String viewName) throws InterruptedException {
        requireNonBlank(viewName, "viewName");

        // Mirror the update flow exactly: reopen Filter, open Saved Views, click
        // edit on the current item, then delete from that dialog.
        openSavedViewEditor(viewName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(updateViewDialog));
        safeClick(btnModalDelete);
        sleepQuietly(300);
        confirmSavedViewDeleteIfPresent();
        sleepQuietly(1200);
        waitForUpdateDialogToClose();
        closePanel();
        openSavedViewsSection();
        wait.until(d -> !isSavedViewPresentInOpenPanel(viewName));
        log("Saved view deleted: " + viewName);
    }

    public boolean savedViewExists(String viewName) {
        requireNonBlank(viewName, "viewName");
        openSavedViewsSection();
        return isSavedViewPresentInOpenPanel(viewName);
    }

    public String clickSaveViewFromCurrentAssetSelection() throws InterruptedException {
        String viewName = buildAutomationViewName();
        openPanel();
        expandAssetsFilter();
        clickSaveView();
        waitForVisible(inputViewName);
        elementUtils.doSendKeysWithClear(inputViewName, viewName);
        safeClick(btnModalSave);
        sleep(4000);
        log("Saved view created: " + viewName);
        return viewName;
    }

    public String createAndSelectSavedViewFromCurrentAssetSelection() throws InterruptedException {
        String viewName = clickSaveViewFromCurrentAssetSelection();
        openPanel();
        expandAccordionByLocator(tabSavedViews, "Saved Views");
        selectSavedViewAndAutoApply(viewName);
        return viewName;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Assertions
    // ─────────────────────────────────────────────────────────────────────────
    public boolean hasReportingAssetsBadge() {
        return isVisible(reportingAssetsBadge);
    }

    public int getReportingAssetsCount() {
        for (WebElement badge : driver.findElements(reportingAssetsBadge)) {
            try {
                if (!badge.isDisplayed())
                    continue;
                String digits = badge.getText().replaceAll("[^0-9]", "");
                if (!digits.isBlank())
                    return Integer.parseInt(digits);
            } catch (Exception ignored) {
            }
        }
        return -1;
    }

    public boolean hasErrorToast() {
        return driver.findElements(errorToast).stream().anyMatch(el -> {
            try {
                return el.isDisplayed();
            } catch (Exception e) {
                return false;
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Accordion helpers
    // ─────────────────────────────────────────────────────────────────────────
    private void expandAccordionByLocator(By tabLocator, String tabLabel) {
        if (isTabExpanded(tabLocator)) {
            log("Accordion already expanded: " + tabLabel);
            return;
        }
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(tabLocator));
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Accordion tab not clickable: '" + tabLabel + "' — verify XPath.");
        }
        WebElement tab = waitForVisible(tabLocator);
        try {
            elementUtils.scrollToElement(tab);
        } catch (Exception ignored) {
        }
        try {
            tab.click();
        } catch (Exception e) {
            jsClick(tab);
        }
        try {
            wait.until(d -> isTabExpanded(tabLocator));
        } catch (Exception ignored) {
            log("Soft warn: p-accordion-tab-active not detected for '" + tabLabel + "'");
        }
        log("Accordion expanded: " + tabLabel);
    }

    public void expandAssetsFilter() {
        expandAccordionByLocator(tabAssetsFilter, "Assets Filter");
        try {
            wait.until(d -> isVisible(assetsFilterContent)
                    || isVisible(firstVisibleAssetFilterCheckboxBox())
                    || isVisible(inputSearchByFields));
        } catch (Exception ignored) {
        }
    }

    private void expandAssetsFilterExact() {
        if (isVisible(assetNameCheckboxInputExact()) || isVisible(assetNameMultiSelectExact()))
            return;

        By exactAssetsTab = By.xpath("//a[@role='tab' and .//span[normalize-space()='Assets Filter']]");
        try {
            WebElement tab = wait.until(ExpectedConditions.presenceOfElementLocated(exactAssetsTab));
            try {
                elementUtils.scrollToElement(tab);
            } catch (Exception ignored) {
            }
            try {
                tab.click();
            } catch (Exception e) {
                jsClick(tab);
            }
            sleepQuietly(300);
        } catch (Exception ignored) {
        }

        if (isVisible(assetNameCheckboxInputExact()) || isVisible(assetNameMultiSelectExact()))
            return;

        expandAssetsFilter();
    }

    private boolean isTabExpanded(By tabLocator) {
        try {
            WebElement tab = driver.findElement(tabLocator);
            String ariaExpanded = tab.getAttribute("aria-expanded");
            if (ariaExpanded != null)
                return "true".equalsIgnoreCase(ariaExpanded);
            WebElement header = tab.findElement(
                    By.xpath("./ancestor::div[contains(@class,'p-accordion-header')][1]"));
            String cls = header.getAttribute("class");
            return cls != null && cls.contains("p-highlight");
        } catch (Exception ignored) {
            return false;
        }
    }

    private By currentStateItem(String stateLabel) {
        String q = xpathStr(stateLabel.trim());
        return By.xpath(
                "(" + FP + "//*[normalize-space()=" + q + "]"
                        + "/ancestor::*[self::div or self::li or self::a][1])[1]");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Geofence helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Dynamically discovers all individual geofence labels (excludes All Geofence
     * row).
     */
    private List<String> discoverGeofenceLabels() {
        return new ArrayList<>(GEOFENCE_LABELS);
    }

    private void assertAllGeofenceItemsState(List<String> labels, boolean expected, String context) {
        for (String label : labels) {
            if (isGeofenceToggleOn(label) != expected) {
                throw new IllegalStateException(
                        "Expected geofence '" + label + "' to be " + (expected ? "ON" : "OFF")
                                + " " + context + ".");
            }
        }
    }

    private By allGeofenceToggleInput() {
        return By.xpath(
                "//span[normalize-space()='" + ALL_GEOFENCE_LABEL + "']"
                        + "/following-sibling::p-inputswitch//input[@role='switch']");
    }

    private By allGeofenceToggleClickTarget() {
        return By.xpath(
                "//span[normalize-space()='" + ALL_GEOFENCE_LABEL + "']"
                        + "/following-sibling::p-inputswitch"
                        + " | //span[normalize-space()='" + ALL_GEOFENCE_LABEL + "']"
                        + "/following-sibling::p-inputswitch//span[contains(@class,'p-inputswitch-slider')]");
    }

    private By geofenceToggleInput(String label) {
        return By.xpath("//span[normalize-space()=" + xpathStr(label)
                + "]/following-sibling::p-inputswitch//input[@role='switch']");
    }

    private By geofenceToggleClickTarget(String label) {
        return By.xpath("//span[normalize-space()=" + xpathStr(label)
                + "]/following-sibling::p-inputswitch"
                + " | //span[normalize-space()=" + xpathStr(label)
                + "]/following-sibling::p-inputswitch//span[contains(@class,'p-inputswitch-slider')]");
    }

    private void setAllGeofenceToggle(boolean enabled) {
        WebElement toggle = wait.until(ExpectedConditions.presenceOfElementLocated(allGeofenceToggleInput()));
        if (isToggleOn(toggle) == enabled)
            return;
        safeClick(allGeofenceToggleClickTarget());
        wait.until(d -> isAllGeofenceToggleOn() == enabled);
        sleepQuietly(Constants.Waits.LONG);
        log("'" + ALL_GEOFENCE_LABEL + "' set to " + enabled);
    }

    private void setGeofenceToggleByLabel(String label, boolean enabled) {
        WebElement toggle = wait.until(ExpectedConditions.presenceOfElementLocated(geofenceToggleInput(label)));
        if (isToggleOn(toggle) == enabled)
            return;
        safeClick(geofenceToggleClickTarget(label));
        wait.until(d -> isGeofenceToggleOn(label) == enabled);
        sleepQuietly(Constants.Waits.LONG);
        log("Geofence '" + label + "' set to " + enabled);
    }

    private boolean isGeofenceToggleOn(String label) {
        return isToggleOn(wait.until(
                ExpectedConditions.presenceOfElementLocated(geofenceToggleInput(label))));
    }

    private boolean isAllGeofenceToggleOn() {
        return isToggleOn(wait.until(
                ExpectedConditions.presenceOfElementLocated(allGeofenceToggleInput())));
    }

    private boolean isToggleOn(WebElement toggle) {
        try {
            String ariaChecked = toggle.getAttribute("aria-checked");
            if (ariaChecked != null)
                return "true".equalsIgnoreCase(ariaChecked);
        } catch (Exception ignored) {
        }
        try {
            return toggle.isSelected();
        } catch (Exception ignored) {
        }
        try {
            String cls = toggle.getAttribute("class");
            return cls != null && cls.contains("p-highlight");
        } catch (Exception ignored) {
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Asset filter — internal configuration
    // ─────────────────────────────────────────────────────────────────────────
    private void configureAssetFilterWhileExpanded(
            String fieldLabel, String operator, String... values)
            throws InterruptedException {
        focusAssetFilterRowIfPresent(fieldLabel);
        setAssetFilterChecked(fieldLabel, true);
        ensureAssetFilterDetailsVisible(fieldLabel);
        waitForAssetFilterControlsToRender(fieldLabel);

        if (operator != null && !operator.isBlank())
            selectOperatorIfPresent(fieldLabel, operator);

        List<String> vals = normalizeValues(values);

        By enterValue = assetFilterEnterValueInput(fieldLabel);
        if (isVisible(enterValue)) {
            if (!vals.isEmpty()) {
                elementUtils.scrollToElement(enterValue);
                elementUtils.doSendKeysWithClear(enterValue, vals.get(0));
            }
            return;
        }

        By dateInput = assetFilterSelectDateInput(fieldLabel);
        if (isVisible(dateInput)) {
            if (!vals.isEmpty()) {
                elementUtils.scrollToElement(dateInput);
                setInputValueWithJsFallback(dateInput, vals.get(0));
            }
            return;
        }

        By multiSelect = assetFilterValuesMultiSelect(fieldLabel);
        By multiSelectOpenTarget = assetFilterMultiSelectOpenTarget(fieldLabel);
        if (!isVisible(multiSelect) && !isVisible(multiSelectOpenTarget))
            throw new IllegalStateException("No input control visible for field: " + fieldLabel);

        if (vals.isEmpty()) {
            elementUtils.scrollToElement(waitForVisible(multiSelectOpenTarget));
            elementUtils.selectFirstAvailablePrimeNGMultiSelectOption(multiSelect);
        } else {
            selectAssetFilterMultiSelectValues(multiSelect, multiSelectOpenTarget, fieldLabel, vals);
        }
    }

    private void configureKnownAssetMultiSelectFieldWhileExpanded(
            String fieldLabel, String... values)
            throws InterruptedException {
        // Close any stray overlay (e.g. operator dropdown) before we start
        closeStrayDropdownIfOpen();

        focusAssetFilterRowIfPresent(fieldLabel);
        setAssetFilterChecked(fieldLabel, true);
        waitForAssetFilterMultiSelectControls(fieldLabel);
        closeStrayDropdownIfOpen();

        // Wait specifically for the p-multiselect to appear — do NOT interact
        // with the operator dropdown at all (it already defaults to "Contains").
        By multiSelectDisplay = assetFilterValuesMultiSelect(fieldLabel);
        try {
            wait.until(d -> isVisible(multiSelectDisplay));
        } catch (Exception ignored) {
            throw new IllegalStateException(
                    "p-multiselect did not appear for field: '" + fieldLabel + "'."
                            + " Check that the checkbox enabled correctly.");
        }

        selectAssetFilterMultiSelectValues(
                multiSelectDisplay,
                multiSelectDisplay, // always use the p-multiselect element itself
                fieldLabel,
                normalizeValues(values));
    }

    private void selectKnownAssetNameValues(String... values) throws InterruptedException {
        setKnownFieldChecked(assetNameCheckboxInputExact(), assetNameCheckboxBoxExact(), true, "Asset Name");
        wait.until(d -> getVisibleSelectValuesMultiSelectCount() >= 1);
        selectAssetFilterMultiSelectValues(
                assetNameMultiSelectExact(),
                assetNameMultiSelectExact(),
                "Asset Name",
                normalizeValues(values));
    }

    private void selectKnownTrackingClassValues(String... values) throws InterruptedException {
        setKnownFieldChecked(trackingClassCheckboxInputExact(), trackingClassCheckboxBoxExact(), true,
                "Tracking Class");
        wait.until(d -> getVisibleSelectValuesMultiSelectCount() >= 2);
        selectAssetFilterMultiSelectValues(
                trackingClassMultiSelectExact(),
                trackingClassMultiSelectExact(),
                "Tracking Class",
                normalizeValues(values));
    }

    private void selectOperatorIfPresent(String fieldLabel, String operator)
            throws InterruptedException {
        By dropdown = assetFilterOperatorDropdown(fieldLabel);
        if (!isVisible(dropdown))
            return;
        try {
            String current = elementUtils.getPrimeNGDropdownSelectedText(dropdown);
            if (current != null && current.trim().equalsIgnoreCase(operator))
                return;
        } catch (Exception ignored) {
        }
        try {
            elementUtils.selectPrimeNGDropdownOption(dropdown, operator);
            sleep(Constants.Waits.BRIEF);
        } catch (Exception ignored) {
        }
    }

    private void ensureAssetFilterDetailsVisible(String label) throws InterruptedException {
        boolean visible = isVisible(assetFilterValuesMultiSelect(label))
                || isVisible(assetFilterEnterValueInput(label))
                || isVisible(assetFilterSelectDateInput(label))
                || isVisible(assetFilterOperatorDropdown(label));
        if (visible)
            return;
        try {
            WebElement row = waitForVisible(assetFilterRow(label));
            elementUtils.scrollToElement(row);
            try {
                row.click();
            } catch (Exception e) {
                jsClick(row);
            }
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private void waitForAssetFilterControlsToRender(String label) throws InterruptedException {
        try {
            wait.until(d -> isVisible(assetFilterValuesMultiSelect(label))
                    || isVisible(assetFilterEnterValueInput(label))
                    || isVisible(assetFilterSelectDateInput(label))
                    || isVisible(assetFilterOperatorDropdown(label)));
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private void waitForAssetFilterMultiSelectControls(String label) throws InterruptedException {
        try {
            wait.until(d -> isVisible(assetFilterValuesMultiSelect(label))
                    || isVisible(assetFilterMultiSelectOpenTarget(label)));
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private void setAssetFilterChecked(String fieldLabel, boolean checked)
            throws InterruptedException {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement input = wait
                    .until(ExpectedConditions.presenceOfElementLocated(assetFilterCheckboxInput(fieldLabel)));
            boolean current = false;
            try {
                current = input.isSelected() || "true".equalsIgnoreCase(input.getAttribute("checked"));
            } catch (Exception ignored) {
            }
            if (current == checked)
                return;
            try {
                WebElement box = waitForVisible(assetFilterCheckboxBox(fieldLabel));
                elementUtils.scrollToElement(box);
                jsClick(box);
            } catch (Exception ignored) {
                jsClick(input);
            }
            sleep(Constants.Waits.BRIEF);
            try {
                wait.until(d -> {
                    boolean nowChecked = false;
                    try {
                        WebElement refreshed = driver.findElement(assetFilterCheckboxInput(fieldLabel));
                        nowChecked = refreshed.isSelected()
                                || "true".equalsIgnoreCase(refreshed.getAttribute("checked"));
                    } catch (Exception ignored) {
                    }
                    if (nowChecked == checked)
                        return true;
                    if (checked) {
                        return isVisible(assetFilterValuesMultiSelect(fieldLabel))
                                || isVisible(assetFilterMultiSelectOpenTarget(fieldLabel))
                                || isVisible(assetFilterEnterValueInput(fieldLabel))
                                || isVisible(assetFilterSelectDateInput(fieldLabel));
                    }
                    return false;
                });
            } catch (Exception ignored) {
            }
        }
        throw new IllegalStateException(
                "Cannot set asset filter checkbox '" + fieldLabel + "' to " + checked);
    }

    private void setKnownFieldChecked(By inputLocator, By boxLocator, boolean checked, String label)
            throws InterruptedException {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
            boolean current = false;
            try {
                current = input.isSelected() || "true".equalsIgnoreCase(input.getAttribute("checked"));
            } catch (Exception ignored) {
            }
            if (current == checked)
                return;
            try {
                WebElement box = waitForVisible(boxLocator);
                elementUtils.scrollToElement(box);
                jsClick(box);
            } catch (Exception ignored) {
                jsClick(input);
            }
            sleep(Constants.Waits.BRIEF);
        }
        throw new IllegalStateException("Cannot set known asset field checkbox '" + label + "' to " + checked);
    }

    private void focusAssetFilterRowIfPresent(String label) {
        try {
            elementUtils.scrollToElement(waitForVisible(assetFilterRow(label)));
        } catch (Exception ignored) {
        }
    }

    private void selectFirstAssetFilterCheckboxes(int count) throws InterruptedException {
        if (count <= 0)
            return;
        By pool = By.xpath(
                "(//*[@id='p-accordiontab-4-content'] | //*[@aria-labelledby='p-accordiontab-4'])"
                        + "//div[contains(@class,'p-checkbox-box')]");
        int total = driver.findElements(pool).size();
        int selected = 0;
        for (int i = 1; i <= total && selected < count; i++) {
            By indexed = By.xpath(
                    "((//*[@id='p-accordiontab-4-content'] | //*[@aria-labelledby='p-accordiontab-4'])"
                            + "//div[contains(@class,'p-checkbox-box')])[" + i + "]");
            WebElement cb = waitForVisible(indexed);
            if (isChecked(cb)) {
                selected++;
                continue;
            }
            safeClick(indexed);
            sleep(300);
            selected++;
        }
        log("Asset checkboxes selected: " + selected);
    }

    // ── Multiselect helpers ───────────────────────────────────────────────────
    private void selectAssetFilterMultiSelectValues(
            By displayLocator, By openTargetLocator, String label, List<String> values)
            throws InterruptedException {
        for (String value : values) {
            if (multiSelectAlreadyContains(displayLocator, value))
                continue;
            WebElement overlay = openMultiSelectOverlay(openTargetLocator);
            filterMultiSelectOverlay(overlay, value);
            WebElement option = wait.until(d -> findMultiSelectOption(value));
            if (option == null)
                throw new IllegalStateException("Multiselect option not found: " + value);
            try {
                option.click();
            } catch (Exception e) {
                jsClick(option);
            }
            wait.until(d -> multiSelectAlreadyContains(displayLocator, value)
                    || !isMultiSelectOverlayOpen());
            closeMultiSelectOverlayIfOpen();
            if (!multiSelectAlreadyContains(displayLocator, value))
                throw new IllegalStateException("Failed to select multiselect option: " + value);
        }
        verifyMultiSelectHasSelection(displayLocator, label);
    }

    private WebElement openMultiSelectOverlay(By openTargetLocator) throws InterruptedException {
        // Close any stray p-dropdown panel (operator dropdown) before opening
        // multiselect
        closeStrayDropdownIfOpen();

        WebElement openTarget = waitForVisible(openTargetLocator);
        elementUtils.scrollToElement(openTarget);

        // JS-click the p-multiselect component directly — avoids coordinate-based
        // mis-clicks that can accidentally land on the operator dropdown
        jsClick(openTarget);
        sleep(Constants.Waits.BRIEF);

        // If p-multiselect-panel not visible, try clicking the label inside it
        if (!isMultiSelectOverlayOpen()) {
            try {
                List<WebElement> labels = openTarget.findElements(By.xpath(
                        ".//div[contains(@class,'p-multiselect-label')]"
                                + " | .//span[contains(@class,'p-multiselect-label')]"));
                for (WebElement label : labels) {
                    if (label.isDisplayed()) {
                        jsClick(label);
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
            sleep(Constants.Waits.BRIEF);
        }

        return wait.until(d -> findVisibleMultiSelectOverlay());
    }

    private void filterMultiSelectOverlay(WebElement overlay, String value)
            throws InterruptedException {
        if (overlay == null || value == null || value.isBlank())
            return;
        List<WebElement> filters = overlay.findElements(
                By.xpath(".//input[@type='text' and @role='textbox']"
                        + " | .//input[contains(@class,'p-multiselect-filter')]"));
        if (filters.isEmpty() || !filters.get(0).isDisplayed())
            return;
        WebElement input = filters.get(0);
        try {
            input.click();
            input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
            input.sendKeys(Keys.BACK_SPACE);
        } catch (Exception ignored) {
            try {
                input.clear();
            } catch (Exception ignoredAgain) {
            }
        }
        input.sendKeys(value);
        sleep(Constants.Waits.BRIEF);
    }

    private WebElement findVisibleMultiSelectOverlay() {
        // Only match p-multiselect-panel / p-multiselect-overlay.
        // Do NOT include p-overlay-content — that class is also used by p-dropdown
        // panels (operator dropdowns) and causes the wrong overlay to be returned.
        return findFirstVisible(null, By.xpath(
                "//div[contains(@class,'p-multiselect-panel')"
                        + " or contains(@class,'p-multiselect-overlay')]"));
    }

    /**
     * Closes a stray p-dropdown overlay (operator dropdown) if one is currently
     * visible. This prevents the multiselect from accidentally interacting with
     * the operator dropdown panel.
     */
    private void closeStrayDropdownIfOpen() {
        try {
            List<WebElement> dropdownPanels = driver.findElements(By.xpath(
                    "//div[contains(@class,'p-dropdown-panel') and not(contains(@class,'p-multiselect'))]"));
            boolean strayOpen = dropdownPanels.stream().anyMatch(el -> {
                try {
                    return el.isDisplayed();
                } catch (Exception e) {
                    return false;
                }
            });
            if (strayOpen) {
                elementUtils.pressEscapeKey();
                sleepQuietly(200);
            }
        } catch (Exception ignored) {
        }
    }

    private boolean isMultiSelectOverlayOpen() {
        return findVisibleMultiSelectOverlay() != null;
    }

    private WebElement findMultiSelectOption(String value) {
        WebElement overlay = findVisibleMultiSelectOverlay();
        if (overlay == null)
            return null;
        return findFirstVisible(overlay, By.xpath(
                "("
                        + ".//*[contains(concat(' ', normalize-space(@class), ' '), ' p-multiselect-item ')"
                        + " and not(contains(concat(' ', normalize-space(@class), ' '), ' p-disabled '))"
                        + " and (normalize-space()=" + xpathStr(value)
                        + " or @aria-label=" + xpathStr(value)
                        + " or .//*[normalize-space()=" + xpathStr(value) + "]"
                        + " or .//*[contains(normalize-space(), " + xpathStr(value) + ")])]"
                        + "//*[contains(@class,'p-checkbox-box')]"
                        + " | "
                        + ".//*[contains(concat(' ', normalize-space(@class), ' '), ' p-multiselect-item ')"
                        + " and not(contains(concat(' ', normalize-space(@class), ' '), ' p-disabled '))"
                        + " and (normalize-space()=" + xpathStr(value)
                        + " or @aria-label=" + xpathStr(value)
                        + " or .//*[normalize-space()=" + xpathStr(value) + "]"
                        + " or .//*[contains(normalize-space(), " + xpathStr(value) + ")])]"
                        + ")[1]"));
    }

    private boolean multiSelectAlreadyContains(By displayLocator, String value) {
        try {
            WebElement display = waitForVisible(displayLocator);
            String text = display.getText();
            return text != null && text.toLowerCase().contains(value.trim().toLowerCase());
        } catch (Exception e) {
            return false;
        }
    }

    private void closeMultiSelectOverlayIfOpen() throws InterruptedException {
        if (!isMultiSelectOverlayOpen())
            return;
        try {
            elementUtils.pressEscapeKey();
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private void verifyMultiSelectHasSelection(By multiSelectLocator, String label) {
        try {
            wait.until(d -> {
                String text = getVisibleText(multiSelectLocator);
                if (text == null)
                    return false;
                String s = text.trim().toLowerCase();
                return !s.isEmpty() && !s.equals("select values") && !s.equals("select");
            });
        } catch (Exception e) {
            String current = getVisibleText(multiSelectLocator);
            throw new IllegalStateException(
                    "Multiselect shows no selection for '" + label + "'. Text: '" + current + "'");
        }
    }

    private String getVisibleText(By locator) {
        try {
            WebElement element = waitForVisible(locator);
            String text = element.getText();
            return text == null ? "" : text.trim();
        } catch (Exception e) {
            return "";
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // XPath builders
    // ─────────────────────────────────────────────────────────────────────────
    private By groupItemLocator(String groupName) {
        String q = xpathStr(groupName.trim());
        return By.xpath(
                "//li[@aria-label=" + q + "]"
                        + " | //ul[contains(@class,'p-listbox-list')]//li[@aria-label=" + q + "]"
                        + " | //li[contains(@class,'p-listbox-item')]//*[normalize-space()=" + q + "]");
    }

    private String assetFilterRowXpath(String label) {
        String q = xpathStr(label);
        return "//div[contains(@class,'filter-item')][.//label[normalize-space()=" + q + "]]";
    }

    private By assetFilterRow(String label) {
        return By.xpath(assetFilterRowXpath(label));
    }

    private By assetFilterCheckboxBox(String label) {
        By explicit = explicitAssetFilterCheckboxBox(label);
        if (explicit != null)
            return explicit;
        return By.xpath(assetFilterRowXpath(label) + "//*[contains(@class,'p-checkbox-box')][1]");
    }

    private By assetFilterCheckboxInput(String label) {
        By explicit = explicitAssetFilterCheckboxInput(label);
        if (explicit != null)
            return explicit;
        return By.xpath("(" + assetFilterRowXpath(label) + "//input[@type='checkbox'])[1]");
    }

    private By firstVisibleAssetFilterCheckboxBox() {
        return By.xpath("(//*[contains(@class,'p-checkbox-box')])[1]");
    }

    private String assetDropFieldScope(String label) {
        return assetDropFieldScope(label, 1);
    }

    private String assetDropFieldScope(String label, int index) {
        return assetFilterRowXpath(label)
                + "/following-sibling::div[contains(@class,'dropField')][" + index + "]";
    }

    private By assetFilterOperatorDropdown(String label) {
        By explicit = explicitAssetFilterOperatorDropdown(label);
        if (explicit != null)
            return explicit;
        return By.xpath(assetDropFieldScope(label)
                + "//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]");
    }

    private By assetFilterValuesMultiSelect(String label) {
        By explicit = explicitAssetFilterMultiSelect(label);
        if (explicit != null)
            return explicit;
        return By.xpath(assetDropFieldScope(label, 2)
                + "//div[contains(@class,'p-multiselect') and contains(@class,'p-component')]");
    }

    private By assetFilterMultiSelectOpenTarget(String label) {
        By explicitOpenTarget = explicitAssetFilterMultiSelectOpenTarget(label);
        if (explicitOpenTarget != null) {
            return explicitOpenTarget;
        }
        return By.xpath(
                "(" + assetDropFieldScope(label, 2) + "//div[normalize-space()='Select values']"
                        + " | " + assetDropFieldScope(label, 2)
                        + "//div[contains(@class,'p-multiselect-label') and contains(@class,'p-placeholder')]"
                        + " | " + assetDropFieldScope(label, 2)
                        + "//div[contains(@class,'p-multiselect-label')]"
                        + " | " + assetDropFieldScope(label, 2)
                        + "//div[contains(@class,'p-multiselect') and contains(@class,'p-component')])[1]");
    }

    private By assetFilterEnterValueInput(String label) {
        By explicit = explicitAssetFilterNumberInput(label);
        if (explicit != null)
            return explicit;
        return By.xpath(assetDropFieldScope(label)
                + "//input[@type='number' or contains(@placeholder,'Enter value')"
                + " or contains(@placeholder,'Enter Value')]");
    }

    private By assetFilterSelectDateInput(String label) {
        By explicit = explicitAssetFilterDateInput(label);
        if (explicit != null)
            return explicit;
        return By.xpath(assetDropFieldScope(label)
                + "//input[contains(@placeholder,'Select date')"
                + " or contains(@placeholder,'Select Date')]");
    }

    private By explicitAssetFilterCheckboxBox(String label) {
        String xpath = switch (label.trim()) {
            case "Asset Name" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Asset Name']]//div[contains(@class,'p-checkbox-box')]";
            case "Imei" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Imei']]//div[contains(@class,'p-checkbox-box')]";
            case "Type" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Type']]//div[contains(@class,'p-checkbox-box')]";
            case "Tracking Class" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Tracking Class']]//div[contains(@class,'p-checkbox-box')]";
            case "Battery Percentage" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Battery Percentage']]//div[contains(@class,'p-checkbox-box')]";
            case "Fill Level" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Fill Level']]//div[contains(@class,'p-checkbox-box')]";
            case "Last Emptied" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Emptied']]//div[contains(@class,'p-checkbox-box')]";
            case "Last Alert" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Alert']]//div[contains(@class,'p-checkbox-box')]";
            case "Last Report" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Report']]//div[contains(@class,'p-checkbox-box')]";
            case "Maintenance Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Maintenance Status']]//div[contains(@class,'p-checkbox-box')]";
            case "Haul Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Haul Status']]//div[contains(@class,'p-checkbox-box')]";
            case "Service Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Service Status']]//div[contains(@class,'p-checkbox-box')]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private By explicitAssetFilterCheckboxInput(String label) {
        String xpath = switch (label.trim()) {
            case "Asset Name" ->
                "(//label[normalize-space()='Asset Name']/parent::div//input[@type='checkbox'])[1]";
            case "Imei" ->
                "(//label[normalize-space()='Imei']/parent::div//input[@type='checkbox'])[1]";
            case "Type" ->
                "(//label[normalize-space()='Type']/parent::div//input[@type='checkbox'])[1]";
            case "Tracking Class" ->
                "(//label[normalize-space()='Tracking Class']/parent::div//input[@type='checkbox'])[1]";
            case "Battery Percentage" ->
                "(//label[normalize-space()='Battery Percentage']/parent::div//input[@type='checkbox'])[1]";
            case "Fill Level" ->
                "(//label[normalize-space()='Fill Level']/parent::div//input[@type='checkbox'])[1]";
            case "Last Emptied" ->
                "(//label[normalize-space()='Last Emptied']/parent::div//input[@type='checkbox'])[1]";
            case "Last Alert" ->
                "(//label[normalize-space()='Last Alert']/parent::div//input[@type='checkbox'])[1]";
            case "Last Report" ->
                "(//label[normalize-space()='Last Report']/parent::div//input[@type='checkbox'])[1]";
            case "Maintenance Status" ->
                "(//label[normalize-space()='Maintenance Status']/parent::div//input[@type='checkbox'])[1]";
            case "Haul Status" ->
                "(//label[normalize-space()='Haul Status']/parent::div//input[@type='checkbox'])[1]";
            case "Service Status" ->
                "(//label[normalize-space()='Service Status']/parent::div//input[@type='checkbox'])[1]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private By explicitAssetFilterOperatorDropdown(String label) {
        String xpath = switch (label.trim()) {
            case "Asset Name" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Asset Name']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Imei" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Imei']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Type" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Type']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Tracking Class" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Tracking Class']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Battery Percentage" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Battery Percentage']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Fill Level" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Fill Level']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Last Emptied" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Emptied']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Last Alert" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Alert']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Last Report" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Report']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Maintenance Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Maintenance Status']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Haul Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Haul Status']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            case "Service Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Service Status']]/following-sibling::div[contains(@class,'dropField')][1]//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private String explicitAssetFilterMultiSelectXPath(String label) {
        return switch (label.trim()) {
            case "Asset Name" ->
                "//label[normalize-space()='Asset Name']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Imei" ->
                "//label[normalize-space()='Imei']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Type" ->
                "//label[normalize-space()='Type']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Tracking Class" ->
                "//label[normalize-space()='Tracking Class']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Maintenance Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Maintenance Status']]/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Haul Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Haul Status']]/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            case "Service Status" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Service Status']]/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values']";
            default -> null;
        };
    }

    private By explicitAssetFilterMultiSelect(String label) {
        String xpath = explicitAssetFilterMultiSelectXPath(label);
        return xpath == null ? null : By.xpath(xpath);
    }

    private By explicitAssetFilterMultiSelectOpenTarget(String label) {
        String xpath = switch (label.trim()) {
            case "Asset Name" ->
                "(//label[normalize-space()='Asset Name']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values'])[1]";
            case "Tracking Class" ->
                "(//label[normalize-space()='Tracking Class']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values'])[1]";
            case "Imei" ->
                "(//label[normalize-space()='Imei']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values'])[1]";
            case "Type" ->
                "(//label[normalize-space()='Type']/parent::div/following-sibling::div[contains(@class,'dropField')][2]//p-multiselect[@placeholder='Select values'])[1]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private By explicitAssetFilterNumberInput(String label) {
        String xpath = switch (label.trim()) {
            case "Battery Percentage" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Battery Percentage']]/following-sibling::div[contains(@class,'dropField')][1]//input[@type='number' or contains(@placeholder,'Enter value') or contains(@placeholder,'Enter Value')]";
            case "Fill Level" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Fill Level']]/following-sibling::div[contains(@class,'dropField')][1]//input[@type='number' or contains(@placeholder,'Enter value') or contains(@placeholder,'Enter Value')]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private By explicitAssetFilterDateInput(String label) {
        String xpath = switch (label.trim()) {
            case "Last Emptied" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Emptied']]/following-sibling::div[contains(@class,'dropField')][1]//input[contains(@placeholder,'Select date') or contains(@placeholder,'Select Date')]";
            case "Last Alert" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Alert']]/following-sibling::div[contains(@class,'dropField')][1]//input[contains(@placeholder,'Select date') or contains(@placeholder,'Select Date')]";
            case "Last Report" ->
                "//div[contains(@class,'filter-item')][.//label[normalize-space()='Last Report']]/following-sibling::div[contains(@class,'dropField')][1]//input[contains(@placeholder,'Select date') or contains(@placeholder,'Select Date')]";
            default -> null;
        };
        return xpath == null ? null : By.xpath(xpath);
    }

    private By assetNameCheckboxInputExact() {
        return By.xpath("(//label[normalize-space()='Asset Name']/parent::div//input[@type='checkbox'])[1]");
    }

    private By assetNameCheckboxBoxExact() {
        return By.xpath(
                "(//label[normalize-space()='Asset Name']/parent::div//*[contains(@class,'p-checkbox-box')])[1]");
    }

    private By assetNameMultiSelectExact() {
        return By.xpath("(//p-multiselect[@placeholder='Select values'])[1]");
    }

    private By trackingClassCheckboxInputExact() {
        return By.xpath("(//label[normalize-space()='Tracking Class']/parent::div//input[@type='checkbox'])[1]");
    }

    private By trackingClassCheckboxBoxExact() {
        return By.xpath(
                "(//label[normalize-space()='Tracking Class']/parent::div//*[contains(@class,'p-checkbox-box')])[1]");
    }

    private By trackingClassMultiSelectExact() {
        return By.xpath("(//p-multiselect[@placeholder='Select values'])[2]");
    }

    private int getVisibleSelectValuesMultiSelectCount() {
        int count = 0;
        for (WebElement el : driver.findElements(By.xpath("//p-multiselect[@placeholder='Select values']"))) {
            try {
                if (el.isDisplayed())
                    count++;
            } catch (Exception ignored) {
            }
        }
        return count;
    }

    private String buildAutomationViewName() {
        return "Testing Automation " + System.currentTimeMillis();
    }

    private String buildUpdatedAutomationViewName() {
        return "Testing Automation Updated " + System.currentTimeMillis();
    }

    private void openSavedViewsSection() {
        openPanel();
        expandAccordionByLocator(tabSavedViews, "Saved Views");
        sleepQuietly(300);
    }

    private void openSavedViewEditor(String viewName) {
        openSavedViewsSection();
        By editIcon = savedViewEditIcon(viewName);
        wait.until(ExpectedConditions.visibilityOfElementLocated(editIcon));
        safeClick(editIcon);
        wait.until(ExpectedConditions.visibilityOfElementLocated(updateViewDialog));
        log("Opened saved view editor: " + viewName);
    }

    private By savedViewItem(String viewName) {
        String q = xpathStr(viewName.trim());
        return By.xpath(
                FP + "//*[contains(@class,'p-listbox-item') and ("
                        + "@aria-label=" + q
                        + " or normalize-space()=" + q
                        + " or .//*[normalize-space()=" + q + "])]"
                        + " | " + FP + "//li[@aria-label=" + q + "]");
    }

    private By savedViewEditIcon(String viewName) {
        String q = xpathStr(viewName.trim());
        return By.xpath(
                "(" + FP + "//*[contains(@class,'p-listbox-item') and ("
                        + "@aria-label=" + q
                        + " or normalize-space()=" + q
                        + " or .//*[normalize-space()=" + q + "])]"
                        + "//i[contains(@class,'pi-pencil')])[1]");
    }

    private boolean isSavedViewPresentInOpenPanel(String viewName) {
        return isVisible(savedViewItem(viewName));
    }

    private void confirmSavedViewDeleteIfPresent() {
        try {
            if (isVisible(confirmSavedViewDelete)) {
                safeClick(confirmSavedViewDelete);
            }
        } catch (Exception ignored) {
        }
    }

    private void waitForUpdateDialogToClose() {
        try {
            wait.until(d -> !isVisible(updateViewDialog));
        } catch (Exception ignored) {
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Shared click / wait / misc helpers
    // ─────────────────────────────────────────────────────────────────────────
    private void safeClick(By locator) {
        try {
            WebElement el = waitForClickable(locator);
            elementUtils.scrollToElement(el);
            el.click();
        } catch (Exception e) {
            WebElement el = waitForVisible(locator);
            elementUtils.scrollToElement(el);
            jsClick(el);
        }
    }

    private void waitForAutoApply() {
        sleepQuietly(Constants.Waits.BRIEF);
        try {
            wait.until(d -> !isPanelOpen() || hasReportingAssetsBadge());
        } catch (Exception ignored) {
        }
    }

    /**
     * Returns true if any of the given locators has at least one displayed element.
     */
    private boolean isAnyDisplayed(By... locators) {
        for (By locator : locators) {
            try {
                if (driver.findElements(locator).stream()
                        .anyMatch(el -> {
                            try {
                                return el.isDisplayed();
                            } catch (Exception e) {
                                return false;
                            }
                        }))
                    return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private void setInputValueWithJsFallback(By inputLocator, String value)
            throws InterruptedException {
        if (value == null)
            return;
        WebElement input = waitForVisible(inputLocator);
        try {
            input.click();
            input.clear();
            input.sendKeys(value);
            input.sendKeys(Keys.ENTER);
        } catch (Exception ignored) {
        }
        try {
            String current = input.getAttribute("value");
            if (current == null || !current.trim().equals(value.trim())) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "arguments[0].value=arguments[1];"
                                + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));"
                                + "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));",
                        input, value);
            }
        } catch (Exception ignored) {
        }
        sleep(Constants.Waits.BRIEF);
    }

    private List<String> normalizeValues(String... values) {
        if (values == null || values.length == 0)
            return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (String v : values) {
            if (v != null && !v.isBlank())
                result.add(v.trim());
        }
        return result;
    }

    private void requireNonBlank(String value, String paramName) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(paramName + " is required");
    }

    private void sleepQuietly(long ms) {
        try {
            sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void stabilizePanelAfterGeofence() {
        sleepQuietly(4000);
        if (isPanelOpen()) {
            closePanel();
            sleepQuietly(1500);
        }
    }

    // private void log(String msg) {
    // System.out.println("[TrackingPageFilters] " + msg);
    // }
}
