package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Inactive saved definitions only. Never clicks a view row or the Default row. */
public class RepublicSavedViewsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String PANEL=".filter-assets-container";
    public RepublicSavedViewsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    private By button(String name) { return By.xpath("//div[contains(@class,'filter-assets-container')]//button[normalize-space()='"+name+"']"); }
    private By modalButton(String name) { return By.xpath("//div[contains(@class,'p-dialog')][.//input[@placeholder='View Name']]//button[normalize-space()='"+name+"']"); }
    public void open() {
        wait.until(d->!d.findElements(By.cssSelector("app-assets .p-datatable-thead th")).isEmpty()); ready();
        if(driver.findElements(By.cssSelector(PANEL)).stream().noneMatch(WebElement::isDisplayed)) click(By.cssSelector("app-filtering-criteria-section > i.pi-filter"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(PANEL)));
        wait.until(d->!d.findElements(By.cssSelector(PANEL+" .filter-item")).isEmpty());
    }
    public void savedViews() {
        open(); By header=By.xpath("//div[contains(@class,'filter-assets-container')]//a[.//span[normalize-space()='Saved Views']]");
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(header));
        if(!"true".equals(el.getDomAttribute("aria-expanded"))) click(header);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(PANEL+" .views-list-container")));
    }
    public Set<String> activeNames() { savedViews(); Set<String> names=new TreeSet<>(); for(WebElement el:driver.findElements(By.cssSelector(PANEL+" .view-item.active .view-info span"))) names.add(el.getText()); return names; }
    public void configureAsset(String asset) {
        open(); if(driver.findElement(button("Clear")).isEnabled()) { click(button("Clear")); open(); }
        String field="//div[contains(@class,'filter-assets-container')]//div[contains(@class,'filter-item')][.//div[contains(@class,'listMenu')]/label[normalize-space()='Asset Name']]";
        click(By.xpath(field+"//div[contains(@class,'p-checkbox-box')]"));
        click(By.xpath(field+"//div[contains(@class,'p-multiselect-trigger')]"));
        WebElement search=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel input.p-multiselect-filter"))); search.sendKeys(asset);
        click(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+asset+"']"));
        click(By.cssSelector(".p-multiselect-panel .p-multiselect-close"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
    }
    public void startSave() { click(button("Save View")); awaitModal(); }
    private void awaitModal() { wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-dialog input[placeholder='View Name']"))); }
    public void name(String name) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-dialog input[placeholder='View Name']"))); el.clear(); el.sendKeys(name,Keys.TAB); }
    public String name() { return driver.findElement(By.cssSelector(".p-dialog input[placeholder='View Name']")).getDomProperty("value"); }
    public boolean canSave(boolean edit) { return driver.findElement(modalButton(edit?"Update":"Save")).isEnabled(); }
    public void save(boolean edit) { click(modalButton(edit?"Update":"Save")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dialog input[placeholder='View Name']"))); ready(); }
    public void closeModal() { click(By.xpath("//div[contains(@class,'p-dialog')][.//input[@placeholder='View Name']]//button[contains(@class,'p-dialog-header-close')]")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dialog input[placeholder='View Name']"))); }
    private String view(String name) { return "//div[contains(@class,'filter-assets-container')]//div[contains(concat(' ',normalize-space(@class),' '),' view-item ')][.//div[contains(@class,'view-info')]/span[normalize-space()='"+name+"']]"; }
    public boolean exists(String name) { savedViews(); return !driver.findElements(By.xpath(view(name))).isEmpty(); }
    public void edit(String name) { savedViews(); click(By.xpath(view(name)+"//div[@title='Edit View']")); awaitModal(); }
    public String summary() { var els=driver.findElements(By.xpath("//div[contains(@class,'p-dialog')][.//input[@placeholder='View Name']]//div[contains(@class,'filter-summary')]")); return els.isEmpty()?"":els.get(0).getText(); }
    public void requestDelete(String name) { org.testng.Assert.assertEquals(name(),name); click(modalButton("Delete")); WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); org.testng.Assert.assertTrue(el.getText().contains(name)); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); ready(); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dialog input[placeholder='View Name']"))); }
}
