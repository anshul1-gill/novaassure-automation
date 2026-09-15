package com.dits.novaassure.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the Request module (/request/).
 *
 * <p>Page layout:
 * <ul>
 *   <li>HAUL section        – Asset Name | Address | Request Type   | Status | Request Date | Closed Date</li>
 *   <li>MAINTENANCE section – Asset Name | Address | Maintenance Type | Status | Request Date | Closed Date</li>
 * </ul>
 *
 * <p>Add-Request modal (blue + button per section):
 * <ul>
 *   <li>Type          – disabled (pre-set by which button was clicked)</li>
 *   <li>Asset         – single-select, placeholder div contains text "Select asset"</li>
 *   <li>Request Date  – date-picker</li>
 *   <li>Notify User(s)– multi-select, placeholder class "p-multiselect-label p-placeholder"</li>
 *   <li>Submit</li>
 * </ul>
 *
 * <p>Status chips: PENDING | COMPLETED | CANCELED | EXPIRED
 */
public class RequestPage extends CustomerAssetsBase {

    // ── Sidebar ──────────────────────────────────────────────────────────────
    private final By requestSidebarLink =
            By.xpath("//a[.//span[normalize-space()='Request']]");

    private final By breadcrumbRequest =
            By.xpath("//*[normalize-space()='Request' and (self::span or self::li or self::a)]");

    // ── Section headings ─────────────────────────────────────────────────────
    private final By haulHeading =
            By.xpath("//*[normalize-space()='HAUL']");

    private final By maintenanceHeading =
            By.xpath("//*[normalize-space()='MAINTENANCE']");

    // ── Section (+) buttons ──────────────────────────────────────────────────
    /**
     * Blue (+) button in the HAUL section header row.
     * Opens the Add-Request modal with Type pre-set to "Haul" (disabled).
     */
    private final By haulAddButton =
            By.xpath("(//*[normalize-space()='HAUL']/following-sibling::button"
                    + " | //*[normalize-space()='HAUL']/..//button"
                    + " | //*[normalize-space()='HAUL']/ancestor::div[1]//button)[1]");

    /** Blue (+) button in the MAINTENANCE section header row. */
    private final By maintenanceAddButton =
            By.xpath("(//*[normalize-space()='MAINTENANCE']/following-sibling::button"
                    + " | //*[normalize-space()='MAINTENANCE']/..//button"
                    + " | //*[normalize-space()='MAINTENANCE']/ancestor::div[1]//button)[1]");

    // ── Modal – structural locators ──────────────────────────────────────────

    /** Proxy for "modal is open" – Submit button visibility. */
    private final By modalSubmitButton =
            By.xpath("//div[contains(@class,'p-dialog')]"
                    + "//button[normalize-space()='Submit' or .//span[normalize-space()='Submit']]");

    /**
     * Close (X) button of the p-dialog header.
     * PrimeNG renders this as a button with class p-dialog-header-close.
     * Aria-label may or may not be set depending on version.
     */
    private final By modalCloseButton =
            By.xpath("//div[contains(@class,'p-dialog-header')]"
                    + "//button[contains(@class,'p-dialog-header-close')"
                    + " or contains(@aria-label,'ose')"          // 'Close' or 'close'
                    + " or .//span[contains(@class,'pi-times')]]"
                    + " | //div[contains(@class,'p-dialog')]//button[contains(@class,'p-link')]"
                    + "[.//span[contains(@class,'pi-times') or contains(@class,'close')]]");

    /**
     * Asset dropdown inside the modal.
     * Primary: the div whose text content is "Select asset" (placeholder).
     * Fallback: first p-dropdown after the "Asset" label.
     */
    private final By modalAssetDropdown =
            By.xpath("//div[contains(@class,'p-dialog')]//div[contains(text(),'Select asset')]"
                    + " | //div[contains(@class,'p-dialog')]"
                    + "//*[normalize-space()='Asset']/following::div[contains(@class,'p-dropdown') or contains(@class,'p-multiselect')][1]");

    /** Request Date input inside the modal. */
    private final By modalRequestDateInput =
            By.xpath("//div[contains(@class,'p-dialog')]"
                    + "//input[@type='text' and contains(@class,'p-inputtext')]"
                    + " | //div[contains(@class,'p-dialog')]//p-calendar//input");

    /** Maintenance Type dropdown trigger inside the modal. */
    private final By modalMaintTypeDropdown =
            By.xpath("//div[contains(@class,'p-dialog')]//div[contains(text(),'Select Maint Type')]"
                    + " | //div[contains(@class,'p-dialog')]"
                    + "//*[normalize-space()='Maintenance Type']/following::div[contains(@class,'p-dropdown')][1]");

    /**
     * Notify User(s) multi-select trigger.
     * Primary: the placeholder div with exact class attribute.
     * Fallback: first p-multiselect element after the Notify label.
     */
    private final By modalNotifyUsersDropdown =
            By.xpath("//div[contains(@class,'p-dialog')]"
                    + "//div[@class='p-multiselect-label p-placeholder']"
                    + " | //div[contains(@class,'p-dialog')]"
                    + "//*[contains(normalize-space(),'Notify')]"
                    + "/following::div[contains(@class,'p-multiselect')][1]");

    /**
     * Asset dropdown options scoped to the p-dropdown-panel overlay.
     * PrimeNG teleports the panel to body level, so we scope to the panel class only.
     */
    private final By assetDropdownPanel =
            By.xpath("//div[contains(@class,'p-dropdown-panel') or contains(@class,'p-multiselect-panel')]");

    // ── Table rows ───────────────────────────────────────────────────────────

    /** Data rows in the HAUL section table. */
    private final By haulTableRows =
            By.xpath("(//*[normalize-space()='HAUL']"
                    + "/following::*[contains(@class,'p-datatable')][1]//tr[td]"
                    + " | //*[normalize-space()='HAUL']/following::table[1]//tr[td])"
                    + "[position() < 100]");

    /** Data rows in the MAINTENANCE section table. */
    private final By maintenanceTableRows =
            By.xpath("(//*[normalize-space()='MAINTENANCE']"
                    + "/following::*[contains(@class,'p-datatable')][1]//tr[td]"
                    + " | //*[normalize-space()='MAINTENANCE']/following::table[1]//tr[td])"
                    + "[position() < 100]");

    // ── Toast / confirmation ─────────────────────────────────────────────────

    private final By errorToast =
            By.xpath("//div[contains(@class,'p-toast-message-error')]");

    private final By toastMessage =
            By.xpath("//div[contains(@class,'p-toast-message')]"
                    + " | //p-toast//div[contains(@class,'p-toast-detail')]");

    private final By confirmYesButton =
            By.xpath("(//div[contains(@class,'p-dialog') or contains(@class,'p-confirmdialog')]"
                    + "//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'])[last()]"
                    + " | (//button[@type='button' and normalize-space()='Yes'])[last()]");

    // ─────────────────────────────────────────────────────────────────────────

    public RequestPage(WebDriver driver) {
        super(driver);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Navigation
    // ══════════════════════════════════════════════════════════════════════════

    /** Clicks the Request sidebar link and waits for the page to load. */
    public void openRequestPageFromSidebar() throws InterruptedException {
        elementUtils.safeClick(requestSidebarLink);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/request"),
                ExpectedConditions.visibilityOfElementLocated(haulHeading)));
        sleep(1000);
        elementUtils.waitForDocumentReady();
    }

    /** Navigates directly to /request/ without using the sidebar. */
    public void navigateToRequestPage() throws InterruptedException {
        String base = driver.getCurrentUrl().replaceAll("/request.*", "");
        driver.get(base + "/request/");
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(haulHeading),
                ExpectedConditions.visibilityOfElementLocated(maintenanceHeading)));
        sleep(800);
        elementUtils.waitForDocumentReady();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Page-state checks
    // ══════════════════════════════════════════════════════════════════════════

    /** @return true if the current URL contains "/request". */
    public boolean isOnRequestPage() {
        return driver.getCurrentUrl().contains("/request");
    }

    /** @return true if the HAUL section heading is visible. */
    public boolean isHaulSectionVisible() {
        return isVisible(haulHeading);
    }

    /** @return true if the MAINTENANCE section heading is visible. */
    public boolean isMaintenanceSectionVisible() {
        return isVisible(maintenanceHeading);
    }

    /** @return true if the breadcrumb Request label is visible. */
    public boolean isBreadcrumbRequestVisible() {
        return isVisible(breadcrumbRequest);
    }

    /** @return number of visible rows in the HAUL table. */
    public int getHaulRowCount() {
        return driver.findElements(haulTableRows).size();
    }

    /** @return number of visible rows in the MAINTENANCE table. */
    public int getMaintenanceRowCount() {
        return driver.findElements(maintenanceTableRows).size();
    }

    /** @return true if any error toast is visible. */
    public boolean hasErrorToast() {
        return isVisible(errorToast);
    }

    /** @return true if any toast (success or error) is visible. */
    public boolean hasToastMessage() {
        return isVisible(toastMessage);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Modal – open / close
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Clicks the (+) button in the HAUL section.
     * Type is pre-set to "Haul" and disabled inside the modal.
     */
    public void clickAddHaulRequest() throws InterruptedException {
        elementUtils.safeClick(haulAddButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalSubmitButton));
        sleep(600);
    }

    /**
     * Clicks the (+) button in the MAINTENANCE section.
     * Type is pre-set to "Maintenance" and disabled inside the modal.
     */
    public void clickAddMaintenanceRequest() throws InterruptedException {
        elementUtils.safeClick(maintenanceAddButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalSubmitButton));
        sleep(600);
    }

    /** @return true if the Add-Request modal is open. */
    public boolean isRequestModalOpen() {
        return isVisible(modalSubmitButton);
    }

    /** @return true if the Asset dropdown is visible inside the modal. */
    public boolean isModalAssetDropdownVisible() {
        return isVisible(modalAssetDropdown);
    }

    /** @return true if the Request Date field is visible inside the modal. */
    public boolean isModalRequestDateVisible() {
        return isVisible(modalRequestDateInput);
    }

    /** @return true if the Notify User(s) multi-select is visible inside the modal. */
    public boolean isModalNotifyUsersVisible() {
        return isVisible(modalNotifyUsersDropdown);
    }

    /** @return true if the Submit button is visible inside the modal. */
    public boolean isModalSubmitButtonVisible() {
        return isVisible(modalSubmitButton);
    }

    /**
     * Closes the modal without submitting.
     * Tries clicking the X button first; falls back to Escape key if the button
     * is not found or not clickable within the timeout.
     */
    public void closeRequestModal() throws InterruptedException {
        try {
            doClick(waitForClickable(modalCloseButton));
        } catch (Exception e) {
            // Fallback: press Escape – always closes PrimeNG dialogs
            try {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            } catch (Exception ignored) { }
        }
        sleep(500);
        // Wait until the modal is gone
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(modalSubmitButton));
        } catch (Exception ignored) { }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Modal – field interactions
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Opens the Asset dropdown and selects the asset matching {@code assetName}
     * by its {@code aria-label} on the {@code <li>} option element.
     *
     * <p>XPath: {@code //li[@aria-label='<assetName>']}
     *
     * @param assetName aria-label value, e.g. "Sonar test".
     */
    public void selectAssetByName(String assetName) throws InterruptedException {
        openAssetDropdown();
        By opt = By.xpath("//div[contains(@class,'p-dropdown-panel') or contains(@class,'p-multiselect-panel')]//li[@aria-label=" + xpathStr(assetName) + "]");
        WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(opt));
        doClick(option);
        sleep(400);
        closeAssetDropdownIfMultiselect();
    }

    /**
     * Opens the Asset dropdown and selects the first asset from {@code assetNames}
     * found in the dropdown panel (matched by {@code aria-label}).
     * Falls back to the first visible option in the panel if none of the names match.
     *
     * @param assetNames Ordered list of asset names to try.
     * @return The name of the asset that was selected, or {@code null} if the panel is empty.
     */
    public String selectAssetFromList(List<String> assetNames) throws InterruptedException {
        openAssetDropdown();

        String selectedName = null;

        // Try each name from the priority list
        for (String name : assetNames) {
            By opt = By.xpath(
                    "//div[contains(@class,'p-dropdown-panel') or contains(@class,'p-multiselect-panel')]//li[@aria-label=" + xpathStr(name) + "]");
            List<WebElement> found = driver.findElements(opt);
            WebElement visible = found.stream()
                    .filter(el -> { try { return el.isDisplayed(); } catch (Exception e) { return false; } })
                    .findFirst().orElse(null);
            if (visible != null) {
                doClick(visible);
                sleep(400);
                System.out.println("[RequestPage] Asset selected by aria-label: " + name);
                selectedName = name;
                break;
            }
        }

        if (selectedName == null) {
            // Fallback: pick the first li inside the panel that has non-blank text
            By fallbackOpts = By.xpath("//div[contains(@class,'p-dropdown-panel') or contains(@class,'p-multiselect-panel')]//li[@role='option']");
            for (WebElement el : driver.findElements(fallbackOpts)) {
                try {
                    if (el.isDisplayed() && !el.getText().isBlank()) {
                        String text = el.getText().trim();
                        doClick(el);
                        sleep(400);
                        System.out.println("[RequestPage] Asset selected (fallback): " + text);
                        selectedName = text;
                        break;
                    }
                } catch (Exception ignored) { }
            }
        }

        closeAssetDropdownIfMultiselect();
        return selectedName;
    }

    /**
     * Opens the Maintenance Type dropdown and selects the first matching option from {@code types}.
     * Falls back to the first available option if none match.
     *
     * @param types List of preferred maintenance type names.
     * @return Selected maintenance type name, or {@code null} if none selected.
     */
    public String selectMaintenanceType(List<String> types) throws InterruptedException {
        doClick(waitForClickable(modalMaintTypeDropdown));
        sleep(500);

        By panel = By.xpath("//div[contains(@class,'p-dropdown-panel')]");
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(panel));
        } catch (Exception ignored) { }

        // Try priority types
        for (String type : types) {
            By opt = By.xpath("//div[contains(@class,'p-dropdown-panel')]//li[@aria-label=" + xpathStr(type) + "]"
                    + " | //div[contains(@class,'p-dropdown-panel')]//li[normalize-space()=" + xpathStr(type) + "]");
            List<WebElement> found = driver.findElements(opt);
            WebElement visible = found.stream()
                    .filter(el -> { try { return el.isDisplayed(); } catch (Exception e) { return false; } })
                    .findFirst().orElse(null);
            if (visible != null) {
                doClick(visible);
                sleep(400);
                System.out.println("[RequestPage] Maintenance Type selected: " + type);
                return type;
            }
        }

        // Fallback: pick the first option
        By fallbackOpts = By.xpath("//div[contains(@class,'p-dropdown-panel')]//li[@role='option']");
        for (WebElement el : driver.findElements(fallbackOpts)) {
            try {
                if (el.isDisplayed() && !el.getText().isBlank()) {
                    String text = el.getText().trim();
                    doClick(el);
                    sleep(400);
                    System.out.println("[RequestPage] Maintenance Type selected (fallback): " + text);
                    return text;
                }
            } catch (Exception ignored) { }
        }
        return null;
    }

    /**
     * Opens the Notify User(s) multi-select and selects the user matching
     * {@code userName} by the span text.
     *
     * <p>XPath: {@code //span[@class='ng-star-inserted'][normalize-space()='<userName>']}
     *
     * @param userName Display name, e.g. "Anshul Gill".
     */
    public void selectNotifyUser(String userName) throws InterruptedException {
        selectNotifyUsers(List.of(userName));
    }

    /**
     * Opens the Notify User(s) multi-select and selects each user in {@code userNames}.
     * The panel is opened once; each user is clicked individually.
     *
     * @param userNames List of display names to select.
     */
    public void selectNotifyUsers(List<String> userNames) throws InterruptedException {
        doClick(waitForClickable(modalNotifyUsersDropdown));
        sleep(600);

        for (String userName : userNames) {
            By userOption = By.xpath(
                    "//div[contains(@class,'p-multiselect-panel')]"
                    + "//span[@class='ng-star-inserted'][normalize-space()=" + xpathStr(userName) + "]"
                    + " | //div[contains(@class,'p-multiselect-panel')]"
                    + "//li[normalize-space()=" + xpathStr(userName) + "]"
                    + " | //div[contains(@class,'p-multiselect-panel')]"
                    + "//*[normalize-space()=" + xpathStr(userName) + "]");
            try {
                WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(userOption));
                doClick(option);
                sleep(300);
                System.out.println("[RequestPage] Notify user selected: " + userName);
            } catch (Exception e) {
                System.out.println("[RequestPage] Notify user not found in panel: " + userName);
            }
        }

        // Close the multi-select panel (click the trigger again or press Escape)
        try {
            sleep(300);
            By panel = By.xpath("//div[contains(@class,'p-multiselect-panel')]");
            if (!driver.findElements(panel).isEmpty()) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                sleep(300);
            }
        } catch (Exception ignored) { }
    }

    /** Submits the Add-Request form. */
    public void submitRequestModal() throws InterruptedException {
        doClick(waitForClickable(modalSubmitButton));
        sleep(500);
        clickConfirmYesIfPresent();
        sleep(500);
        elementUtils.waitForDocumentReady();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Status management
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * In the HAUL table, finds the first PENDING row for {@code assetName},
     * clicks its status chip, selects {@code targetStatus} (COMPLETED or CANCELED),
     * and confirms any confirmation dialog.
     */
    public void changeHaulRequestStatus(String assetName, String targetStatus)
            throws InterruptedException {
        clickStatusChipInSection("HAUL", assetName, "PENDING", targetStatus);
    }

    /**
     * In the MAINTENANCE table, finds the first PENDING row for {@code assetName},
     * clicks its status chip, selects {@code targetStatus}, and confirms.
     */
    public void changeMaintenanceRequestStatus(String assetName, String targetStatus)
            throws InterruptedException {
        clickStatusChipInSection("MAINTENANCE", assetName, "PENDING", targetStatus);
    }

    /**
     * @deprecated Use {@link #changeHaulRequestStatus(String, String)}.
     *             Kept for backward compatibility.
     */
    @Deprecated
    public void updateLatestPendingHaulRequestStatus(String assetName, String targetStatus)
            throws InterruptedException {
        changeHaulRequestStatus(assetName, targetStatus);
    }

    /**
     * @deprecated Use {@link #changeMaintenanceRequestStatus(String, String)}.
     *             Kept for backward compatibility.
     */
    @Deprecated
    public void updateLatestPendingMaintenanceRequestStatus(String assetName, String targetStatus)
            throws InterruptedException {
        changeMaintenanceRequestStatus(assetName, targetStatus);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Visibility / status helpers
    // ══════════════════════════════════════════════════════════════════════════

    /** @return true if a HAUL row for the asset with the given status is visible. */
    public boolean isHaulRequestVisibleWithStatus(String assetName, String status) {
        return isVisible(rowWithStatus(assetName, status));
    }

    /** @return true if a MAINTENANCE row for the asset with the given status is visible. */
    public boolean isMaintenanceRequestVisibleWithStatus(String assetName, String status) {
        return isVisible(rowWithStatus(assetName, status));
    }

    /**
     * Returns all status chip texts inside the HAUL section.
     * Uses a bounded XPath that stops before the MAINTENANCE heading.
     */
    public List<String> getHaulStatusValues() {
        // Collect chips that appear after HAUL heading but before MAINTENANCE heading
        By chips = By.xpath(
                "//*[normalize-space()='HAUL']/following::*[contains(@class,'custom-status')]"
                + "[count(./preceding::*[normalize-space()='MAINTENANCE']) = 0]"
                + "[position() < 50]");
        return collectChipTexts(chips);
    }

    /**
     * Returns all status chip texts inside the MAINTENANCE section.
     * Uses a bounded XPath anchored from the MAINTENANCE heading.
     */
    public List<String> getMaintenanceStatusValues() {
        By chips = By.xpath(
                "//*[normalize-space()='MAINTENANCE']/following::*[contains(@class,'custom-status')]"
                + "[position() < 50]");
        return collectChipTexts(chips);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Private helpers
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Opens the asset dropdown and waits for its panel to appear.
     */
    private void openAssetDropdown() throws InterruptedException {
        doClick(waitForClickable(modalAssetDropdown));
        sleep(500);
        // Wait until the dropdown panel is visible
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(assetDropdownPanel));
        } catch (Exception ignored) { }
    }

    private void closeAssetDropdownIfMultiselect() throws InterruptedException {
        try {
            sleep(300);
            By panel = By.xpath("//div[contains(@class,'p-multiselect-panel')]");
            if (!driver.findElements(panel).isEmpty()) {
                driver.findElement(By.tagName("body")).sendKeys(org.openqa.selenium.Keys.ESCAPE);
                sleep(300);
            }
        } catch (Exception ignored) { }
    }

    /**
     * Locates the first row in the given section that contains {@code assetName}
     * and the {@code currentStatus} chip, clicks the chip, picks {@code targetStatus},
     * and confirms any dialog.
     */
    private void clickStatusChipInSection(String section, String assetName,
            String currentStatus, String targetStatus) throws InterruptedException {

        requireNonBlank(assetName, "assetName");
        requireNonBlank(targetStatus, "targetStatus");
        String normTarget = normalizeStatus(targetStatus);

        // Build the row locator scoped to the section
        // Strategy: find the section heading, then search in the following datatable body
        By rowLocator = By.xpath(
                "(//*[normalize-space()=" + xpathStr(section) + "]"
                + "/following::*[contains(@class,'p-datatable-tbody')]//tr"
                + "[.//*[normalize-space()=" + xpathStr(assetName.trim()) + "]"
                + " and .//*[normalize-space()='" + currentStatus + "']])[1]"
                + " | (//*[normalize-space()=" + xpathStr(section) + "]"
                + "/following::table//tr"
                + "[./*[normalize-space()=" + xpathStr(assetName.trim()) + "]"
                + " or .//*[normalize-space()=" + xpathStr(assetName.trim()) + "]]"
                + "[.//*[normalize-space()='" + currentStatus + "']])[1]");

        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));

        // Click the status chip inside that specific row
        By statusChipInRow = By.xpath(
                ".//*[contains(@class,'custom-status') and normalize-space()='" + currentStatus + "']"
                + " | .//span[normalize-space()='" + currentStatus + "']"
                + " | .//td[.//*[normalize-space()='" + currentStatus + "']]//*[normalize-space()='" + currentStatus + "']");
        WebElement chip = waitUntilChildVisible(row, statusChipInRow);
        doClick(chip);
        sleep(500);

        // Select the target status from the overlay
        By targetOption = statusOption(normTarget);
        WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(targetOption));
        doClick(option);
        sleep(400);

        clickConfirmYesIfPresent();

        // Wait for the status update to reflect
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(rowWithStatus(assetName, normTarget)),
                ExpectedConditions.visibilityOfElementLocated(toastMessage)));
        elementUtils.waitForDocumentReady();
        sleep(500);
    }

    private By rowWithStatus(String assetName, String status) {
        String s = normalizeStatus(status);
        return By.xpath("(//*[normalize-space()=" + xpathStr(assetName.trim()) + "]"
                + "/ancestor::*[self::tr or self::div]"
                + "[.//*[normalize-space()=" + xpathStr(s) + "]][1])[1]");
    }

    private By statusOption(String status) {
        if ("CANCELED".equals(status)) {
            return By.xpath(
                    "//li[@role='option' and @aria-label='CANCELED']//span[normalize-space()='CANCELED']"
                    + " | //li[@role='option'][normalize-space()='CANCELED']"
                    + " | //li[.//span[normalize-space()='CANCELED']]");
        }
        return By.xpath(
                "(//li[@role='option'][normalize-space()=" + xpathStr(status) + "]"
                + " | //li[.//span[normalize-space()=" + xpathStr(status) + "]]"
                + " | //div[contains(@class,'p-dropdown-item')][normalize-space()=" + xpathStr(status) + "])[last()]");
    }

    private String normalizeStatus(String status) {
        String s = status.trim().toUpperCase();
        return "CANCELLED".equals(s) ? "CANCELED" : s;
    }

    private List<String> collectChipTexts(By locator) {
        List<String> result = new ArrayList<>();
        for (WebElement el : driver.findElements(locator)) {
            try {
                String text = el.getText().trim();
                if (!text.isEmpty()) result.add(text);
            } catch (Exception ignored) { }
        }
        return result;
    }

    private void doClick(WebElement element) {
        try {
            elementUtils.doClickWeBElement(element);
        } catch (Exception ignored) {
            jsClick(element);
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    private void clickConfirmYesIfPresent() throws InterruptedException {
        try {
            org.openqa.selenium.support.ui.WebDriverWait quickWait =
                    new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(2));
            WebElement yes = quickWait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
            doClick(yes);
            sleep(500);
        } catch (Exception ignored) { }
    }
}
