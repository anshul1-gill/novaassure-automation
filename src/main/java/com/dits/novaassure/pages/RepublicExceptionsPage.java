package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Existing exceptions are read only. Resolve/Reopen actions are deliberately absent. */
public class RepublicExceptionsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String ROOT="app-exceptions-list";
    public RepublicExceptionsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    public void ready() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));
        wait.until(d->!d.findElements(By.cssSelector(ROOT+" .p-datatable-thead th")).isEmpty());
    }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    public List<Map<String,String>> rows() {
        return wait.until(ExpectedConditions.refreshed(d->{
            List<String> headers=d.findElements(By.cssSelector(ROOT+" .p-datatable-thead th")).stream().map(e->e.getText().trim().toUpperCase(Locale.ROOT)).toList();
            List<Map<String,String>> rows=new ArrayList<>();
            for(WebElement tr:d.findElements(By.cssSelector(ROOT+" .p-datatable-tbody > tr"))) {
                var cells=tr.findElements(By.xpath("./td")); if(cells.size()!=headers.size()||!tr.findElements(By.cssSelector(".no-data-text")).isEmpty()) continue;
                Map<String,String> row=new LinkedHashMap<>(); for(int i=0;i<headers.size();i++) row.put(headers.get(i),cells.get(i).getText().trim()); rows.add(row);
            }
            return rows;
        }));
    }
    private By quick(String label) { return By.xpath("//app-exceptions-list//button[normalize-space()='"+label+"']"); }
    public void toggle(String label) { click(quick(label)); ready(); }
    public boolean active(String label) { return driver.findElement(quick(label)).getDomAttribute("class").contains("active"); }
    public void awaitRows(java.util.function.Predicate<List<Map<String,String>>> condition) { wait.until(d->condition.test(rows())); }
    public void search(String query) { WebElement el=driver.findElement(By.cssSelector(ROOT+" input[aria-label='Search exceptions']")); el.clear(); el.sendKeys(query); }
    public void clearSearch() { driver.findElement(By.cssSelector(ROOT+" input[aria-label='Search exceptions']")).sendKeys(Keys.ESCAPE); wait.until(d->driver.findElement(By.cssSelector(ROOT+" input[aria-label='Search exceptions']")).getDomProperty("value").isEmpty()); }
    public void viewFirst() { view(0); }
    public void view(int index) { click(By.xpath("(//app-exceptions-list//tbody[contains(@class,'p-datatable-tbody')]/tr)["+(index+1)+"]//button[.//*[contains(@class,'pi-eye')]]")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-exception-summary .exception-summary-container"))); }
    public String summaryAsset() { return driver.findElement(By.cssSelector("app-exception-summary .asset-id")).getText().trim(); }
    public String summaryType() { return driver.findElement(By.cssSelector("app-exception-summary h3")).getText().trim(); }
    public String summaryStatus() { return driver.findElement(By.cssSelector("app-exception-summary .status-badge")).getText().trim(); }
    public boolean summaryCanReopen() { return driver.findElements(By.xpath("//app-exception-summary//button[normalize-space()='Reopen exception']")).stream().anyMatch(WebElement::isDisplayed); }
    public void cancelSummary() { click(By.xpath("//app-exception-summary//button[normalize-space()='Cancel']")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("app-exception-summary"))); }
}
