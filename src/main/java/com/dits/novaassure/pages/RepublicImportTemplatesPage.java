package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Name-scoped import-template definitions. No workbook upload/import or device action. */
public class RepublicImportTemplatesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicImportTemplatesPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    public void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-templates #templateName"))); }
    public void loaded() { ready(); wait.until(d->!d.findElements(By.cssSelector("app-templates .modern-template-card")).isEmpty()||d.findElements(By.cssSelector(".p-toast-message")).stream().anyMatch(e->e.isDisplayed()&&e.getText().contains("Templates loaded successfully."))); }
    private void click(By by) { ready(); WebElement el=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",el); el.click(); }
    private By button(String label) { return By.xpath("//app-templates//button[normalize-space()='"+label+"']"); }
    public void module(String label) { click(By.cssSelector("app-templates p-dropdown .p-dropdown-trigger")); click(By.xpath("//li[@role='option'][normalize-space()='"+label+"']")); wait.until(d->!available().isEmpty()); }
    public String module() { return driver.findElement(By.cssSelector("app-templates p-dropdown .p-dropdown-label")).getText().trim(); }
    public List<String> available() { return driver.findElements(By.cssSelector("app-templates .modern-fields-col:first-child .modern-field-label")).stream().map(e->e.getText().replace("\u2713","").trim()).toList(); }
    private String field(String label) { return "//app-templates//div[contains(@class,'modern-fields-col')][1]//div[contains(@class,'modern-field-row')][label[normalize-space(translate(.,'\u2713',''))='"+label+"']]"; }
    public void choose(String label,boolean selected) { WebElement row=driver.findElement(By.xpath(field(label))); if(row.findElement(By.cssSelector("input[type=checkbox]")).isSelected()!=selected) click(By.xpath(field(label)+"//div[contains(@class,'p-checkbox-box')]")); }
    public void name(String name) {
        WebElement el=driver.findElement(By.cssSelector("app-templates #templateName"));
        Keys modifier=driver instanceof org.openqa.selenium.remote.RemoteWebDriver remote&&remote.getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;
        el.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE,name,Keys.TAB);
    }
    public String name() { return driver.findElement(By.cssSelector("app-templates #templateName")).getDomProperty("value"); }
    public List<String> headers() { return driver.findElements(By.cssSelector("app-templates .csv-template-forge-table th")).stream().map(e->e.getText().trim()).toList(); }
    public boolean canSave() { return driver.findElement(button("Add Template")).isEnabled(); }
    public boolean canDownload() { return driver.findElement(button("Download Excel")).isEnabled(); }
    public void save() { click(button("Add Template")); ready(); }
    public void selectAll() { click(button("Select All")); }
    public void clear() { click(button("Clear")); }
    private String card(String name) { return "//app-templates//div[contains(concat(' ',normalize-space(@class),' '),' modern-template-card ')][.//span[contains(@class,'modern-template-name') and normalize-space()='"+name+"']]"; }
    public Set<String> names() { Set<String> names=new LinkedHashSet<>(); for(WebElement el:driver.findElements(By.cssSelector("app-templates .modern-template-name"))) names.add(el.getText().trim()); return names; }
    public boolean exists(String name) { return !driver.findElements(By.xpath(card(name))).isEmpty(); }
    public void awaitExists(String name,boolean exists) { wait.until(d->exists(name)==exists); }
    private void action(String name,String icon) { click(By.xpath(card(name)+"//button[.//*[contains(@class,'"+icon+"')]]")); }
    public List<String> preview(String name) {
        action(name,"pi-eye"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modern-preview-content")));
        return wait.until(ExpectedConditions.refreshed(d->{
            if(!name.equals(d.findElement(By.cssSelector(".modern-preview-title")).getText().trim())) return null;
            var fields=d.findElements(By.cssSelector(".modern-preview-field")); if(fields.isEmpty()) return null;
            return fields.stream().map(e->e.getText().trim()).toList();
        }));
    }
    public void closePreview() { click(By.xpath("//div[contains(@class,'p-dialog')][.//div[contains(@class,'modern-preview-content')]]//button[contains(@class,'p-dialog-header-close')]")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modern-preview-content"))); }
    public void reuse(String name) { action(name,"pi-copy"); wait.until(d->name().equals(name)); }
    public void download(String name) { action(name,"pi-download"); }
    public void downloadBuilder() { click(button("Download Excel")); }
    public void requestDelete(String name) { action(name,"pi-trash"); WebElement dialog=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); org.testng.Assert.assertTrue(dialog.getText().contains(name),"Confirmation must identify the own template"); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); ready(); }
    public void dnpSample() {
        int expected=headers().size()+3; choose("Is Dnp Device",true); wait.until(d->d.findElements(By.cssSelector("app-templates .modern-fields-col")).size()==3);
        for(int column:new int[]{2,3}) click(By.cssSelector("app-templates .modern-fields-col:nth-child("+column+") .modern-field-row .p-checkbox-box"));
        wait.until(d->headers().size()==expected);
    }
    public void addDnpGroupField() {
        int expected=headers().size()+1; click(button("Add DNP Field Details Group"));
        click(By.cssSelector("app-templates .modern-fields-col:nth-child(3) .modern-field-group:last-of-type .modern-field-row .p-checkbox-box"));
        wait.until(d->headers().size()==expected);
    }
}
