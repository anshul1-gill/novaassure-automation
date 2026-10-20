package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Synthetic coordinate fences, with addAlert=false in the application's Quick Add flow. */
public class RepublicGeofencesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicGeofencesPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private void enter(By by,String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(by)); el.clear(); el.sendKeys(value,Keys.TAB); }
    public void quickCoordinates() {
        click(By.xpath("//a[normalize-space()='Quick Add']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("geofenceName")));
        click(By.cssSelector("label[for=coordinates]")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("latitude"))); ready();
    }
    public void prepare(String name) {
        enter(By.id("geofenceName"),name); enter(By.id("latitude"),"0"); enter(By.id("longitude"),"0");
        click(By.cssSelector(".radius-input .p-dropdown-trigger")); click(By.xpath("//li[@role='option'][normalize-space()='100']"));
    }
    public boolean canCreate() { return driver.findElement(button("Add Geofence")).isEnabled(); }
    public void setLatitude(String value) { enter(By.id("latitude"),value); }
    public void setLongitude(String value) { enter(By.id("longitude"),value); }
    public void setRadius(String value) { enter(By.cssSelector(".radius-input p-dropdown input.p-dropdown-label"),value); }
    public String coordinateError(String inputId) {
        return driver.findElement(By.id(inputId)).findElement(By.xpath("./following-sibling::small")).getText();
    }
    public String radiusError() { return driver.findElement(By.cssSelector(".radius-input small")).getText(); }
    public void create() {
        click(button("Add Geofence")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-toast-message-success")));
        wait.until(ExpectedConditions.attributeToBe(By.id("geofenceName"),"value","")); ready();
    }
    public void search(String name) {
        enter(By.cssSelector("app-geofence-list input[placeholder='Search here...']"),name);
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//app-geofence-list//td[normalize-space()='"+name+"']")).isEmpty(); }
    public String view(String name) {
        search(name); click(By.xpath("//app-geofence-list//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/settings/geofence/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".geofence-head > span"))).getText(); }
    public int linkedAlerts() { return driver.findElements(By.cssSelector(".geofence-alert ol li")).size(); }
    public void edit() { click(button("Edit")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input#name"))); }
    public void editName(String name) { enter(By.cssSelector("input#name"),name); }
    public void cancelEdit() { click(button("Cancel")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("input#name"))); }
    public void save() { click(button("Save")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-toast-message-success"))); ready(); }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() {
        click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/settings/geofence")); ready();
    }
}
