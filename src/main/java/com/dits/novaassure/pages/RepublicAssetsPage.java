package com.dits.novaassure.pages;

import java.time.Duration;
import java.net.URI;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Angular Assets UI operations. Does not assign real devices, drivers, groups or maintenance schedules. */
public class RepublicAssetsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String prefix;
    public RepublicAssetsPage(WebDriver driver) { this(driver,false); }
    public RepublicAssetsPage(WebDriver driver,boolean admin) {
        this.driver=driver; this.prefix=admin?"/admin":""; this.wait=new WebDriverWait(driver,Duration.ofSeconds(45));
    }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void click(By locator) { ready(); wait.until(ExpectedConditions.elementToBeClickable(locator)).click(); }
    private By field(String label) {
        return By.xpath("//app-asset-add//*[self::app-input-field or self::app-input-number][.//label[normalize-space(translate(.,'*',''))='"+label+"']]//input");
    }
    public void enter(String label,String value) {
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(field(label)));
        Keys modifier=driver instanceof org.openqa.selenium.remote.RemoteWebDriver remote&&remote.getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;
        input.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE,value,Keys.TAB);
    }
    public void select(String label,String value) {
        click(By.xpath("//app-asset-add//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//p-dropdown"));
        click(By.xpath("//li[@role='option'][normalize-space()='"+value+"']"));
    }
    public String selected(String label) {
        By value=By.xpath("//app-asset-add//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//*[contains(concat(' ',normalize-space(@class),' '),' p-dropdown-label ')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(value)).getText().trim();
    }
    public boolean canCreate() { return driver.findElement(button("Add Asset")).isEnabled(); }
    public String value(String label) { return wait.until(ExpectedConditions.visibilityOfElementLocated(field(label))).getDomProperty("value"); }
    public void prepare(String name,String type) {
        enter("Name",name); select("Type",type); select("Tracking Class","Trip view (Default)");
        if(driver.findElements(field("Odometer")).stream().anyMatch(WebElement::isDisplayed)) enter("Odometer","0");
        if(driver.findElements(field("Fuel Efficiency (MPG)")).stream().anyMatch(WebElement::isDisplayed)) enter("Fuel Efficiency (MPG)","1");
        if(type.equals("Fixed")) { enter("Lat","0"); enter("Lng","0"); }
    }
    public String create(String name,String type) {
        prepare(name,type); click(button("Add Asset"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(prefix+"/assets/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".asset-detail-identity__name"))).getText();
    }
    public void beginEdit() { String expected=name(); click(button("Edit")); ready(); wait.until(ExpectedConditions.refreshed(d->expected.equals(d.findElement(field("Name")).getDomProperty("value")))); }
    public void cancelEdit() { click(By.xpath("//app-asset-add//button[.//*[contains(@class,'pi-arrow-left')]]")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(prefix+"/assets/detail/[0-9]+")); ready(); }
    public void rename(String name) {
        beginEdit(); enter("Name",name); click(button("Update Asset"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(prefix+"/assets/detail/[0-9]+")); ready();
    }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void delete() {
        requestDelete();
        click(By.cssSelector(".p-confirm-dialog-accept"));
        wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com"+prefix+"/assets")); ready();
    }
    public void search(String name) {
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-assets input[placeholder='Search here...']")));
        wait.until(d->!d.findElements(By.cssSelector("app-assets .p-datatable-thead th")).isEmpty());
        input.clear(); input.sendKeys(name,Keys.ENTER); ready();
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-assets .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-assets .p-datatable-tbody > tr")); return !rows.isEmpty()&&rows.stream().allMatch(r->r.getText().contains(name));
        }));
    }
    public boolean containsRow(String name) {
        return !driver.findElements(By.xpath("//app-assets//td[normalize-space()='"+name+"']")).isEmpty();
    }
}
