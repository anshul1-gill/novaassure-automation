package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Invitation-based user CRUD. Never changes passwords or resends invitations. */
public class RepublicUsersPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public final String route;
    public RepublicUsersPage(WebDriver driver,boolean admin) {
        this.driver=driver; route=admin?"/admin/user":"/settings/users";
        wait=new WebDriverWait(driver,Duration.ofSeconds(45));
    }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By inputBy(String label) { return By.xpath("//app-users-add//app-input-field[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//input"); }
    private WebElement input(String label) { return wait.until(ExpectedConditions.visibilityOfElementLocated(inputBy(label))); }
    public void enter(String label,String value) { WebElement el=input(label); el.clear(); el.sendKeys(value,Keys.TAB); }
    public String inputValue(String label) { return input(label).getDomProperty("value"); }
    public void prepare(String first,String last,String email,String role) {
        enter("First Name",first); enter("Last Name",last); enter("Email",email);
        click(By.xpath("//app-users-add//app-dynamic-multiselect-dropdown[.//label[normalize-space(translate(.,'*',''))='Roles']]//div[contains(@class,'p-multiselect-trigger')]"));
        WebElement filter=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel input.p-multiselect-filter")));
        filter.sendKeys(role);
        click(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+role+"']"));
        filter.sendKeys(Keys.ESCAPE);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
    }
    public void submitEmpty() { click(button("Add User")); }
    public int visibleErrors() { return (int)driver.findElements(By.cssSelector("app-users-add .error-message")).stream().filter(WebElement::isDisplayed).count(); }
    public String save(boolean update) {
        click(button(update?"Update User":"Add User"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(route+"/detail/[0-9]+")); ready();
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String value(String label) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-users-details//label[normalize-space()='"+label+"']/following-sibling::div[contains(@class,'readonly-field')]"))).getText().trim();
    }
    public void edit(String expectedFirst) {
        click(button("Edit")); wait.until(ExpectedConditions.refreshed(ExpectedConditions.attributeToBe(inputBy("First Name"),"value",expectedFirst))); ready();
    }
    public void cancelEdit(String detailPath) { click(button("Cancel")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com"+detailPath)); ready(); }
    public void search(String email) {
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-users input[placeholder='Search here...']")));
        el.clear(); el.sendKeys(email,Keys.ENTER); ready();
    }
    private By row(String email) { return By.xpath("//app-users//tr[td[normalize-space()='"+email+"']]"); }
    public boolean hasRow(String email) { return !driver.findElements(row(email)).isEmpty(); }
    public String rowText(String email) { return driver.findElement(row(email)).getText(); }
    public String view(String email) {
        search(email); click(By.xpath("//app-users//td[normalize-space()='"+email+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(route+"/detail/[0-9]+")); ready();
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com"+route)); ready(); }
}
