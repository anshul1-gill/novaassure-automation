package com.dits.novaassure.pages;

import java.time.Duration;
import java.net.URI;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Unassigned maintenance templates; no emails, users or assets are selected. */
public class RepublicMaintenancePage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicMaintenancePage(WebDriver driver) {
        this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45));
    }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private WebElement input(String label) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-template-editor//*[self::app-input-field or self::app-input-number][.//label[normalize-space(translate(.,'*',''))='"+label+"']]//input")));
    }
    private void enter(String label,String value) { WebElement el=input(label); el.clear(); el.sendKeys(value,Keys.TAB); }
    public String prepare(String name) {
        enter("Template Name",name);
        click(By.xpath("//app-template-editor//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='Group']]//div[contains(@class,'p-dropdown-trigger')]"));
        WebElement option=wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("li[role=option]")));
        String classification=option.getText(); option.click();
        enter("Service","E2E isolated service");
        click(By.cssSelector("app-template-editor input[placeholder='Select Date']"));
        click(By.cssSelector(".p-datepicker-today span"));
        enter("Repeat Days","30"); enter("Upcoming Schedule Alert (Days)","7");
        return classification;
    }
    public void create() { click(button("Add Template")); listAfterSave(); }
    private void listAfterSave() { wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/maintenance/templates")); ready(); }
    public WebElement row(String name) {
        return findRow(name).orElseThrow(()->new AssertionError("Run-owned maintenance template not found: "+name));
    }
    public boolean hasRow(String name) {
        return findRow(name).isPresent();
    }
    private java.util.Optional<WebElement> findRow(String name) {
        ready(); wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("app-templates-page app-table")));
        java.util.List<WebElement> first=driver.findElements(By.cssSelector(".p-paginator-first"));
        if(!first.isEmpty()&&first.get(0).isEnabled()) changePage(first.get(0));
        while(true) {
            java.util.List<WebElement> rows=driver.findElements(By.xpath("//app-templates-page//tr[td[normalize-space()='"+name+"']]"));
            if(!rows.isEmpty()) return java.util.Optional.of(rows.get(0));
            java.util.List<WebElement> next=driver.findElements(By.cssSelector(".p-paginator-next"));
            if(next.isEmpty()||!next.get(0).isEnabled()) return java.util.Optional.empty();
            changePage(next.get(0));
        }
    }
    private void changePage(WebElement button) {
        String before=driver.findElement(By.cssSelector(".p-paginator-current")).getText(); button.click();
        wait.until(d->!d.findElement(By.cssSelector(".p-paginator-current")).getText().equals(before));
    }
    public String edit(String name) {
        row(name).findElement(By.xpath(".//button[.//*[contains(@class,'pi-pencil')]]")).click();
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/maintenance/templates/edit/[0-9]+")); ready();
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() { return input("Template Name").getAttribute("value"); }
    public void rename(String name) { enter("Template Name",name); click(button("Update Template")); listAfterSave(); }
    public void requestDelete(String name) {
        row(name).findElement(By.xpath(".//button[.//*[contains(@class,'pi-trash')]]")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog")));
    }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); ready(); }
    public void submitEmpty() { click(button("Add Template")); }
    public int serviceRows() { return driver.findElements(By.cssSelector(".command-field-row")).size(); }
    public void addServiceRow() { click(button("Add Row")); }
    public void removeLastServiceRow() {
        java.util.List<WebElement> rows=driver.findElements(By.cssSelector(".command-field-row"));
        rows.get(rows.size()-1).findElement(By.xpath(".//button[.//*[contains(@class,'pi-minus')]]")).click();
    }
}
