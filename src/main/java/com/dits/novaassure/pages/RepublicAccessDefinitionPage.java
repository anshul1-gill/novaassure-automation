package com.dits.novaassure.pages;

import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

/** Creates unassigned role/profile definitions only; never assigns them to an account or customer. */
public class RepublicAccessDefinitionPage {
    public enum Kind {
        CUSTOMER_ROLE("/settings/roles",false), ADMIN_ROLE("/admin/roles",true),
        CUSTOMER_PROFILE("/admin/settings/customer/profile",true);
        public final String route; public final boolean admin;
        Kind(String route,boolean admin) { this.route=route; this.admin=admin; }
    }
    private final WebDriver driver;
    private final WebDriverWait wait;
    public final Kind kind;
    public RepublicAccessDefinitionPage(WebDriver driver,Kind kind) {
        this.driver=driver; this.kind=kind; wait=new WebDriverWait(driver,Duration.ofSeconds(45));
    }
    private void ready() { wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay"))); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void click(By by) { ready(); wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    private String label() { return kind==Kind.CUSTOMER_PROFILE?"Customer Profile":"Role"; }
    private By input() { return By.cssSelector(kind==Kind.CUSTOMER_PROFILE?"input#profileName":"input[placeholder='Enter Role Name']"); }
    private By detailName() { return By.cssSelector(kind==Kind.CUSTOMER_PROFILE?"span#profileName":"span#roleName"); }
    public void setName(String name) { WebElement el=wait.until(ExpectedConditions.visibilityOfElementLocated(input())); el.clear(); el.sendKeys(name); }
    public String name() { return wait.until(ExpectedConditions.visibilityOfElementLocated(detailName())).getText().trim(); }
    public boolean canCreate() { return driver.findElement(button("Add "+label())).isEnabled(); }
    public String selectNextReadPermission() {
        ready();
        int count=driver.findElements(By.cssSelector(".permission-category")).size();
        for(int i=0;i<count;i++) {
            driver.findElements(By.cssSelector(".permission-category")).get(i).click();
            for(WebElement row:driver.findElements(By.cssSelector(".permission-row"))) {
                String name=row.findElement(By.cssSelector("span")).getText().trim();
                String lower=name.toLowerCase(Locale.ROOT);
                if((lower.contains("view")||lower.contains("list")||lower.contains("read"))
                    && !row.findElement(By.cssSelector("input[type=checkbox]")).isSelected()) {
                    String category=driver.findElement(By.cssSelector(".permission-panel__header strong")).getText().trim();
                    row.findElement(By.cssSelector(".p-checkbox-box")).click(); return category+"::"+name;
                }
            }
        }
        throw new IllegalStateException("No unselected read/view/list permission is available in this definition");
    }
    public String create() {
        click(button("Add "+label()));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(kind.route+"/detail/[0-9]+"));
        return URI.create(driver.getCurrentUrl()).getPath();
    }
    public void edit(String expectedName) {
        click(button("Edit")); wait.until(ExpectedConditions.visibilityOfElementLocated(input()));
        wait.until(ExpectedConditions.attributeToBe(input(),"value",expectedName)); ready();
    }
    public void update() {
        click(button("Update "+label()));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(kind.route+"/detail/[0-9]+")); ready();
    }
    public List<String> selectedLabels() {
        List<String> labels=new ArrayList<>();
        for(WebElement module:driver.findElements(By.cssSelector(".modules-list > .module-item"))) {
            String category=module.findElement(By.cssSelector(".module-header strong")).getText().trim();
            for(WebElement item:module.findElements(By.cssSelector(".submodule-item"))) labels.add(category+"::"+item.getText().trim());
        }
        return labels;
    }
    public void requestDelete() { click(button("Delete")); wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void cancelDelete() { click(By.cssSelector(".p-confirm-dialog-reject")); wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".p-confirm-dialog"))); }
    public void confirmDelete() {
        click(By.cssSelector(".p-confirm-dialog-accept"));
        wait.until(ExpectedConditions.urlToBe("https://app.dev.novaassure.com"+kind.route)); ready();
    }
    public boolean hasRow(String name) { return !driver.findElements(By.xpath("//td[normalize-space()='"+name+"']")).isEmpty(); }
}
