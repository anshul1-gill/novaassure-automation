package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.dits.novaassure.constants.Constants;

class CustomerAssetsListing extends CustomerAssetsBase {

    private final By btnAddAsset = By.xpath(
            "//button[.//span[contains(@class,'p-button-label') and normalize-space()='Asset']]"
                    + " | //button[.//span[normalize-space()='Asset'] and contains(@class,'p-button')]");
    private final By inputSearchAssets = By.xpath(
            "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]");
    private final By firstAssetRow = By.xpath("(//tr[contains(@class,'p-selectable-row')])[1]");

    private final By btnActionsListing = By.xpath(
            "//button[normalize-space()='Actions' or .//span[normalize-space()='Actions']]"
                    + " | //a[normalize-space()='Actions' or .//span[normalize-space()='Actions']]");
    private final By menuViewGroupedAssets = By.xpath("//a[.//span[normalize-space()='View Grouped Assets']]");
    private final By menuBulkAction = By.xpath("//a[.//span[contains(text(),'Bulk Action')]]");
    private final By btnProceed = By.xpath("//button[.//span[contains(text(),'Proceed')]]");

    private final By headerSelectAllCheckbox = By.xpath(
            "//th//p-tableheadercheckbox//div[@role='checkbox' and contains(@class,'p-checkbox-box')]"
                    + " | //th[1]//div[contains(@class,'p-checkbox')]//div[@role='checkbox' and contains(@class,'p-checkbox-box')]"
                    + " | //div[contains(@class,'p-datatable-header')]//div[contains(@class,'p-checkbox')]//div[@role='checkbox' and contains(@class,'p-checkbox-box')]");

    private final By requestDialog = By.xpath(
            "//div[contains(@class,'p-dialog') and not(contains(@style,'display: none'))]"
                    + "[.//span[contains(@class,'p-dialog-title') and normalize-space()='Request']"
                    + " or .//*[normalize-space()='Request']]");

    private final By summaryOkButton = By.xpath(
            "(//button[.//span[normalize-space()='OK'] or normalize-space()='OK'"
                    + " or .//span[normalize-space()='Ok'] or normalize-space()='Ok'])[last()]");

    private final By visibleMenuOverlay = By.xpath(
            "//div[(contains(@class,'p-menu') or contains(@class,'p-tieredmenu')"
                    + " or contains(@class,'p-contextmenu') or contains(@class,'p-overlaypanel'))"
                    + " and not(contains(@style,'display: none')) and not(contains(@style,'display:none'))]");

    private final By confirmYesButtonGeneric = By.xpath(
            "(//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'])[last()]");
    private final By confirmNoButtonGeneric = By.xpath(
            "(//button[.//span[normalize-space()='No'] or normalize-space()='No'])[last()]");

    private final By confirmYesButton = By.xpath(
            "(//div[contains(@class,'p-dialog') or contains(@class,'p-confirm-dialog') or contains(@class,'p-confirmdialog') or contains(@class,'p-confirmdialog')]"
                    + "//button[.//span[normalize-space()='Yes'] or normalize-space()='Yes'"
                    + " or .//span[normalize-space()='Confirm'] or normalize-space()='Confirm'"
                    + " or .//span[normalize-space()='Delete'] or normalize-space()='Delete'])[last()]");

    private final By toastMessage = By.xpath(
            "//p-toast//div[contains(@class,'p-toast-message')]"
                    + " | //div[contains(@class,'p-toast')]//div[contains(@class,'p-toast-detail')]");
    private final By inputName = By.xpath("//input[@id='field-0']");

    private final By visibleMultiSelectPanel = By.xpath(
            "//div[contains(@class,'p-multiselect-panel')"
                    + "      and not(contains(@style,'display: none'))"
                    + "      and not(contains(@style,'display:none'))]");
    private final By panelHeaderCheckboxBox = By.xpath(
            ".//div[contains(@class,'p-multiselect-header')]"
                    + "//div[@role='checkbox' and contains(@class,'p-checkbox-box')]");

    CustomerAssetsListing(org.openqa.selenium.WebDriver driver) {
        super(driver);
    }

    void navigateToAssets() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.matches(".*\\/asset(\\?.*)?$")) {
            waitForAssetsPageReady();
            log("Navigated to Assets page. URL: " + driver.getCurrentUrl());
            return;
        }

        driver.navigate().to(resolveBaseUrl() + "/asset");
        elementUtils.waitForDocumentReady();
        waitForAssetsPageReady();
        log("Navigated to Assets page. URL: " + driver.getCurrentUrl());
    }

    void clickAddAsset() throws InterruptedException {
        waitForAssetsPageReady();
        waitForClickable(btnAddAsset);
        elementUtils.safeClick(btnAddAsset);
        elementUtils.waitForDocumentReady();
        log("Clicked Add Asset button. URL: " + driver.getCurrentUrl());
    }

    boolean isAssetListPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("/asset")
                    && (elementUtils.isElementDisplayed(btnAddAsset)
                            || elementUtils.isElementDisplayed(firstAssetRow));
        } catch (Exception e) {
            return false;
        }
    }

    boolean isAssetVisibleInList(String assetName) {
        if (assetName == null || assetName.isBlank()) {
            return false;
        }
        By locator = By.xpath("//tr[contains(@class,'p-selectable-row')]"
                + "//*[normalize-space()=" + xpathStr(assetName) + "]");
        try {
            return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
        } catch (Exception e) {
            log("isAssetVisibleInList failed: " + e.getMessage());
            return false;
        }
    }

    void searchAsset(String searchText) throws InterruptedException {
        elementUtils.doSendKeysWithClear(inputSearchAssets, searchText);
        wait.until(driver -> driver.getCurrentUrl().contains("/asset"));
        log("Searched for asset: " + searchText);
    }

    int getDisplayedAssetRowCount() {
        try {
            By rowsLocator = By.xpath("//tr[contains(@class,'p-selectable-row')]");
            return (int) driver.findElements(rowsLocator).stream().filter(WebElement::isDisplayed).count();
        } catch (Exception e) {
            return 0;
        }
    }

    void toggleAssetActiveFromListing(String assetName, boolean confirmYes) throws InterruptedException {
        WebElement row = findAssetRowByName(assetName);
        WebElement powerBtn = row.findElement(By.xpath(".//button[.//span[contains(@class,'pi-power-off')]]"));
        jsClick(powerBtn);
        sleep(300);

        if (confirmYes) {
            clickConfirmYesIfPresent();
            waitForSaveToComplete();
        } else {
            clickConfirmNoIfPresent();
            elementUtils.waitForPrimeNGPanelsToClose();
        }

        log("Toggled active from listing for '" + assetName + "' confirmYes=" + confirmYes);
    }

    void selectAssetCheckboxFromListing(String assetName) throws InterruptedException {
        WebElement row = findAssetRowByName(assetName);
        WebElement checkbox = row.findElement(By.xpath(
                ".//div[contains(@class,'p-checkbox')]//div[@role='checkbox' and contains(@class,'p-checkbox-box')]"));

        String ariaChecked = checkbox.getAttribute("aria-checked");
        if (!"true".equalsIgnoreCase(ariaChecked)) {
            jsClick(checkbox);
            sleep(250);
        }

        log("Selected listing checkbox for '" + assetName + "'");
    }

    void selectAssetsForBulkActions(String... assetNames) throws InterruptedException {
        if (assetNames == null || assetNames.length == 0) {
            throw new IllegalArgumentException("assetNames are required");
        }

        navigateToAssets();
        clearAssetSearch();

        int selectedCount = 0;
        for (String assetName : assetNames) {
            if (assetName == null || assetName.isBlank()) {
                continue;
            }

            searchAsset(assetName);
            sleep(600);

            WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(assetRowLocator(assetName)));
            WebElement checkbox = row.findElement(By.xpath(
                    ".//div[contains(@class,'p-checkbox')]//div[@role='checkbox' and contains(@class,'p-checkbox-box')]"));

            if (!"true".equalsIgnoreCase(checkbox.getAttribute("aria-checked"))) {
                jsClick(checkbox);
                sleep(250);
            }

            selectedCount++;
            clearAssetSearch();
            sleep(400);
        }

        if (selectedCount == 0) {
            throw new IllegalStateException("No assets were selected for bulk actions");
        }

        log("Selected " + selectedCount + " assets for bulk actions.");
    }

    void searchAndSelectAssetsFromListing(String searchText, int minCount) throws InterruptedException {
        if (searchText == null || searchText.isBlank()) {
            throw new IllegalArgumentException("searchText is required");
        }
        if (minCount < 1) {
            throw new IllegalArgumentException("minCount must be >= 1");
        }

        navigateToAssets();
        searchAsset(searchText);
        sleep(900);

        By rowsLocator = By.xpath("//tr[contains(@class,'p-selectable-row')]");
        wait.until(driver -> driver.findElements(rowsLocator).stream().anyMatch(WebElement::isDisplayed));

        int selected = 0;
        List<WebElement> rows = driver.findElements(rowsLocator);
        for (WebElement row : rows) {
            if (!row.isDisplayed()) {
                continue;
            }
            String rowText = row.getText() == null ? "" : row.getText();
            if (!rowText.toLowerCase().contains(searchText.trim().toLowerCase())) {
                continue;
            }

            WebElement checkbox = row.findElement(By.xpath(
                    ".//div[contains(@class,'p-checkbox')]//div[@role='checkbox' and contains(@class,'p-checkbox-box')]"));
            if (!"true".equalsIgnoreCase(checkbox.getAttribute("aria-checked"))) {
                jsClick(checkbox);
                sleep(250);
            }
            selected++;
        }

        if (selected < minCount) {
            throw new IllegalStateException("Expected at least " + minCount + " assets selected for '"
                    + searchText + "', but selected " + selected);
        }

        log("Selected " + selected + " assets from listing for filter: " + searchText);
    }

    /**
     * Selects all currently-visible asset rows via the header select-all checkbox.
     * Does NOT apply any search filter, so it works when no filter variable is available
     * (e.g., when @BeforeClass setup is skipped/commented-out for an isolated test run).
     *
     * @param minCount minimum number of rows that must be visible; throws if fewer are found
     */
    void selectAllVisibleAssetsFromListing(int minCount) throws InterruptedException {
        if (minCount < 1) {
            throw new IllegalArgumentException("minCount must be >= 1");
        }

        navigateToAssets();
        sleep(900);

        By rowsLocator = By.xpath("//tr[contains(@class,'p-selectable-row')]");
        wait.until(driver -> driver.findElements(rowsLocator).stream().anyMatch(WebElement::isDisplayed));

        int visibleRows = getDisplayedAssetRowCount();
        if (visibleRows < minCount) {
            throw new IllegalStateException(
                    "Expected at least " + minCount + " visible assets on the listing, but found " + visibleRows);
        }

        WebElement selectAll = waitForClickable(headerSelectAllCheckbox);
        if (!isChecked(selectAll)) {
            jsClick(selectAll);
            sleep(300);
        }

        log("Selected all visible assets from listing (rows=" + visibleRows + ")");
    }

    void searchAndSelectAllAssetsFromListing(String searchText, int minCount) throws InterruptedException {
        if (searchText == null || searchText.isBlank()) {
            throw new IllegalArgumentException("searchText is required");
        }
        if (minCount < 1) {
            throw new IllegalArgumentException("minCount must be >= 1");
        }

        navigateToAssets();
        searchAsset(searchText);
        sleep(900);

        By rowsLocator = By.xpath("//tr[contains(@class,'p-selectable-row')]");
        wait.until(driver -> driver.findElements(rowsLocator).stream().anyMatch(WebElement::isDisplayed));

        int visibleRows = getDisplayedAssetRowCount();
        if (visibleRows < minCount) {
            throw new IllegalStateException(
                    "Expected at least " + minCount + " assets visible for '" + searchText + "', but found "
                            + visibleRows);
        }

        WebElement selectAll = waitForClickable(headerSelectAllCheckbox);
        if (!isChecked(selectAll)) {
            jsClick(selectAll);
            sleep(300);
        }

        log("Selected all assets from listing for filter: " + searchText + " (rows=" + visibleRows + ")");
    }

    void bulkDeleteAssetsBySearch(String searchText, int minCount) throws InterruptedException {
        searchAndSelectAllAssetsFromListing(searchText, minCount);
        bulkDeleteSelectedAssetsFromActions();

        try {
            wait.until(driver -> getDisplayedAssetRowCount() == 0);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Bulk delete did not remove all assets for search '" + searchText + "'. Remaining rows: "
                            + getDisplayedAssetRowCount());
        }

        log("Bulk delete verified for search: " + searchText);
    }

    void openActionsMenu() throws InterruptedException {
        waitForClickable(btnActionsListing);
        elementUtils.safeClick(btnActionsListing);
        wait.until(driver -> isVisible(visibleMenuOverlay));
        log("Opened Actions menu on listing.");
    }

    boolean isActionsMenuDisplayed() {
        return isVisible(visibleMenuOverlay);
    }

    void openViewGroupedAssetsFromActions() throws InterruptedException {
        openActionsMenu();
        waitForClickable(menuViewGroupedAssets);
        elementUtils.safeClick(menuViewGroupedAssets);
        sleep(400);

        try {
            if (isVisible(btnProceed)) {
                elementUtils.safeClick(btnProceed);
                sleep(300);
            }
        } catch (Exception ignored) {
        }

        elementUtils.waitForDocumentReady();
        wait.until(driver -> driver.getCurrentUrl().contains("/tracking/group-bins"));
        sleep(Constants.Waits.EXTRA_LONG);
        elementUtils.waitForDocumentReady();
        log("Opened View Grouped Assets. URL: " + driver.getCurrentUrl());
    }

    void openBulkActionRequestFromActions() throws InterruptedException {
        openBulkActionSubmenu();
        WebElement request = waitForMenuItem("request");
        elementUtils.doClickWeBElement(request);

        wait.until(driver -> isVisible(requestDialog));
        elementUtils.waitForDocumentReady();
        log("Opened Bulk Action -> Request modal.");
    }

    void openBulkActionUploadFromActions() throws InterruptedException {
        openBulkActionSubmenu();
        WebElement upload = waitForMenuItem("upload");
        elementUtils.doClickWeBElement(upload);
        sleep(Constants.Waits.MEDIUM);
        elementUtils.waitForDocumentReady();
        log("Opened Bulk Action -> Upload.");
    }

    void bulkUploadFile(String absoluteFilePath) throws InterruptedException {
        openBulkActionUploadFromActions();

        By fileInput = By.xpath("//input[@type='file']");
        try {
            WebElement input = wait.until(ExpectedConditions.presenceOfElementLocated(fileInput));
            input.sendKeys(absoluteFilePath);
            sleep(Constants.Waits.STANDARD);
            log("Uploaded file: " + absoluteFilePath);
        } catch (Exception e) {
            log("bulkUploadFile — file input failed: " + e.getMessage());
            return;
        }

        By uploadSubmit = By.xpath(
                "(//button[.//span[normalize-space()='Upload'] or .//span[normalize-space()='Submit']"
                        + " or .//span[normalize-space()='OK'] or .//span[normalize-space()='Ok']])[last()]");
        try {
            WebElement btn = shortWait.until(ExpectedConditions.elementToBeClickable(uploadSubmit));
            jsClick(btn);
            sleep(Constants.Waits.STANDARD);
        } catch (Exception e) {
            log("No upload submit button found — file may have auto-uploaded.");
        }

        clickConfirmYesIfPresent();

        try {
            if (isVisible(summaryOkButton)) {
                elementUtils.safeClick(summaryOkButton);
                sleep(Constants.Waits.BRIEF);
            }
        } catch (Exception ignored) {
        }

        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        log("Bulk upload completed.");
    }

    void bulkDeleteSelectedAssetsFromActions() throws InterruptedException {
        openBulkActionSubmenu();
        WebElement delete = waitForMenuItem("delete");
        elementUtils.doClickWeBElement(delete);
        sleep(400);

        try {
            if (isVisible(btnProceed)) {
                elementUtils.safeClick(btnProceed);
                sleep(300);
            }
        } catch (Exception ignored) {
        }

        try {
            driver.switchTo().alert().accept();
            log("Accepted browser alert for Bulk Delete.");
            elementUtils.waitForDocumentReady();
        } catch (Exception ignored) {
        }

        try {
            if (isVisible(confirmYesButton)) {
                elementUtils.safeClick(confirmYesButton);
                log("Confirmed Bulk Delete in dialog.");
            }
        } catch (Exception ignored) {
        }

        waitForSaveToComplete();
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        log("Bulk deleted selected assets from listing.");
    }

    void submitRequestSelectAllNotifyUsers() throws InterruptedException {
        wait.until(driver -> isVisible(requestDialog));
        WebElement dialog = wait.until(ExpectedConditions.visibilityOfElementLocated(requestDialog));

        WebElement trigger = dialog.findElement(By.xpath(
                ".//p-multiselect[@id='alertUsers']//div[contains(@class,'p-multiselect-trigger')]"));
        jsClick(trigger);
        sleep(300);

        WebElement panel = wait.until(driver -> getVisiblePanel());
        WebElement selectAll = waitUntilChildVisible(panel, panelHeaderCheckboxBox);
        if (!isChecked(selectAll)) {
            jsClick(selectAll);
            sleep(300);
        }

        try {
            WebElement title = dialog.findElement(By.xpath(".//span[contains(@class,'p-dialog-title')]"));
            jsClick(title);
        } catch (Exception ignored) {
            jsClick(dialog);
        }
        sleep(300);

        WebElement submit = dialog.findElement(By.xpath(".//button[.//span[contains(text(),'Submit')]]"));
        jsClick(submit);
        sleep(400);

        clickConfirmYesIfPresent();

        try {
            if (isVisible(summaryOkButton)) {
                elementUtils.safeClick(summaryOkButton);
                sleep(250);
            }
        } catch (Exception ignored) {
        }

        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
        log("Submitted Request bulk action.");
    }

    void openAssetRowFromList(String assetName) throws InterruptedException {
        if (assetName == null || assetName.isBlank()) {
            throw new IllegalArgumentException("assetName is required");
        }
        navigateToAssets();
        searchAsset(assetName);
        sleep(600);

        WebElement assetRow = waitForClickable(assetRowLocator(assetName));
        jsClick(assetRow);
        sleep(400);
        log("Selected asset row: " + assetName);
    }

    void waitForAssetsPageReady() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> driver.getCurrentUrl().contains("/asset")
                && !driver.getCurrentUrl().contains("/asset/asset-add")
                && (isVisible(btnAddAsset) || isVisible(firstAssetRow) || isVisible(inputSearchAssets)));
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private WebElement getVisiblePanel() {
        List<WebElement> panels = driver.findElements(visibleMultiSelectPanel);
        for (int i = panels.size() - 1; i >= 0; i--) {
            try {
                if (panels.get(i).isDisplayed()) {
                    return panels.get(i);
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    private void openBulkActionSubmenu() throws InterruptedException {
        openActionsMenu();
        WebElement bulkAction = wait.until(ExpectedConditions.visibilityOfElementLocated(menuBulkAction));

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                new Actions(driver).moveToElement(bulkAction).pause(Duration.ofMillis(250)).perform();
            } catch (Exception hoverFailure) {
                log("Bulk Action hover attempt " + attempt + " failed: " + hoverFailure.getMessage());
            }

            if (findVisibleMenuItem("request", "upload", "delete") != null) {
                return;
            }

            jsClick(bulkAction);
            sleep(200);

            if (findVisibleMenuItem("request", "upload", "delete") != null) {
                return;
            }
        }

        throw new IllegalStateException("Bulk Action submenu did not open. Visible menu items: "
                + describeVisibleMenuItems());
    }

    private WebElement waitForMenuItem(String... textOptions) {
        try {
            return wait.until(driver -> {
                WebElement menuItem = findVisibleMenuItem(textOptions);
                if (menuItem == null) {
                    return null;
                }
                try {
                    return (menuItem.isDisplayed() && menuItem.isEnabled()) ? menuItem : null;
                } catch (Exception e) {
                    return null;
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException("Could not find menu item " + String.join(", ", textOptions)
                    + ". Visible menu items: " + describeVisibleMenuItems(), e);
        }
    }

    private WebElement findVisibleMenuItem(String... textOptions) {
        List<WebElement> overlays = driver.findElements(visibleMenuOverlay);
        for (int i = overlays.size() - 1; i >= 0; i--) {
            WebElement overlay = overlays.get(i);
            try {
                if (!overlay.isDisplayed()) {
                    continue;
                }
            } catch (StaleElementReferenceException ignored) {
                continue;
            }

            List<WebElement> links = overlay.findElements(By.xpath(".//a[normalize-space() or .//span[normalize-space()]]"));
            for (WebElement link : links) {
                try {
                    if (!link.isDisplayed()) {
                        continue;
                    }
                    String text = normalizeMenuText(link.getText());
                    if (text.isEmpty()) {
                        continue;
                    }
                    for (String option : textOptions) {
                        if (text.contains(normalizeMenuText(option))) {
                            return link;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        return null;
    }

    private String describeVisibleMenuItems() {
        StringBuilder items = new StringBuilder();
        List<WebElement> overlays = driver.findElements(visibleMenuOverlay);
        for (int i = overlays.size() - 1; i >= 0; i--) {
            WebElement overlay = overlays.get(i);
            try {
                if (!overlay.isDisplayed()) {
                    continue;
                }
            } catch (StaleElementReferenceException ignored) {
                continue;
            }

            List<WebElement> links = overlay.findElements(By.xpath(".//a[normalize-space() or .//span[normalize-space()]]"));
            for (WebElement link : links) {
                try {
                    if (!link.isDisplayed()) {
                        continue;
                    }
                    String text = link.getText();
                    if (text == null || text.isBlank()) {
                        continue;
                    }
                    if (items.length() > 0) {
                        items.append(" | ");
                    }
                    items.append(text.trim());
                } catch (StaleElementReferenceException ignored) {
                }
            }
        }
        return items.length() == 0 ? "<none>" : items.toString();
    }

    private String normalizeMenuText(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }

    private void clickConfirmYesIfPresent() throws InterruptedException {
        try {
            if (isVisible(confirmYesButtonGeneric)) {
                elementUtils.safeClick(confirmYesButtonGeneric);
                sleep(200);
                return;
            }
        } catch (Exception ignored) {
        }

        try {
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
        }
    }

    private void clickConfirmNoIfPresent() throws InterruptedException {
        try {
            if (isVisible(confirmNoButtonGeneric)) {
                elementUtils.safeClick(confirmNoButtonGeneric);
                sleep(200);
                return;
            }
        } catch (Exception ignored) {
        }

        try {
            driver.switchTo().alert().dismiss();
        } catch (Exception ignored) {
        }
    }

    private WebElement findAssetRowByName(String assetName) throws InterruptedException {
        if (assetName == null || assetName.isBlank()) {
            throw new IllegalArgumentException("assetName is required");
        }

        navigateToAssets();
        searchAsset(assetName);
        sleep(800);

        return wait.until(ExpectedConditions.visibilityOfElementLocated(assetRowLocator(assetName)));
    }

    private By assetRowLocator(String assetName) {
        return By.xpath("(//tr[contains(@class,'p-selectable-row')][.//*[contains(normalize-space(),"
                + xpathStr(assetName) + ")]])[1]");
    }

    private void clearAssetSearch() throws InterruptedException {
        elementUtils.doSendKeysWithClear(inputSearchAssets, "");
        sleep(200);
    }

    private void waitForSaveToComplete() {
        elementUtils.waitForDocumentReady();
        wait.until(driver -> isVisible(toastMessage) || isAssetListPageDisplayed() || !isVisible(inputName));
        elementUtils.waitForDocumentReady();
        elementUtils.waitForPrimeNGPanelsToClose();
    }

    private String resolveBaseUrl() {
        URI uri = URI.create(driver.getCurrentUrl());
        String base = uri.getScheme() + "://" + uri.getHost();
        return (uri.getPort() != -1) ? base + ":" + uri.getPort() : base;
    }
}
