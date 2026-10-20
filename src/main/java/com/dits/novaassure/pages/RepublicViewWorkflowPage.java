package com.dits.novaassure.pages;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;

/** Active view actions are gated by a verified disposable customer. */
public class RepublicViewWorkflowPage {
    private final WebDriver driver;private final WebDriverWait wait;private final RepublicCustomerContextPage context;private final RepublicSavedViewsPage views;private final String prefix;
    public RepublicViewWorkflowPage(WebDriver d,RepublicCustomerContextPage c,String p){driver=d;context=c;prefix=p;wait=new WebDriverWait(d,Duration.ofSeconds(45));views=new RepublicSavedViewsPage(d);}
    public RepublicSavedViewsPage definitions(){return views;}
    private boolean selected(WebElement e){return "true".equals(e.getDomAttribute("aria-selected"))||Arrays.asList(e.getDomAttribute("class").split(" ")).contains("p-highlight")||!e.findElements(By.cssSelector(".p-checkbox-box.p-highlight")).isEmpty();}
    private void click(By by){wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed)));WebElement e=wait.until(ExpectedConditions.elementToBeClickable(by));((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e);e.click();}
    public void configureAsset(String name){
        context.assertFixture();Assert.assertTrue(name.startsWith(prefix+"-asset-"));views.open();
        String field="//div[contains(@class,'filter-assets-container')]//div[contains(@class,'filter-item')][.//label[normalize-space()='Asset Name']]";
        if(!driver.findElement(By.xpath(field+"//input[@type='checkbox']")).isSelected())click(By.xpath(field+"//div[contains(@class,'p-checkbox-box')]"));
        click(By.xpath(field+"//div[contains(@class,'p-multiselect-trigger')]"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed)));
        WebElement input=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel input.p-multiselect-filter")));input.sendKeys(name);
        By option=By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+name+"']");
        WebElement item=wait.until(ExpectedConditions.visibilityOfElementLocated(option));
        if(!selected(item))wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+name+"']//div[contains(@class,'p-checkbox-box')]"))).click();
        wait.until(ExpectedConditions.refreshed(d->selected(d.findElement(option))));
        driver.findElement(By.cssSelector(".p-multiselect-panel .p-multiselect-close")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        wait.until(ExpectedConditions.refreshed(d->d.findElement(By.xpath(field+"//*[contains(@class,'p-multiselect-label')]")).getText().contains(name)));
    }
    public void choose(String name){context.assertFixture();Assert.assertTrue(name.equals("Default")||name.startsWith(prefix+"-"));views.savedViews();click(By.xpath("//div[contains(@class,'filter-assets-container')]//div[contains(concat(' ',normalize-space(@class),' '),' view-item ')][.//div[contains(@class,'view-info')]/span[normalize-space()='"+name+"']]//div[contains(@class,'view-info')]"));wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));}
    public void localApply(){context.assertFixture();wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(@class,'filter-assets-container')]//button[normalize-space()='Apply']"))).click();wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));}
    public void active(String name){Assert.assertEquals(views.activeNames(),Set.of(name));}
    public void rows(Set<String> expected){
        wait.until(ExpectedConditions.refreshed(d->{
            var headers=d.findElements(By.cssSelector("app-assets thead th"));int index=-1;for(int i=0;i<headers.size();i++)if(headers.get(i).getText().trim().equalsIgnoreCase("Asset Name")){index=i;break;}if(index<0)return false;
            Set<String> actual=new HashSet<>();for(WebElement row:d.findElements(By.cssSelector("app-assets tbody > tr"))){var cells=row.findElements(By.cssSelector("td"));if(cells.size()>index&&cells.size()>1)actual.add(cells.get(index).getText().trim());}return actual.equals(expected);
        }));
    }
}
