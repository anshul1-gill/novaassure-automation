package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Standalone Sites with an own home geofence, without assigned assets or kiosk links. */
public class RepublicSitesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicSitesPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By formButton(String label) { return By.xpath("//app-site-view-site-form//button[normalize-space()='"+label+"']"); }
    public void add() { click(By.xpath("//app-site-view-list//button[normalize-space()='Add Site']")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-site-view-site-form"))); }
    private void enter(By by,String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(by)); el.clear(); el.sendKeys(value,Keys.TAB); }
    public void name(String value) { enter(By.cssSelector("app-site-view-site-form input[placeholder='Enter site name']"),value); }
    public String name() { return driver.findElement(By.cssSelector("app-site-view-site-form input[placeholder='Enter site name']")).getDomProperty("value"); }
    public void description(String value) { enter(By.cssSelector("app-site-view-site-form input[placeholder='Enter description']"),value); }
    public String description() { return driver.findElement(By.cssSelector("app-site-view-site-form input[placeholder='Enter description']")).getDomProperty("value"); }
    public void coordinates() { click(By.cssSelector("label[for=sf-loc-coord]")); }
    public void latitude(String value) { enter(By.id("sf-lat"),value); }
    public void longitude(String value) { enter(By.id("sf-lng"),value); }
    public String coordinateError(String field) { return driver.findElement(By.id(field)).findElement(By.xpath("./following-sibling::div//small")).getText(); }
    public void prepare(String name,String homeFence) {
        name(name); description("E2E standalone site"); coordinates(); latitude("1"); longitude("1");
        click(By.xpath("//app-site-view-site-form//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='Home Geofence']]//div[contains(@class,'p-dropdown-trigger')]"));
        WebElement filter=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-dropdown-panel input.p-dropdown-filter"))); filter.sendKeys(homeFence);
        click(By.xpath("//li[@role='option'][normalize-space()='"+homeFence+"']"));
    }
    public String homeFence() {
        By label=By.xpath("//app-site-view-site-form//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='Home Geofence']]//*[contains(@class,'p-dropdown-label')]");
        return wait.until(d->{ String text=d.findElement(label).getText().trim(); return text.isBlank()||text.equals("Select home geofence")?null:text; });
    }
    public String assetSelection(String label) { return driver.findElement(By.xpath("//app-site-view-site-form//app-dynamic-multiselect-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//*[contains(@class,'p-multiselect-label') and not(contains(@class,'container'))]")).getText().trim(); }
    public boolean canSave(boolean edit) { return driver.findElement(formButton(edit?"Update Site":"Add Site")).isEnabled(); }
    public void save(boolean edit) { click(formButton(edit?"Update Site":"Add Site")); closed(); ready(); }
    private void closed() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("app-site-view-site-form"))); }
    public void cancel() { click(formButton("Cancel")); closed(); }
    private Optional<WebElement> findRow(String name) {
        ready(); wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("app-site-view-list app-table")));
        List<WebElement> first=driver.findElements(By.cssSelector(".p-paginator-first"));
        if(!first.isEmpty()&&first.get(0).isEnabled()) changePage(first.get(0));
        while(true) {
            List<WebElement> rows=driver.findElements(By.xpath("//app-site-view-list//tr[td[normalize-space()='"+name+"']]"));
            if(!rows.isEmpty()) return Optional.of(rows.get(0));
            List<WebElement> next=driver.findElements(By.cssSelector(".p-paginator-next"));
            if(next.isEmpty()||!next.get(0).isEnabled()) return Optional.empty();
            changePage(next.get(0));
        }
    }
    private void changePage(WebElement button) {
        String before=driver.findElement(By.cssSelector(".p-paginator-current")).getText(); button.click();
        wait.until(d->!d.findElement(By.cssSelector(".p-paginator-current")).getText().equals(before));
    }
    private void action(String name,String icon) { findRow(name).orElseThrow(()->new AssertionError("Own site missing: "+name)).findElement(By.xpath(".//button[.//*[contains(@class,'"+icon+"')]]")).click(); }
    public boolean hasRow(String name) { return findRow(name).isPresent(); }
    public String view(String name) { action(name,"pi-eye"); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/site-view/detail/[0-9]+")); ready(); return URI.create(driver.getCurrentUrl()).getPath(); }
    public void edit(String name) { action(name,"pi-pencil"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-site-view-site-form"))); wait.until(d->name().equals(name)); }
    public void requestDelete(String name) { action(name,"pi-trash"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); ready(); }
}
