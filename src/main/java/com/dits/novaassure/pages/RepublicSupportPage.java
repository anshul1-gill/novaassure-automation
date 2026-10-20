package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.*;

/** Support drafts and client validation only; a valid ticket can never be submitted by this helper. */
public class RepublicSupportPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final Map<String,String> PLACEHOLDERS=Map.of(
        "customerName","Enter customer name","contactName","Enter contact name","email","Enter email address",
        "phone","Enter contact phone number","subject","Enter ticket subject","description","Describe your issue or request in detail...");
    public RepublicSupportPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private By field(String name) { String placeholder=Objects.requireNonNull(PLACEHOLDERS.get(name)); return By.cssSelector("app-support input[placeholder='"+placeholder+"'],app-support textarea[placeholder='"+placeholder+"']"); }
    private void click(String label) { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//app-support//button[normalize-space()='"+label+"']"))).click(); }
    public String value(String name) { return wait.until(ExpectedConditions.visibilityOfElementLocated(field(name))).getDomProperty("value"); }
    public void set(String name,String value) {
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(field(name))); Keys modifier=((RemoteWebDriver)driver).getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;
        input.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE); if(!value.isEmpty()) input.sendKeys(value); input.sendKeys(Keys.TAB); wait.until(ExpectedConditions.attributeToBe(field(name),"value",value.trim()));
    }
    public Map<String,String> values() { Map<String,String> result=new LinkedHashMap<>(); for(String name:List.of("customerName","contactName","email","phone","subject","description")) result.put(name,value(name)); return result; }
    public boolean invalid(String name) { return Arrays.asList(driver.findElement(field(name)).getAttribute("class").split(" ")).contains("ng-invalid"); }
    public boolean validDraft() { return Arrays.asList(driver.findElement(By.cssSelector("app-support form.support-form")).getAttribute("class").split(" ")).contains("ng-valid"); }
    public void submitInvalid(String name) {
        if(!invalid(name)||validDraft()) throw new IllegalStateException("Refusing to submit a valid Support ticket");
        click("Add Ticket");
    }
    public String error(String name) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-support//div[contains(@class,'form-control')][.//*[@placeholder='"+PLACEHOLDERS.get(name)+"']]//p[contains(@class,'error-message')]"))).getText().trim(); }
    public void reset() { click("Reset"); }
    public void cancel() { click("Cancel"); }
}
