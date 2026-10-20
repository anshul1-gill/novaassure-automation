package com.dits.novaassure.pages;

import java.nio.file.*;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.*;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.SkipException;

/** Customer Assets import UI. Upload is explicit and never retried. */
public class RepublicAssetImportPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final By DIALOG=By.cssSelector("app-assets-upload");
    public RepublicAssetImportPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void click(By by) { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private By button(String name) { return By.xpath("//app-assets-upload//button[normalize-space()='"+name+"']"); }
    public void open() {
        click(By.xpath("//app-assets//button[normalize-space()='Actions']"));
        new org.openqa.selenium.interactions.Actions(driver).moveToElement(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[span[normalize-space()='Bulk Action']]")))).perform();
        click(By.xpath("//a[span[normalize-space()='Upload']]"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG));
    }
    public void downloads(Path folder)throws Exception {
        if(!(driver instanceof ChromiumDriver chrome))throw new SkipException("Import evidence downloads require local Chromium; skip before uploading");
        Files.createDirectories(folder); chrome.executeCdpCommand("Page.setDownloadBehavior",Map.of("behavior","allow","downloadPath",folder.toAbsolutePath().toString()));
    }
    public void select(Path file) { driver.findElement(By.cssSelector("app-assets-upload input[type=file]")).sendKeys(file.toAbsolutePath().toString()); }
    public boolean uploadEnabled() { return driver.findElement(button("Upload")).isEnabled(); }
    public String text() { return driver.findElement(DIALOG).getText(); }
    public void rejected(boolean oversize) {
        wait.until(ExpectedConditions.refreshed(d->{
            String messages=text()+" "+d.findElements(By.cssSelector(".p-toast-message")).stream().filter(WebElement::isDisplayed).map(WebElement::getText).collect(java.util.stream.Collectors.joining(" "));
            String value=messages.toLowerCase(); return oversize?value.contains("size"):(value.contains("file type")||value.contains("file format"));
        }));
    }
    public void cancel() {
        By controls=By.xpath("//div[contains(concat(' ',normalize-space(@class),' '),' p-dynamic-dialog ')][.//app-assets-upload]//div[contains(concat(' ',normalize-space(@class),' '),' p-dialog-header ')]//button");
        org.testng.Assert.assertEquals(driver.findElements(controls).stream().filter(WebElement::isDisplayed).count(),1L,"One unambiguous upload dialog close control required"); click(controls); closed();
    }
    public void closed() { wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG)); }
    public void upload() { click(button("Upload")); closed(); }
    public void template() { click(button("Download Assets Template")); }
    public void toast(String text) { wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".p-toast-message")).stream().anyMatch(e->e.isDisplayed()&&e.getText().contains(text)))); }
    public Path downloadedWorkbook(Path folder) {
        return wait.until(d->{try(var paths=Files.list(folder)) {var files=paths.filter(p->p.getFileName().toString().endsWith(".xlsx")).toList(); if(files.size()!=1)return null; Path file=files.get(0); return Files.size(file)>0&&!Files.exists(folder.resolve(file.getFileName()+".crdownload"))?file:null;}catch(Exception e){return null;}});
    }
    public Path downloaded(Path folder,String filename) {
        Path file=folder.resolve(filename); wait.until(d-> {try{return Files.isRegularFile(file)&&Files.size(file)>0&&!Files.exists(folder.resolve(filename+".crdownload"));}catch(Exception e){return false;}}); return file;
    }
}
