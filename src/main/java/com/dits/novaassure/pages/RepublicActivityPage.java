package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Activity reads, local grouping, expansion, search and CSV download only. */
public class RepublicActivityPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String TABLE="app-activity app-simple-expandable-table";
    public RepublicActivityPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    public void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); wait.until(d->!d.findElements(By.cssSelector(TABLE+" .p-datatable-thead th")).isEmpty()); }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    public String grouping() { return driver.findElement(By.cssSelector("app-activity app-dropdown .p-dropdown-label")).getText().trim(); }
    public void grouping(String label) {
        click(By.cssSelector("app-activity app-dropdown .p-dropdown-trigger")); click(By.xpath("//li[@role='option'][normalize-space()='"+label+"']"));
        wait.until(d->grouping().equals(label)); ready();
    }
    public List<Map<String,String>> rows() {
        return wait.until(ExpectedConditions.refreshed(d->{
            var headers=d.findElements(By.cssSelector(TABLE+" .p-datatable-thead th")).stream().map(e->e.getText().trim().toUpperCase(Locale.ROOT)).toList();
            List<Map<String,String>> result=new ArrayList<>();
            for(WebElement tr:d.findElements(By.cssSelector(TABLE+" .parent-tr"))) {
                var cells=tr.findElements(By.xpath("./td")); if(cells.size()!=headers.size()) continue;
                Map<String,String> row=new LinkedHashMap<>(); for(int i=0;i<headers.size();i++) if(!headers.get(i).isBlank()) row.put(headers.get(i),cells.get(i).getText().trim()); result.add(row);
            }
            return result;
        }));
    }
    public void awaitRows(java.util.function.Predicate<List<Map<String,String>>> condition) { wait.until(d->condition.test(rows())); }
    public void search(String value) {
        WebElement el=driver.findElement(By.cssSelector("app-activity input[aria-label='Search activities']"));
        Keys modifier=driver instanceof org.openqa.selenium.remote.RemoteWebDriver remote&&remote.getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;
        el.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE,value,Keys.TAB);
    }
    public int toggles() { return driver.findElements(By.cssSelector(TABLE+" .parent-tr .total-records-badge")).size(); }
    public void expandFirst() { click(By.cssSelector(TABLE+" .parent-tr .total-records-badge")); wait.until(d->!d.findElements(By.cssSelector(TABLE+" .child-tr")).isEmpty()); }
    public int children() { return driver.findElements(By.cssSelector(TABLE+" .child-tr")).size(); }
    public void collapseFirst() { click(By.cssSelector(TABLE+" .parent-tr .total-records-badge")); wait.until(d->d.findElements(By.cssSelector(TABLE+" .child-tr")).isEmpty()); }
    public int totalFilteredRecords() {
        var labels=driver.findElements(By.cssSelector(TABLE+" .p-paginator-current"));
        if(labels.isEmpty()) return rows().size();
        var m=java.util.regex.Pattern.compile("of\\s+([0-9,]+)\\s+entries").matcher(labels.get(0).getText());
        org.testng.Assert.assertTrue(m.find(),"Activity pagination must expose its filtered total"); return Integer.parseInt(m.group(1).replace(",",""));
    }
    public void exportCsv() { click(By.xpath("//app-activity//button[normalize-space()='Export CSV']")); }
}
