package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class RepublicGroupsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final By NAME=By.cssSelector(".p-dialog input[placeholder='Enter group name']");
    public RepublicGroupsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String text) { return By.xpath("//button[normalize-space()='"+text+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    public void addDialog() { click(button("Add Group")); wait.until(ExpectedConditions.visibilityOfElementLocated(NAME)); ready(); }
    public void enterName(String name) { WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(NAME)); input.clear(); input.sendKeys(name); }
    public boolean canCreate() { return driver.findElement(By.xpath("//div[contains(@class,'p-dialog')]//button[normalize-space()='Add Group']")).isEnabled(); }
    public void closeDialog() { click(By.cssSelector(".p-dialog-header button")); wait.until(ExpectedConditions.invisibilityOfElementLocated(NAME)); }
    public void selectType(String type) { click(By.cssSelector(".p-dialog p-dropdown")); click(By.xpath("//li[@role='option'][normalize-space()='"+type+"']")); }
    public String submitCreate() {
        click(By.xpath("//div[contains(@class,'p-dialog')]//button[normalize-space()='Add Group']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/settings/groups/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".group-name p"))).getText(); }
    public void awaitName(String name) { wait.until(ExpectedConditions.textToBe(By.cssSelector(".group-name p"),name)); }
    public void edit() { click(button("Edit")); wait.until(ExpectedConditions.visibilityOfElementLocated(NAME)); ready(); }
    public void update() { click(button("Update Group")); }
    public void search(String name) { wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Search here...']"))).sendKeys(name); }
    public void openResult(String name) { click(By.xpath("//td[normalize-space()='"+name+"']")); }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//td[normalize-space()='"+name+"']")).isEmpty(); }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() {
        click(By.cssSelector(".p-confirm-dialog-accept"));
        wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/settings/groups")); ready();
    }
}
