package com.dits.novaassure.pages;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Required-field and close operations only; never accepts a request-cost confirmation. */
public class RepublicRequestValidationPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicRequestValidationPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    private String field(String tag,String label) { return "//app-request-modal//"+tag+"[.//label[normalize-space(translate(.,'*',''))='"+label+"']]"; }
    public void open(String kind) {
        click(By.xpath("//app-request-list//div[contains(@class,'card-header')][p[normalize-space()='"+kind+"']]//button"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-request-modal"))); ready();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(field("app-dynamic-multiselect-dropdown","Asset")+"//p-multiselect")));
    }
    public String type() { return driver.findElement(By.xpath(field("app-dynamic-dropdown","Type")+"//*[contains(@class,'p-dropdown-label')]")).getText(); }
    public boolean typeDisabled() { return driver.findElement(By.xpath(field("app-dynamic-dropdown","Type")+"//div[contains(concat(' ',normalize-space(@class),' '),' p-dropdown ')]")).getDomAttribute("class").contains("p-disabled"); }
    public String date(String kind) { return driver.findElement(By.xpath("//app-request-modal//app-dynamic-calendar[.//label[normalize-space(translate(.,'*',''))='"+(kind.equals("HAUL")?"Haul Request Date":"Maint Request Date")+"']]//input")).getDomProperty("value"); }
    public boolean emptyAssets() { return driver.findElement(By.xpath(field("app-dynamic-multiselect-dropdown","Asset")+"//div[contains(concat(' ',normalize-space(@class),' '),' p-multiselect-label ')]")).getText().startsWith("Select "); }
    public String selectedMaintenanceType() { return driver.findElement(By.xpath(field("app-dynamic-dropdown","Maintenance Type")+"//*[contains(@class,'p-dropdown-label')]")).getText(); }
    public void validateWithoutAsset() { org.testng.Assert.assertTrue(emptyAssets(),"Only an empty-asset form may be validated by this page object"); click(By.xpath("//app-request-modal//button[normalize-space()='Add Request']")); }
    public void awaitRequired(String field) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-request-modal//*[self::app-dynamic-multiselect-dropdown or self::app-dynamic-dropdown][.//label[normalize-space(translate(.,'*',''))='"+field+"']]//p[contains(@class,'error-message') and contains(.,'required')]")));
    }
    public boolean confirmationVisible() { return driver.findElements(By.cssSelector(".p-confirm-dialog")).stream().anyMatch(WebElement::isDisplayed); }
    public boolean resultVisible() { return driver.findElements(By.xpath("//span[contains(@class,'p-dialog-title')][normalize-space()='Request Summary']")).stream().anyMatch(WebElement::isDisplayed); }
    public boolean isOpen() { return driver.findElements(By.cssSelector("app-request-modal")).stream().anyMatch(WebElement::isDisplayed); }
    public void close() {
        By headerButtons=By.xpath("//div[contains(concat(' ',normalize-space(@class),' '),' p-dynamic-dialog ')][.//app-request-modal]//div[contains(concat(' ',normalize-space(@class),' '),' p-dialog-header ')]//button");
        var buttons=driver.findElements(headerButtons).stream().filter(WebElement::isDisplayed).toList();
        org.testng.Assert.assertEquals(buttons.size(),1,"The Request dialog must expose one unambiguous close control");
        click(headerButtons); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("app-request-modal")));
    }
}
