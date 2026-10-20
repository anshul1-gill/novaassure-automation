package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.*;

/** Facility fixtures only: no placement, real devices, gateway assignment or image-map actions. */
public class UcsdFacilitiesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final UcsdContextPage context;
    private final String prefix;
    private final By dialog=By.cssSelector(".campus-facility-dialog");
    public UcsdFacilitiesPage(WebDriver driver,UcsdContextPage context,String prefix) { this.driver=driver; this.context=context; this.prefix=prefix; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); if(!prefix.matches("E2E-UCSD-Facility-[0-9a-f]{8}")) throw new IllegalArgumentException("Owned UUID prefix required"); }
    private void click(By by) { context.ready(); wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed))); WebElement e=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e); e.click(); }
    private void own(String name) { context.assertUcsd(); if(!name.startsWith(prefix)) throw new IllegalStateException("Refusing another fixture name"); }
    private By row(String name) { return By.xpath("//campus-facilities//tbody/tr[td[normalize-space()='"+name+"']]"); }
    private By input(String placeholder) { return By.cssSelector(".campus-facility-dialog input[placeholder='"+placeholder+"']"); }
    private By button(String label) { return By.xpath("//div[contains(@class,'campus-facility-dialog')]//button[normalize-space()='"+label+"']"); }
    public void loaded() { wait.until(d->!d.findElements(By.cssSelector("campus-facilities thead th")).isEmpty()); }
    public void list() { context.open("/settings/campus/facility","campus-facilities"); loaded(); }
    public Set<String> names() { return wait.until(ExpectedConditions.refreshed(d->{ Set<String> names=new LinkedHashSet<>(); for(var r:d.findElements(By.cssSelector("campus-facilities tbody tr"))) { var cells=r.findElements(By.cssSelector("td")); if(cells.size()==3) names.add(cells.get(1).getText().trim()); } return names; })); }
    public void search(String name) { loaded(); WebElement e=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("campus-facilities input[placeholder='Search here...']"))); Keys modifier=((RemoteWebDriver)driver).getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL; e.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE); if(!name.isEmpty())e.sendKeys(name); e.sendKeys(Keys.TAB); wait.until(ExpectedConditions.refreshed(d->{ var rows=d.findElements(By.cssSelector("campus-facilities tbody tr")); return d.findElements(By.cssSelector("campus-facilities .no-data-text")).stream().anyMatch(WebElement::isDisplayed)||!rows.isEmpty()&&rows.stream().allMatch(r->r.getText().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))); })); }
    public boolean exists(String name) { return !driver.findElements(row(name)).isEmpty(); }
    public void awaitExists(String name,boolean wanted) { wait.until(ExpectedConditions.refreshed(d->exists(name)==wanted)); }
    public void add() { click(By.xpath("//campus-facilities//button[normalize-space()='Add Facility']")); wait.until(ExpectedConditions.visibilityOfElementLocated(dialog)); }
    public void set(String placeholder,String value) { WebElement e=wait.until(ExpectedConditions.visibilityOfElementLocated(input(placeholder))); Keys modifier=((RemoteWebDriver)driver).getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL; e.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE); if(!value.isEmpty())e.sendKeys(value); e.sendKeys(Keys.TAB); wait.until(ExpectedConditions.attributeToBe(input(placeholder),"value",value.trim())); }
    public String value(String placeholder) { return wait.until(ExpectedConditions.visibilityOfElementLocated(input(placeholder))).getDomProperty("value"); }
    public void connectToMap() {
        var radio=wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".campus-facility-dialog input#imageUpload_false"))); if(!radio.isSelected()) click(By.cssSelector(".campus-facility-dialog label[for='imageUpload_false']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(input("Latitude")));
    }
    public void map() { connectToMap();
        click(By.xpath("//div[contains(@class,'campus-facility-dialog')]//app-dynamic-dropdown[.//label[normalize-space()='Maps']]//p-dropdown")); click(By.xpath("//li[@role='option'][normalize-space()='Street map']")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dropdown-panel")));
    }
    public boolean valid() { return Arrays.asList(driver.findElement(By.cssSelector(".campus-facility-dialog form.dynamic-form")).getAttribute("class").split(" ")).contains("ng-valid"); }
    public boolean titleInvalid() { return Arrays.asList(driver.findElement(input("Title")).getAttribute("class").split(" ")).contains("ng-invalid"); }
    public void save(String action) { String name=value("Title"); own(name); if(!valid())throw new IllegalStateException("Invalid facility cannot be saved"); click(button(action)); wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog)); context.ready(); }
    public String mapLabel() { return driver.findElement(By.xpath("//div[contains(@class,'campus-facility-dialog')]//app-dynamic-dropdown[.//label[normalize-space()='Maps']]//span[contains(@class,'p-dropdown-label')]")).getText().trim(); }
    public void invalidSubmit(String field) { context.assertUcsd(); WebElement control=field.equals("Maps")?driver.findElement(By.xpath("//div[contains(@class,'campus-facility-dialog')]//app-dynamic-dropdown[.//label[normalize-space()='Maps']]//p-dropdown")):driver.findElement(input(field)); if(valid()||!Arrays.asList(control.getAttribute("class").split(" ")).contains("ng-invalid")) throw new IllegalStateException("Only a DOM-invalid field may use this validation action"); click(button("Add Facility")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".campus-facility-dialog .error-message"))); }
    public void cancel() { click(button("Cancel")); wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog)); }
    public void edit(String name) { own(name); search(name); if(driver.findElements(row(name)).size()!=1)throw new IllegalStateException("Owned facility must match exactly once"); click(By.xpath("//campus-facilities//tbody/tr[td[normalize-space()='"+name+"']]//button[.//span[contains(@class,'pi-pencil')]]")); wait.until(ExpectedConditions.attributeToBe(input("Title"),"value",name)); }
    public void requestDelete(String name) { own(name); search(name); if(driver.findElements(row(name)).size()!=1)throw new IllegalStateException("Owned facility must match exactly once"); click(By.xpath("//campus-facilities//tbody/tr[td[normalize-space()='"+name+"']]//button[.//span[contains(@class,'pi-trash')]]")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete(String name) { own(name); click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); context.ready(); awaitExists(name,false); }
}
