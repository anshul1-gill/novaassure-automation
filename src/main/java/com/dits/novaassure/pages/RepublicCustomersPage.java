package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class RepublicCustomersPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicCustomersPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String text) { return By.xpath("//button[normalize-space()='"+text+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By nameInput() { return By.cssSelector("app-customers-add input[placeholder='Enter Name']"); }
    public void setName(String name) {
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput())); input.clear(); input.sendKeys(name,Keys.TAB);
    }
    public void select(String label,String text) {
        click(By.xpath("//app-customers-add//app-dynamic-dropdown[.//label[normalize-space(translate(.,'*',''))='"+label+"']]//p-dropdown"));
        click(By.xpath("//li[@role='option'][normalize-space()='"+text+"']"));
    }
    public boolean canCreate() { return driver.findElement(button("Add")).isEnabled(); }
    public String create(String name,String profileName) {
        setName(name); select("Type","Default"); select("Customer Profile",profileName); select("Status","Inactive");
        click(button("Add"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/customers/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String detail(String label) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-customers-details//div[contains(@class,'data-item')][span[contains(@class,'data-label')][normalize-space()='"+label+"']]//span[contains(@class,'data-value')]"))).getText().trim();
    }
    public void edit(String expectedName) {
        click(button("Edit")); wait.until(ExpectedConditions.attributeToBe(nameInput(),"value",expectedName)); ready();
    }
    public void update() {
        click(button("Update"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/customers/detail/[0-9]+")); ready();
    }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/admin/customers")); ready(); }
    public void search(String name) {
        wait.until(d->!d.findElements(By.cssSelector("app-customers .p-datatable-thead th")).isEmpty());
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-customers input[placeholder='Search here...']")));
        input.clear(); input.sendKeys(name,Keys.ENTER); ready();
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-customers .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-customers .p-datatable-tbody > tr"));
            return !rows.isEmpty()&&rows.stream().allMatch(row->row.getText().toLowerCase(java.util.Locale.ROOT).contains(name.toLowerCase(java.util.Locale.ROOT)));
        }));
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//app-customers//td[normalize-space()='"+name+"']")).isEmpty(); }
    public String view(String name) {
        search(name); click(By.xpath("//app-customers//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/customers/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
}
