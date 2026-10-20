package com.dits.novaassure.pages;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class RepublicOrganizationsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public RepublicOrganizationsPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String text) { return By.xpath("//button[normalize-space()='"+text+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private void enter(String placeholder,String value) {
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-organization-add input[placeholder='"+placeholder+"']")));
        input.clear(); input.sendKeys(value,Keys.TAB);
    }
    public void add() { click(button("Add Organization")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Enter title']"))); ready(); }
    public void dummySettings(String title) {
        enter("Enter title",title); enter("Enter domain",title.toLowerCase()+".example.invalid");
        enter("Enter pages title",title); enter("Enter subject prefix","E2E");
        enter("Enter email","fixture@example.invalid"); enter("Enter address","Automation fixture address");
        enter("Enter phone number","2025550100"); enter("e.g. smtp.gmail.com","smtp.example.invalid");
        enter("e.g. 587","587"); enter("Enter SMTP username","fixture@example.invalid");
        enter("Enter SMTP password","Dummy-Not-A-Real-Smtp-Password-123");
        click(By.cssSelector("label[for='smtpStartTlsEnable_true']"));
    }
    public void logos(Path file) {
        for(String key:new String[]{"loginLogo","dashboardLogo","smallDashboardLogo","iconLogo"})
            driver.findElement(By.id("file-"+key)).sendKeys(file.toAbsolutePath().toString());
    }
    public void submit() { click(button("Add Organization")); }
    public void awaitList() { wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com/admin/organizations")); ready(); }
    public void search(String name) {
        WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-organization-list input[placeholder='Search here...']")));
        el.clear(); el.sendKeys(name,Keys.ENTER);
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//app-organization-list//td[normalize-space()='"+name+"']")).isEmpty(); }
    public String view(String name) {
        search(name); click(By.xpath("//app-organization-list//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/organizations/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public String name() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//app-organization-detail//div[contains(@class,'intelligence-card')][.//div[contains(@class,'insight-label')][normalize-space()='Organization']]//div[contains(@class,'insight-value')]"))).getText();
    }
    public void awaitLogos() {
        wait.until(d->{
            var images=d.findElements(By.cssSelector(".logo-image-wrap img"));
            return images.size()==4&&images.stream().allMatch(i->Integer.parseInt(i.getDomProperty("naturalWidth"))>0);
        });
    }
    public void rename(String title) {
        String detail=driver.getCurrentUrl(); click(button("Edit")); ready();
        enter("Enter title",title); click(button("Update Organization"));
        wait.until(ExpectedConditions.urlToBe(detail)); ready();
    }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() { click(By.cssSelector(".p-confirm-dialog-accept")); awaitList(); }
}
