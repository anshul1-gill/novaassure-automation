package com.dits.novaassure.pages;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;

/** Organization-wide report forms: drafts only. No Trigger or valid-Save operation is exposed. */
public class RepublicAdminReportDraftPage {
    public record Snapshot(String time,List<String> emails) {
        public Snapshot {emails=emails.stream().sorted().toList();}
        @Override public String toString(){return "ReportSnapshot(redacted)";}
        public String fingerprint(){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((time+"\n"+String.join("\n",emails)).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
    }
    private final WebDriver driver;private final WebDriverWait wait;
    private final By time=By.cssSelector("app-report-form app-datetime-picker input"),email=By.cssSelector("app-report-form app-input-chips input"),tokens=By.cssSelector("app-report-form .p-chips-token"),remove=By.cssSelector("app-report-form .p-chips-token-icon");
    public RepublicAdminReportDraftPage(WebDriver d){driver=d;wait=new WebDriverWait(d,Duration.ofSeconds(45));}
    private By button(String text){return By.xpath("//app-report-form//button[normalize-space()='"+text+"']");}
    private void ready(){wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));}
    private void settled(){wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed)));}
    private void click(By by){ready();settled();wait.until(ExpectedConditions.elementToBeClickable(by)).click();}
    public void scope(){Assert.assertEquals(driver.findElement(By.cssSelector("app-footer strong a")).getText().trim(),"Republic Services");Assert.assertEquals(driver.findElement(By.cssSelector("app-header .navbar-customer-name")).getText().trim(),"Republic");}
    public void tab(String name){By by=By.xpath("//a[@role='tab'][.//span[normalize-space()='"+name+"']]");click(by);wait.until(ExpectedConditions.attributeToBe(by,"aria-selected","true"));ready();wait.until(ExpectedConditions.visibilityOfElementLocated(button("Edit")));scope();}
    public Snapshot snapshot(){ready();return wait.until(ExpectedConditions.refreshed(d->new Snapshot(d.findElement(time).getDomProperty("value"),d.findElements(tokens).stream().map(e->e.getText().trim()).toList())));}
    public boolean readonly(){return !driver.findElement(time).isEnabled()&&!driver.findElement(email).isEnabled();}
    public boolean editing(){return driver.findElements(button("Cancel")).stream().anyMatch(WebElement::isDisplayed)&&driver.findElement(email).isEnabled();}
    public boolean valid(){return !driver.findElements(By.cssSelector("app-report-form form.ng-valid")).isEmpty();}
    public boolean invalidEmails(){return !driver.findElements(By.cssSelector("app-report-form p-chips.ng-invalid")).isEmpty();}
    public void edit(){scope();click(button("Edit"));wait.until(d->editing());}
    public void cancel(){click(button("Cancel"));wait.until(d->readonly());}
    public void changeTime(){
        Assert.assertTrue(editing());String before=driver.findElement(time).getDomProperty("value");click(By.cssSelector("app-report-form app-datetime-picker .p-datepicker-trigger"));wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-datepicker .p-hour-picker")));settled();wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".p-datepicker .p-hour-picker button"))).click();click(By.cssSelector("app-report-form h3"));wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-datepicker")));wait.until(d->!d.findElement(time).getDomProperty("value").isBlank()&&!d.findElement(time).getDomProperty("value").equals(before));
    }
    public void clearEmails(){Assert.assertTrue(editing());int limit=100;while(!driver.findElements(remove).isEmpty()){Assert.assertTrue(limit-->0,"Unexpected number of recipient chips");int count=driver.findElements(remove).size();driver.findElements(remove).get(0).click();wait.until(d->d.findElements(remove).size()<count);}}
    public void addEmail(String value){Assert.assertTrue(editing());wait.until(ExpectedConditions.elementToBeClickable(email)).sendKeys(value,Keys.ENTER,Keys.TAB);}
    public void onlyEmail(String value){clearEmails();addEmail(value);}
    public void editFirstEmail(String value){Assert.assertTrue(editing());Assert.assertFalse(driver.findElements(tokens).isEmpty());driver.findElements(tokens).get(0).click();WebElement input=wait.until(ExpectedConditions.elementToBeClickable(email));wait.until(d->!d.findElement(email).getDomProperty("value").isBlank());Keys modifier=((org.openqa.selenium.remote.RemoteWebDriver)driver).getCapabilities().getPlatformName().is(Platform.MAC)?Keys.COMMAND:Keys.CONTROL;input.sendKeys(Keys.chord(modifier,"a"),Keys.BACK_SPACE,value,Keys.ENTER,Keys.TAB);}
    public void submitInvalidEmails(){
        scope();Assert.assertTrue(editing());Assert.assertTrue(invalidEmails(),"Only an invalid email field may attempt validation");Assert.assertFalse(valid(),"A valid report configuration must never be saved by this page object");Assert.assertFalse(driver.findElements(By.cssSelector("app-report-form form.ng-invalid")).isEmpty());click(button("Save"));wait.until(d->d.findElements(By.cssSelector("app-input-chips .error-message")).stream().anyMatch(WebElement::isDisplayed));Assert.assertTrue(editing(),"Validation should keep the draft in edit mode");Assert.assertTrue(driver.findElements(By.cssSelector(".p-toast-message-success")).stream().noneMatch(e->e.isDisplayed()&&(e.getText().toLowerCase().contains("updated")||e.getText().toLowerCase().contains("saved"))),"Invalid draft unexpectedly reported a saved configuration");
    }
    public String emailError(){return driver.findElements(By.cssSelector("app-input-chips .error-message")).stream().filter(WebElement::isDisplayed).map(WebElement::getText).collect(java.util.stream.Collectors.joining(" "));}
    public boolean triggerVisible(){return driver.findElements(button("Trigger")).stream().anyMatch(WebElement::isDisplayed);}
    public boolean timeReadonly(){return driver.findElement(time).getDomAttribute("readonly")!=null;}
}
