package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** All reads and changes go through the rendered marker editor. Saving is admin-only here. */
public class RepublicMapMarkersPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String ROOT="app-marker-engine";
    public record Marker(String key,String color) {}
    public RepublicMapMarkersPage(WebDriver driver) { this.driver=driver; wait=new WebDriverWait(driver,Duration.ofSeconds(45)); }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private void settled() { wait.until(ExpectedConditions.refreshed(d->d.findElements(By.cssSelector(".ng-animating")).stream().noneMatch(WebElement::isDisplayed))); }
    private void click(By by) { ready(); settled(); WebElement e=wait.until(ExpectedConditions.elementToBeClickable(by)); ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e); e.click(); }
    private By button(String root,String label) { return By.xpath("//"+root+"//button[normalize-space()='"+label+"']"); }
    private By row(String trackingClass) { return By.xpath("//app-marker-engine//tbody/tr[td[normalize-space()='"+trackingClass+"']]"); }
    public void loaded() { wait.until(d->!d.findElements(By.cssSelector(ROOT+" tbody tr .color-indicator")).isEmpty()); ready(); }
    public List<String> classes() { loaded(); return driver.findElements(By.cssSelector(ROOT+" tbody tr")).stream().map(r->r.findElements(By.cssSelector("td")).get(1).getText().trim()).toList(); }
    public Map<String,Marker> snapshot() { return wait.until(ExpectedConditions.refreshed(d->{ Map<String,Marker> result=new LinkedHashMap<>(); for(String name:classes()) result.put(name,marker(name)); return result; })); }
    public Marker marker(String name) { WebElement r=wait.until(ExpectedConditions.visibilityOfElementLocated(row(name))); return new Marker(r.findElements(By.cssSelector("td")).get(2).getText().trim(),r.findElement(By.cssSelector(".color-indicator")).getCssValue("background-color")); }
    public void awaitMarker(String name,Marker expected) { wait.until(ExpectedConditions.refreshed(d->marker(name).equals(expected))); }
    public void edit(String name) { click(By.xpath("//app-marker-engine//tbody/tr[td[normalize-space()='"+name+"']]/td[2]")); }
    public void check(String name) { click(By.xpath("//app-marker-engine//tbody/tr[td[normalize-space()='"+name+"']]//div[@role='checkbox']")); }
    public void choose(String label,boolean icon) {
        By item=By.cssSelector(ROOT+" .palette-item[data-title='"+label+"']");
        if(driver.findElements(item).stream().noneMatch(WebElement::isDisplayed)) click(By.xpath("//app-marker-engine//a[contains(@class,'p-accordion-header-link')][.//span[normalize-space()='"+(icon?"Icons":"Shapes")+"']]"));
        click(item); wait.until(d->previewLabel().equals(label));
    }
    public String previewLabel() { return driver.findElements(By.cssSelector(ROOT+" .marker-engine-preview-label")).stream().filter(WebElement::isDisplayed).map(WebElement::getText).findFirst().orElse("").trim(); }
    public boolean shapePreview() { return driver.findElements(By.cssSelector(ROOT+" .marker-engine-preview-shape svg")).stream().anyMatch(WebElement::isDisplayed); }
    public boolean iconPreview() { return driver.findElements(By.cssSelector(ROOT+" img.marker-engine-preview-icon")).stream().anyMatch(e->e.isDisplayed()&&"true".equals(e.getDomProperty("complete"))&&Integer.parseInt(e.getDomProperty("naturalWidth"))>0); }
    public void color(int quickIndex) {
        click(By.cssSelector(ROOT+" app-colorpicker button"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".quick-color-selection .color-box")));
        settled(); driver.findElements(By.cssSelector(".quick-color-selection .color-box")).get(quickIndex).click();
        click(By.cssSelector(ROOT+" app-colorpicker button"));
        wait.until(d->d.findElements(By.cssSelector(".quick-color-selection .color-box")).stream().noneMatch(WebElement::isDisplayed));
    }
    public String previewFill() { return driver.findElement(By.cssSelector(ROOT+" .marker-engine-preview-shape svg [fill]")).getAttribute("fill"); }
    public boolean canApply() { return driver.findElement(button(ROOT,"Apply")).isEnabled(); }
    public void clear() { click(button(ROOT,"Clear")); }
    public String customer() { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(ROOT+" .customer-name span"))).getText().trim(); }
    public void customer(String name) {
        WebElement old=driver.findElements(By.cssSelector(ROOT+" tbody tr")).stream().findFirst().orElse(null);
        click(By.cssSelector(ROOT+" .customer-list p-dropdown")); click(By.xpath("//li[@role='option'][normalize-space()='"+name+"']"));
        wait.until(d->customer().equals(name)); if(old!=null) wait.until(ExpectedConditions.stalenessOf(old)); loaded();
    }
    public void applyDialog() {
        if(!java.net.URI.create(driver.getCurrentUrl()).getPath().equals("/admin/settings/map-markers")) throw new IllegalStateException("This helper never saves customer settings");
        click(button(ROOT,"Apply")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-dialog")));
    }
    public List<String> targets() {
        click(By.cssSelector(".p-dialog p-multiselect .p-multiselect-trigger")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
        List<String> selected=driver.findElements(By.cssSelector(".p-multiselect-panel .p-multiselect-item")).stream().filter(e->"true".equals(e.getAttribute("aria-selected"))||Arrays.asList(e.getAttribute("class").split(" ")).contains("p-highlight")||!e.findElements(By.cssSelector(".p-checkbox-box.p-highlight")).isEmpty()).map(e->e.getText().trim()).toList();
        click(By.cssSelector(".p-dialog p-multiselect .p-multiselect-trigger")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel"))); return selected;
    }
    public void ensureOnlyTarget(String name) {
        var selected=targets(); if(selected.isEmpty()) toggleTarget(name);
        else if(!selected.equals(List.of(name))) throw new IllegalStateException("Unexpected Apply targets: "+selected);
    }
    public void toggleTarget(String name) {
        click(By.cssSelector(".p-dialog p-multiselect .p-multiselect-trigger")); click(By.xpath("//li[contains(@class,'p-multiselect-item')][normalize-space()='"+name+"']"));
        click(By.cssSelector(".p-dialog p-multiselect .p-multiselect-trigger")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-multiselect-panel")));
    }
    public boolean canConfirm() { return driver.findElement(By.xpath("//div[contains(@class,'p-dialog-content')]//button[normalize-space()='Apply']")).isEnabled(); }
    public void cancelDialog() { click(By.cssSelector(".p-dialog-header-close")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dialog"))); }
    public void saveExactly(Set<String> ownedCustomers) {
        List<String> actual=targets();
        if(actual.size()!=ownedCustomers.size()||!new HashSet<>(actual).equals(ownedCustomers)||ownedCustomers.stream().anyMatch(s->!s.startsWith("E2E-Republic-Markers-"))) throw new IllegalStateException("Refusing to save outside exact owned customer targets: "+actual);
        click(By.xpath("//div[contains(@class,'p-dialog-content')]//button[normalize-space()='Apply']")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-dialog"))); ready();
    }
}
