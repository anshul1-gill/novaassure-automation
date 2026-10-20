package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Saves report definitions with automation off; preview requests do not send scheduled reports. */
public class RepublicSavedReportsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicSavedReportsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String text) { return By.xpath("//app-parent-report-view//button[normalize-space()='"+text+"']"); }
    private void center(WebElement el) { ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center',inline:'nearest'});",el); }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); center(el); el.click(); }
    private void enter(By by,String value) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(by)); center(el); el.clear(); el.sendKeys(value,Keys.TAB); }
    public boolean categoryExists(String title) { return !driver.findElements(By.xpath("//app-report-category-list//td[normalize-space()='"+title+"']")).isEmpty(); }
    public void awaitCatalogue() { wait.until(d->!d.findElements(By.cssSelector("app-report-category-list .p-datatable-tbody tr")).isEmpty()); ready(); }
    public String startCategory(String title) {
        awaitCatalogue(); click(By.xpath("//app-report-category-list//tr[td[normalize-space()='"+title+"']]//button[.//*[contains(@class,'pi-plus')]]"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("(/admin)?/reports/detail/[0-9]+"));
        awaitConfiguration(); return URI.create(driver.getCurrentUrl()).getPath();
    }
    public void awaitConfiguration() { wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-parent-report-view .steps-section app-date-picker"))); ready(); }
    public void cancelConfiguration() { click(button("Cancel")); awaitList(); }
    private void component(String id,boolean state) {
        var els=driver.findElements(By.id(id)); if(els.isEmpty()) return;
        if(els.get(0).isSelected()!=state) click(By.cssSelector("app-parent-report-view label[for='"+id+"']"));
    }
    private By dropdown(String label) { return By.xpath("//app-parent-report-view//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//div[contains(@class,'p-dropdown-trigger')]"); }
    private String firstMetric() {
        click(dropdown("Data Metric / Data Source"));
        WebElement option=wait.until(d->d.findElements(By.cssSelector(".p-dropdown-panel li[role=option]")).stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
        String text=option.getText(); center(option); option.click();
        wait.until(d->d.findElements(By.cssSelector(".p-dropdown-panel")).stream().noneMatch(WebElement::isDisplayed)); return text;
    }
    public void chooseAsset(boolean custom,String asset) {
        String label=custom?"Assets":"Select Items";
        click(By.xpath("//app-parent-report-view//app-dynamic-multiselect-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//div[contains(@class,'p-multiselect-trigger')]"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        var filters=driver.findElements(By.cssSelector(".p-multiselect-panel input.p-multiselect-filter")); if(!filters.isEmpty()) filters.get(0).sendKeys(asset);
        click(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+asset+"']")); click(By.cssSelector(".p-multiselect-panel .p-multiselect-close"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
    }
    public String configure(boolean custom,String asset) {
        component("summaryCheckbox",false); component("chartCheckbox",false); component("mapCheckbox",false); component("tableCheckbox",true);
        String metric=custom?"custom criteria":firstMetric(); chooseAsset(custom,asset); return metric;
    }
    public String selectedAssets(boolean custom) { String label=custom?"Assets":"Select Items"; return wait.until(d->{
        String text=d.findElement(By.xpath("//app-parent-report-view//app-dynamic-multiselect-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//*[contains(@class,'p-multiselect-label') and not(contains(@class,'container'))]")).getText();
        return text.startsWith("Select ")||text.isBlank()?null:text;
    }); }
    public boolean canNext() { return driver.findElement(button("Next")).isEnabled(); }
    public void preview() { click(button("Next")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-parent-report-view//h3[normalize-space()='Preview Report']"))); ready(); }
    public void finalizeStep() { click(button("Next")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-parent-report-view input[placeholder='Enter report name']"))); ready(); }
    public String reportName() { return driver.findElement(By.cssSelector("app-parent-report-view input[placeholder='Enter report name']")).getDomProperty("value"); }
    public void reportName(String name) { enter(By.cssSelector("app-parent-report-view input[placeholder='Enter report name']"),name); }
    public String description() { return driver.findElement(By.cssSelector("app-parent-report-view textarea[placeholder='Enter report description (optional)']")).getDomProperty("value"); }
    public void description(String value) { enter(By.cssSelector("app-parent-report-view textarea[placeholder='Enter report description (optional)']"),value); }
    public boolean automated() { return driver.findElement(By.cssSelector("app-parent-report-view p-inputswitch[formcontrolname='isAutomated'] input[type=checkbox]")).isSelected(); }
    public void automation(boolean value) { if(automated()!=value) click(By.cssSelector("app-parent-report-view p-inputswitch[formcontrolname='isAutomated'] .p-inputswitch-slider")); }
    public boolean canSave(boolean edit) { return driver.findElement(button(edit?"Update Report":"Add Report")).isEnabled(); }
    public void save(boolean edit) { org.testng.Assert.assertFalse(automated(),"Scheduled delivery must stay disabled"); click(button(edit?"Update Report":"Add Report")); awaitList(); }
    public void back() { click(button("Back")); }
    public void cancelFinal() { back(); back(); awaitConfiguration(); cancelConfiguration(); }
    public void awaitList() { wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-parent-report-view .submitted-reports-section"))); ready(); }
    public void search(String name) {
        awaitList(); enter(By.cssSelector("app-parent-report-view input[placeholder='Search here...']"),name);
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector(".submitted-reports-section .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector(".submitted-reports-section .p-datatable-tbody > tr")); return !rows.isEmpty()&&rows.stream().allMatch(row->row.getText().contains(name));
        }));
    }
    private By row(String name) { return By.xpath("//app-parent-report-view//div[contains(@class,'submitted-reports-section')]//tr[td[normalize-space()='"+name+"']]"); }
    public boolean hasRow(String name) { return !driver.findElements(row(name)).isEmpty(); }
    public String rowText(String name) { return driver.findElement(row(name)).getText(); }
    private void action(String name,String icon) { search(name); click(By.xpath("//app-parent-report-view//div[contains(@class,'submitted-reports-section')]//tr[td[normalize-space()='"+name+"']]//button[.//*[contains(@class,'"+icon+"')]]")); }
    public void edit(String name) { action(name,"pi-pencil"); awaitConfiguration(); }
    public void view(String name) { action(name,"pi-eye"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-parent-report-view//h3[normalize-space()='Preview: "+name+"']"))); ready(); }
    public void closePreview() { click(button("Close")); awaitList(); }
    public void catalogueDelete(String category,String name) {
        awaitCatalogue();
        By parent=By.xpath("//app-report-category-list//tr[td[normalize-space()='"+category+"']]");
        var toggles=driver.findElement(parent).findElements(By.xpath(".//button[.//*[contains(@class,'pi-chevron-right')]]"));
        if(!toggles.isEmpty()) { center(toggles.get(0)); toggles.get(0).click(); }
        click(By.xpath("//app-report-category-list//tr[td[normalize-space()='"+name+"']]//button[.//*[contains(@class,'pi-trash')]]"));
        WebElement dialog=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog")));
        org.testng.Assert.assertTrue(dialog.getText().contains(name),"Confirmation must identify the exact run-owned report");
    }
    public void requestDelete(String name) { action(name,"pi-trash"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); ready(); }
}
