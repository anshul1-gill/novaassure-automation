package com.dits.novaassure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

import com.dits.novaassure.constants.Constants;

public class TrackingPageFilters extends CustomerAssetsBase {

    // ─── Header & Search ────────────────────────────────────────────────────────
    private final By panelTitle = By.xpath("//span[contains(text(),'Filter assets by')]");
    private final By btnClose = By.xpath("//i[contains(@class,'pi-times')]");
    private final By inputSearch = By.xpath("//input[@formcontrolname='searchText']");

    // ─── Accordion Main Tabs ───────────────────────────────────────────────────
    private final By tabGroup = By.xpath("//span[normalize-space()='Group']/ancestor::a");
    private final By iconExternalGroup = By.xpath("//span[normalize-space()='Group']/following-sibling::span//i");
    
    private final By tabGeofence = By.xpath("//span[normalize-space()='Geofence']/ancestor::a");
    private final By iconExternalGeofence = By.xpath("//span[normalize-space()='Geofence']/following-sibling::span//i");

    private final By tabAssetsFilter = By.xpath("//span[contains(text(),'Assets Filter')]/ancestor::a");
    private final By tabDevicePanelFilter = By.xpath("//span[contains(text(),'Device Panel Filter')]/ancestor::a");
    private final By tabManageColumns = By.xpath("//span[contains(text(),'Manage Columns')]/ancestor::a");
    private final By tabSavedViews = By.xpath("//span[contains(text(),'Saved Views')]/ancestor::a");

    // ─── Assets Filter Checkboxes ───────────────────────────────────────────────
    private By getAssetFilterCheckbox(String label) {
        return By.xpath("//div[contains(@class,'filter-item')]//label[normalize-space()='" + label + "']/preceding-sibling::p-checkbox//div[contains(@class,'p-checkbox-box')]");
    }

    // ─── Device Panel Filter / Manage Columns ──────────────────────────────────
    private final By toggleFiltering = By.xpath("//span[normalize-space()='Filtering']/following-sibling::label//input");
    
    private By getColumnToggle(String columnName) {
        return By.xpath("//span[contains(@class,'list-item-title') and normalize-space()='" + columnName + "']/ancestor::div[contains(@class,'list-item')]/following-sibling::div//input");
    }

    // ─── Saved Views ────────────────────────────────────────────────────────────
    private final By listViewItems = By.xpath("//li[contains(@class,'p-listbox-item')]");
    
    private By getSavedViewItem(String viewName) {
        return By.xpath("//span[contains(@class,'p-listbox-item')]//span[normalize-space()='" + viewName + "'] | //li//span[normalize-space()='" + viewName + "']");
    }

    private By getSavedViewEditIcon(String viewName) {
        return By.xpath("//span[normalize-space()='" + viewName + "']/ancestor::div[contains(@class,'p-listbox-item')]//i[contains(@class,'pi-pencil')]");
    }

    // ─── Footer Buttons ─────────────────────────────────────────────────────────
    private final By btnSaveView = By.xpath("//button[@label='Save View']");
    private final By btnClear = By.xpath("//button[@label='Clear']");
    private final By btnApply = By.xpath("//button[@label='Apply']");

    public TrackingPageFilters(WebDriver driver) {
        super(driver);
    }

    // ─── Actions ───────────────────────────────────────────────────────────────

    public void closePanel() {
        elementUtils.safeClick(btnClose);
    }

    public void searchText(String text) {
        elementUtils.doSendKeysWithClear(inputSearch, text);
    }

    public void expandAssetsFilter() {
        if (!isTabExpanded(tabAssetsFilter)) {
            elementUtils.safeClick(tabAssetsFilter);
        }
    }

    public void setAssetFilter(String label, boolean select) throws InterruptedException {
        expandAssetsFilter();
        By checkbox = getAssetFilterCheckbox(label);
        WebElement box = waitForVisible(checkbox);
        boolean currentStatus = isChecked(box);
        if (currentStatus != select) {
            jsClick(box);
            sleep(Constants.Waits.BRIEF);
        }
    }

    public void expandDevicePanelFilter() {
        if (!isTabExpanded(tabDevicePanelFilter)) {
            elementUtils.safeClick(tabDevicePanelFilter);
        }
    }

    public void expandManageColumns() {
        expandDevicePanelFilter();
        if (!isTabExpanded(tabManageColumns)) {
            elementUtils.safeClick(tabManageColumns);
        }
    }

    public void setFilteringToggle(boolean enable) {
        expandManageColumns();
        WebElement toggle = driver.findElement(toggleFiltering);
        boolean currentStatus = toggle.isSelected();
        if (currentStatus != enable) {
            jsClick(toggle);
        }
    }

    public void setColumnVisibility(String columnName, boolean visible) {
        expandManageColumns();
        By toggleLocator = getColumnToggle(columnName);
        WebElement toggle = driver.findElement(toggleLocator);
        if (toggle.isSelected() != visible) {
            jsClick(toggle);
        }
    }

    public void selectSavedView(String viewName) {
        if (!isTabExpanded(tabSavedViews)) {
            elementUtils.safeClick(tabSavedViews);
        }
        elementUtils.safeClick(getSavedViewItem(viewName));
    }

    public void editSavedView(String viewName) {
        if (!isTabExpanded(tabSavedViews)) {
            elementUtils.safeClick(tabSavedViews);
        }
        elementUtils.safeClick(getSavedViewEditIcon(viewName));
    }

    public void clickSaveView() {
        elementUtils.safeClick(btnSaveView);
    }

    public void clickClear() {
        elementUtils.safeClick(btnClear);
    }

    public void clickApply() {
        elementUtils.safeClick(btnApply);
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────

    private boolean isTabExpanded(By tabLocator) {
        try {
            WebElement tab = driver.findElement(tabLocator);
            String ariaExpanded = tab.getAttribute("aria-expanded");
            if (ariaExpanded != null) {
                return ariaExpanded.equals("true");
            }
            // Fallback for PrimeNG accordions if aria-expanded isn't on the anchor
            WebElement header = tab.findElement(By.xpath("./ancestor::div[contains(@class,'p-accordion-header')]"));
            String cls = header.getAttribute("class");
            return cls != null && cls.contains("p-highlight");
        } catch (Exception e) {
            return false;
        }
    }
}
