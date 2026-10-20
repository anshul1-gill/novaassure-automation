package com.dits.novaassure.pages;

import java.net.URI;
import java.nio.file.*;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;

/** Switch only between the captured Republic customer and this run's disposable customer. */
public class RepublicCustomerContextPage {
    private final WebDriver driver; private final WebDriverWait wait; private final Path ledger;
    private String originalPath,fixtureName,fixturePath; private boolean changed;
    private static final String ORIGIN="https://app.dev.novaassure.com";
    public RepublicCustomerContextPage(WebDriver driver,Path ledger){this.driver=driver;this.ledger=ledger;wait=new WebDriverWait(driver,Duration.ofSeconds(45));}
    private void record(String text)throws Exception {Files.createDirectories(ledger.toAbsolutePath().getParent());Files.writeString(ledger,text+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
    private void ready(){wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));}
    private void click(By by){ready();wait.until(ExpectedConditions.elementToBeClickable(by)).click();}
    public boolean admin(){return URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/");}
    public void panel(boolean target){if(admin()!=target){wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed)));click(By.cssSelector(".user-menu"));click(By.xpath("//a[@role='menuitem'][.//span[normalize-space()='"+(target?"Admin":"Switch to Customer")+"']]"));wait.until(d->admin()==target);ready();}}
    public void organization(){Assert.assertEquals(driver.findElement(By.cssSelector("app-footer strong a")).getText().trim(),"Republic Services");}
    public void open(String path,String component){driver.get(ORIGIN+path);wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(component)));ready();Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),path);organization();}
    private void verifyPrincipal(String name){open("/support","app-support");wait.until(ExpectedConditions.attributeToBe(By.cssSelector("app-support input[placeholder='Enter customer name']"),"value",name));}
    public void captureOriginal()throws Exception {verifyPrincipal("Republic");panel(true);open("/admin/customers","app-customers");RepublicCustomersPage c=new RepublicCustomersPage(driver);originalPath=c.view("Republic");Assert.assertEquals(c.detail("Name"),"Republic");record("ORIGINAL_CONTEXT Republic Services Republic "+originalPath);}
    public void enter(String name,String path)throws Exception {Assert.assertTrue(name.matches("E2E-Republic-ViewFlow-[0-9a-f]{8}-customer"));Assert.assertTrue(path.matches("/admin/customers/detail/[0-9]+"));fixtureName=name;fixturePath=path;changed=true;switchTo(name,path);verifyPrincipal(name);record("FIXTURE_CONTEXT_VERIFIED "+name+" "+path);}
    private void switchTo(String name,String expected)throws Exception {
        panel(true);open("/admin/customers","app-customers");RepublicCustomersPage c=new RepublicCustomersPage(driver);Assert.assertEquals(c.view(name),expected);Assert.assertEquals(c.detail("Name"),name);
        open("/admin/customers","app-customers");c.search(name);record("CUSTOMER_SWITCH_INTENT "+name+" "+expected);
        click(By.xpath("//app-customers//tbody/tr[td[normalize-space()='"+name+"']]//button[.//span[contains(@class,'pi-arrow-right')]]"));wait.until(d->!admin());ready();
    }
    public void assertFixture(){organization();Assert.assertNotNull(fixturePath);Assert.assertEquals(driver.findElement(By.cssSelector("app-header .navbar-customer-name")).getText().trim(),fixtureName,"Owned customer context required");}
    public void restore()throws Exception {if(changed){switchTo("Republic",originalPath);verifyPrincipal("Republic");record("ORIGINAL_CONTEXT_RESTORED "+originalPath);changed=false;}}
}
