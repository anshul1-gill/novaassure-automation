package com.dits.novaassure.pages;

import java.net.URI;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** UI-only, reversible account context switching for the separately authorized UCSD scope. */
public class UcsdContextPage {
    public static final String ORIGIN="https://app.dev.novaassure.com";
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Path ledger;
    private String originalCustomerPath,ucsdLogo;
    private boolean changed,verified;
    public UcsdContextPage(WebDriver driver,Path ledger) { this.driver=driver; this.ledger=ledger; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    public void record(String text) { try { Files.createDirectories(ledger.toAbsolutePath().getParent()); Files.writeString(ledger,text+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); } catch(Exception e) { throw new IllegalStateException("Cannot record context evidence",e); } }
    public void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed))); WebElement e=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e); e.click(); }
    private boolean admin() { return URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/"); }
    private void panel(boolean target) { if(admin()!=target) { click(By.cssSelector(".user-menu")); click(By.xpath("//a[@role='menuitem'][.//span[normalize-space()='"+(target?"Admin":"Switch to Customer")+"']]")); wait.until(d->admin()==target); ready(); } }
    public String organization() { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-footer strong a"))).getText().trim(); }
    public String customerText() { return driver.findElements(By.cssSelector("app-header .navbar-customer-name")).stream().filter(WebElement::isDisplayed).map(e->e.getText().trim()).findFirst().orElse(""); }
    private void openRaw(String path,String component) { driver.get(ORIGIN+path); wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(component))); ready(); if(!URI.create(driver.getCurrentUrl()).getPath().equals(path)) throw new IllegalStateException("Unexpected redirect: "+URI.create(driver.getCurrentUrl()).getPath()); }
    private By orgRow(String name) { return By.xpath("//app-organization-list//tbody/tr[td[normalize-space()='"+name+"']]"); }
    private void findOrganization(String exact) {
        openRaw("/admin/organizations","app-organization-list"); wait.until(d->!d.findElements(By.cssSelector("app-organization-list thead th")).isEmpty());
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("app-organization-list input[placeholder='Search here...']")));
        Keys modifier=((org.openqa.selenium.remote.RemoteWebDriver)driver).getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;
        input.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE,exact,Keys.TAB);
        wait.until(ExpectedConditions.refreshed(d->{ int count=d.findElements(orgRow(exact)).size(); if(count>1) throw new IllegalStateException("Ambiguous organization: "+exact); return count==1; }));
    }
    private void switchOrganization(String exact) {
        panel(true); findOrganization(exact); record("ORG_SWITCH_INTENT "+exact); changed=true;
        click(By.xpath("//app-organization-list//tbody/tr[td[normalize-space()='"+exact+"']]//button[.//span[contains(@class,'pi-arrow-right')]]"));
        wait.until(d->d.findElements(By.cssSelector(".p-toast-message-success")).stream().anyMatch(e->e.getText().contains("Switched to organization: "+exact))); ready(); record("ORG_SWITCH_ACKNOWLEDGED "+exact+" displayed="+organization()); driver.navigate().refresh(); ready(); wait.until(d->organization().equals(exact)); record("ORG_SWITCHED "+exact);
    }
    private String verifyCustomer(String name) {
        openRaw("/admin/customers","app-customers"); RepublicCustomersPage customers=new RepublicCustomersPage(driver); customers.search(name);
        if(driver.findElements(By.xpath("//app-customers//tbody/tr[td[normalize-space()='"+name+"']]")).size()!=1) throw new IllegalStateException("Customer must match exactly once: "+name);
        String path=customers.view(name); ready(); if(!customers.detail("Name").equals(name)) throw new IllegalStateException("Customer name mismatch"); return path;
    }
    private void switchCustomer(String name,String expectedPath) {
        panel(true); String path=verifyCustomer(name); if(expectedPath!=null&&!path.equals(expectedPath)) throw new IllegalStateException("Original customer ID mismatch"); record("CUSTOMER_VERIFIED "+name+" "+path);
        openRaw("/admin/customers","app-customers"); new RepublicCustomersPage(driver).search(name); record("CUSTOMER_SWITCH_INTENT "+name);
        click(By.xpath("//app-customers//tbody/tr[td[normalize-space()='"+name+"']]//button[.//span[contains(@class,'pi-arrow-right')]]"));
        wait.until(d->!admin()); ready(); wait.until(d->customerText().equals(name)||d.findElements(By.cssSelector(".p-toast-message-success")).stream().anyMatch(e->e.getText().contains("Switched to customer: "+name))); record("CUSTOMER_SWITCHED "+name);
    }
    public void loginAndEnter(String email,String password) {
        driver.get(ORIGIN+"/login"); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type=email]"))).sendKeys(email); driver.findElement(By.cssSelector("input[type=password]")).sendKeys(password); click(By.cssSelector("button[type=submit]")); wait.until(d->!URI.create(d.getCurrentUrl()).getPath().equals("/login")); ready();
        wait.until(d->organization().equals("Republic Services")&&customerText().equals("Republic")); panel(true); originalCustomerPath=verifyCustomer("Republic"); record("ORIGINAL_CONTEXT Republic Services Republic "+originalCustomerPath);
        findOrganization("Republic Services"); findOrganization("Nova Assure"); switchOrganization("Nova Assure"); switchCustomer("UCSD",null);
        // Support renders the current principal's customer name even when header branding is a logo.
        openRaw("/support","app-support"); wait.until(ExpectedConditions.attributeToBe(By.cssSelector("app-support input[placeholder='Enter customer name']"),"value","UCSD"));
        var logos=driver.findElements(By.cssSelector("app-header img[alt='Customer Logo']")); ucsdLogo=logos.isEmpty()?null:logos.get(0).getAttribute("src"); verified=true; assertUcsd(); record("UCSD_CONTEXT_VERIFIED");
    }
    public void assertUcsd() {
        if(!verified||!URI.create(driver.getCurrentUrl()).getHost().equals("app.dev.novaassure.com")||!organization().equals("Nova Assure")) throw new IllegalStateException("Nova Assure/UCSD context required");
        String text=customerText(); if(!text.isEmpty()) { if(!text.equals("UCSD")) throw new IllegalStateException("Unexpected customer: "+text); }
        else { var logos=driver.findElements(By.cssSelector("app-header img[alt='Customer Logo']")); if(ucsdLogo==null||logos.size()!=1||!ucsdLogo.equals(logos.get(0).getAttribute("src"))) throw new IllegalStateException("UCSD branding changed"); }
    }
    public void open(String path,String component) { if(!path.startsWith("/settings/campus/")) throw new IllegalArgumentException("Campus route required"); openRaw(path,component); assertUcsd(); }
    public void restore() {
        if(!changed) return; record("RESTORE_STARTED"); verified=false; switchOrganization("Republic Services"); switchCustomer("Republic",originalCustomerPath); wait.until(d->organization().equals("Republic Services")&&customerText().equals("Republic")); record("ORIGINAL_CONTEXT_RESTORED"); changed=false;
    }
}
