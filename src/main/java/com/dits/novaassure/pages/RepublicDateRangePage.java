package com.dits.novaassure.pages;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Shared visible date-picker controls; no application-state injection. */
public class RepublicDateRangePage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String root;
    public RepublicDateRangePage(WebDriver driver,String root) { this.driver=driver; this.root=root; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void click(By by) { WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    public String value() { return driver.findElement(By.cssSelector(root+" app-date-picker input")).getDomProperty("value"); }
    public void preset(String label) {
        click(By.cssSelector(root+" app-date-picker input"));
        click(By.xpath("//ngx-daterangepicker-bootstrap//li[normalize-space()='"+label+"']"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("ngx-daterangepicker-bootstrap .daterangepicker.shown")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));
        wait.until(d->!value().isBlank());
    }
    public void clear() {
        click(By.cssSelector(root+" app-date-picker .clear-action"));
        wait.until(d->value().isBlank());
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));
    }
    public boolean hasClear() { return driver.findElements(By.cssSelector(root+" app-date-picker .clear-action")).stream().anyMatch(WebElement::isDisplayed); }
}
