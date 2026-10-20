package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Inactive standalone records with processing disabled; no hardware/integration actions. */
public class RepublicDevicesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicDevicesPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By input(String label) { return By.xpath("//app-add-device//app-input-field[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//input"); }
    public void enter(String label,String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(input(label))); el.clear(); el.sendKeys(value,Keys.TAB); }
    public String inputValue(String label) { return driver.findElement(input(label)).getDomProperty("value"); }
    public void select(String label,String value) {
        click(By.xpath("//app-add-device//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//div[contains(@class,'p-dropdown-trigger')]"));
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
    public String selection(String label) { return driver.findElement(By.xpath("//app-add-device//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//*[contains(@class,'p-dropdown-label')]")).getText().trim(); }
    public void prepare(String name,String imei,String model,String customer) {
        enter("Name",name); enter("IMEI",imei); select("Active","Inactive"); select("Do Not Process","True");
        select("Device Model",model); select("Device Model Type","Default"); select("Customer",customer);
        select("Geotab Device","No"); select("Wialon Device","No"); select("Chirpstack Device","No"); select("DNP Device","No");
    }
    public void assertDisabledConfiguration() {
        org.testng.Assert.assertEquals(selection("Active"),"Inactive"); org.testng.Assert.assertEquals(selection("Do Not Process"),"True");
        for(String label:new String[]{"Geotab Device","Wialon Device","Chirpstack Device","DNP Device"}) org.testng.Assert.assertEquals(selection(label),"No");
    }
    public void add() { click(button("Add Device")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-add-device"))); ready(); }
    public void submitEmpty() { click(button("Add Device")); }
    public int errors() { return (int)driver.findElements(By.cssSelector("app-add-device .error-message")).stream().filter(WebElement::isDisplayed).count(); }
    public String imeiError() { return driver.findElement(input("IMEI")).findElement(By.xpath("ancestor::app-input-field//p[contains(@class,'error-message')]")).getText(); }
    public void save(boolean edit) { click(button(edit?"Update Device":"Add Device")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/admin/devices")); ready(); }
    public String rejectDuplicate() { click(button("Add Device")); return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-toast-message-error"))).getText(); }
    public void search(String name) {
        wait.until(d->!d.findElements(By.cssSelector("app-installed-devices .p-datatable-thead th")).isEmpty());
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-installed-devices input[placeholder='Search here...']"))); el.clear(); el.sendKeys(name,Keys.ENTER);
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-installed-devices .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-installed-devices .p-datatable-tbody > tr"));
            return !rows.isEmpty()&&rows.stream().allMatch(row->row.getText().toLowerCase(java.util.Locale.ROOT).contains(name.toLowerCase(java.util.Locale.ROOT)));
        }));
    }
    private By row(String name) { return By.xpath("//app-installed-devices//tr[td[normalize-space()='"+name+"']]"); }
    public boolean hasRow(String name) { return !driver.findElements(row(name)).isEmpty(); }
    public String view(String name) {
        search(name); click(By.xpath("//app-installed-devices//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/devices/detail/[0-9]+")); ready();
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String detail(String section,String label) {
        By value=By.xpath("//app-device-detail//div[contains(@class,'field-modern__body')][div[contains(@class,'field-label')][normalize-space()='"+label+"']]/div[contains(@class,'field-value')]");
        By header=By.xpath("//app-device-detail//a[contains(@class,'p-accordion-header-link')][.//span[normalize-space()='"+section+"']]");
        WebElement tab=wait.until(ExpectedConditions.visibilityOfElementLocated(header));
        if(!"true".equals(tab.getDomAttribute("aria-expanded"))) click(header);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(value)).getText().trim();
    }
    public String insight(String label) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-device-detail//div[contains(@class,'intelligence-card')][div[@class='insight-label'][normalize-space()='"+label+"']]/div[@class='insight-value']"))).getText().trim(); }
    public void edit(String name) {
        search(name); click(By.xpath("//app-installed-devices//tr[td[normalize-space()='"+name+"']]//button[.//*[contains(@class,'pi-pencil')]]"));
        wait.until(ExpectedConditions.refreshed(ExpectedConditions.attributeToBe(input("Name"),"value",name))); ready();
    }
    public void cancelEdit() { click(button("Cancel")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/admin/devices")); ready(); }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-toast-message-success"))); ready(); }
}
