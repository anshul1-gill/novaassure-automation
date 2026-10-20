package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Model definitions only; does not provision a device or transmit a command. */
public class RepublicModelsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicModelsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String text) { return By.xpath("//button[normalize-space()='"+text+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By input(String placeholder) { return By.cssSelector("app-model-add input[placeholder='"+placeholder+"']"); }
    public void enter(String placeholder,String value) {
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(input(placeholder))); el.clear(); el.sendKeys(value,Keys.TAB);
    }
    public void prepare(String name) {
        enter("Enter name",name); enter("Enter Make","E2E");
        click(By.cssSelector("label[for='isDVR_false']"));
        enter("Enter command name","E2E_NOT_SENT"); enter("Enter command value","NO_DEVICE_ATTACHED");
    }
    public void submit() { click(button("Add Model")); }
    public void awaitList() { wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/admin/devices/models")); ready(); }
    public void search(String name) {
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-model-listing input[placeholder='Search here...']")));
        el.clear(); el.sendKeys(name,Keys.ENTER);
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//app-model-listing//td[normalize-space()='"+name+"']")).isEmpty(); }
    public String view(String name) {
        search(name); click(By.xpath("//app-model-listing//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/devices/models/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-model-detail .device-header h3"))).getText(); }
    public String command() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-model-detail//div[contains(@class,'form-control-read-only')][label[normalize-space()='Command']]//div[contains(@class,'input-read-only')]"))).getText();
    }
    public void edit(String expected) {
        click(button("Edit")); wait.until(ExpectedConditions.attributeToBe(input("Enter name"),"value",expected)); ready();
    }
    public void update() { click(button("Update Model")); awaitList(); }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); awaitList(); }
    public int commandRows() { return driver.findElements(By.cssSelector(".command-field-row")).size(); }
    public void addCommandRow() { click(button("Add Another Command")); }
    public void removeLastCommandRow() {
        var rows=driver.findElements(By.cssSelector(".command-field-row"));
        rows.get(rows.size()-1).findElement(By.xpath(".//button[.//*[contains(@class,'pi-minus')]]")).click();
    }
}
