package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Inactive geofence alert definitions, without notification methods or assignments. */
public class RepublicAlertDefinitionsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicAlertDefinitionsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void center(WebElement element) { ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center',inline:'nearest'});",element); }
    private void click(By by) { ready(); WebElement element=wait.until(ExpectedConditions.elementToBeClickable(by)); center(element); element.click(); }
    private By nameInput() { return By.cssSelector("app-add-alerts input[placeholder='Enter alert name']"); }
    public void name(String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput())); el.clear(); el.sendKeys(value,Keys.TAB); }
    private void select(String label,String value) {
        click(By.xpath("//app-add-alerts//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//div[contains(@class,'p-dropdown-trigger')]"));
        wait.until(d->{
            try {
                for(WebElement option:d.findElements(By.xpath("//li[@role='option'][normalize-space()='"+value+"']"))) {
                    if(option.isDisplayed()&&option.isEnabled()) { option.click(); return true; }
                }
            } catch(StaleElementReferenceException|ElementClickInterceptedException retry) { return false; }
            return false;
        });
        wait.until(d->d.findElements(By.cssSelector(".p-dropdown-panel")).stream().noneMatch(WebElement::isDisplayed));
    }
    public void add() { click(button("Add Alert")); wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput())); ready(); }
    public void prepare(String name,String fence) {
        name(name); select("Status","Inactive"); select("Alert Type","Geo Fence"); select("Transition Type","Both (In & Out)");
        click(By.xpath("//app-add-alerts//app-dynamic-multiselect-dropdown[.//label[normalize-space(translate(.,'*',''))='Geofences']]//div[contains(@class,'p-multiselect-trigger')]"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        var filters=driver.findElements(By.cssSelector(".p-multiselect-panel input.p-multiselect-filter"));
        if(!filters.isEmpty()) filters.get(0).sendKeys(fence);
        click(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+fence+"']")); click(By.cssSelector(".p-multiselect-panel .p-multiselect-close"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        org.testng.Assert.assertEquals(driver.findElement(By.xpath("//app-add-alerts//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='Status']]//*[contains(@class,'p-dropdown-label')]")).getText(),"Inactive");
    }
    public void next() { click(button("Next")); }
    public void awaitSchedule() { wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("repeat-interval"))); ready(); }
    private WebElement checkbox(String control) { return driver.findElements(By.cssSelector("app-add-alerts p-checkbox[formcontrolname='"+control+"']")).stream().filter(WebElement::isDisplayed).findFirst().orElseThrow(); }
    public boolean checked(String control) { return checkbox(control).findElement(By.cssSelector("input[type=checkbox]")).isSelected(); }
    private void checked(String control,boolean value) { if(checked(control)!=value) { WebElement box=checkbox(control).findElement(By.cssSelector(".p-checkbox-box")); center(box); box.click(); } }
    public void schedule(String repeat,String delay) {
        awaitSchedule();
        for(String control:new String[]{"saveDefault","notifyEmail","notifySms","takeSnapshot","takeVideo"}) checked(control,false);
        if(driver.findElements(By.cssSelector("app-add-alerts p-checkbox[formcontrolname='phoneCall']")).stream().anyMatch(WebElement::isDisplayed)) checked("phoneCall",false);
        for(String day:new String[]{"all","sun","mon","tue","wed","thu","fri","sat"}) checked(day,false);
        checked("mon",true); click(button("Set 24/7")); number("repeat-interval",repeat); number("activation-delay",delay);
        for(String control:new String[]{"saveDefault","notifyEmail","notifySms","takeSnapshot","takeVideo"}) org.testng.Assert.assertFalse(checked(control));
    }
    public void number(String id,String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id))); center(el); el.clear(); if(!value.isEmpty()) el.sendKeys(value); el.sendKeys(Keys.TAB); }
    public String repeatValue() { return driver.findElement(By.id("repeat-interval")).getDomProperty("value"); }
    public String repeatError() { return driver.findElement(By.id("repeat-interval")).findElement(By.xpath("ancestor::div[contains(@class,'form-field')][1]/small[contains(@class,'p-error')]")).getText(); }
    public void awaitAssignments() { wait.until(ExpectedConditions.visibilityOfElementLocated(button("Assign Users"))); ready(); }
    public String finish(boolean edit) { click(button(edit?"Update Alert":"Add Alert")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/settings/alerts/manage/detail/[0-9]+")); ready(); return URI.create(driver.getCurrentUrl()).getPath(); }
    public int basicErrors() { return (int)driver.findElements(By.cssSelector("app-add-alerts .error-message")).stream().filter(WebElement::isDisplayed).count(); }
    public boolean basicVisible() { return driver.findElements(nameInput()).stream().anyMatch(WebElement::isDisplayed); }
    public void cancel() { click(button("Cancel")); wait.until(d->!d.getCurrentUrl().contains("/manage/add")&&!d.getCurrentUrl().contains("/manage/edit/")); ready(); }
    public String value(String label) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-alert-detail//*[contains(@class,'overview-label')][normalize-space()='"+label+"']/following-sibling::*[contains(@class,'overview-value')]"))).getText().trim(); }
    public int actionMethods() { return driver.findElements(By.cssSelector("app-alert-detail .action-method")).size(); }
    public int assignments() { return driver.findElements(By.cssSelector("app-alert-detail .assignment-item")).size(); }
    public int recipients() { return driver.findElements(By.cssSelector("app-alert-detail .recipient-item")).size(); }
    public void edit(String name) { click(button("Edit")); wait.until(ExpectedConditions.refreshed(ExpectedConditions.attributeToBe(nameInput(),"value",name))); ready(); }
    public void search(String name) {
        wait.until(d->!d.findElements(By.cssSelector("app-alerts .p-datatable-thead th")).isEmpty());
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-alerts input[placeholder='Search here...']"))); el.clear(); el.sendKeys(name,Keys.ENTER);
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-alerts .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-alerts .p-datatable-tbody > tr"));
            return !rows.isEmpty()&&rows.stream().allMatch(row->row.getText().toLowerCase(java.util.Locale.ROOT).contains(name.toLowerCase(java.util.Locale.ROOT)));
        }));
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//app-alerts//td[normalize-space()='"+name+"']")).isEmpty(); }
    public String view(String name) { search(name); click(By.xpath("//app-alerts//td[normalize-space()='"+name+"']")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/settings/alerts/manage/detail/[0-9]+")); ready(); return URI.create(driver.getCurrentUrl()).getPath(); }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/settings/alerts/manage")); ready(); }
}
