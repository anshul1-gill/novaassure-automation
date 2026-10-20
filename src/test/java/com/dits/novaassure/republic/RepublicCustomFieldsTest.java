package com.dits.novaassure.republic;

import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicCustomFieldsTest extends RepublicTestBase {
    private static final String EDITOR="/settings/custom-fields/edit/Assets";
    private static final By LABELS=By.cssSelector(".command-field-row input[placeholder='Enter Field Label']");
    private final String prefix="E2E-Republic-Field-"+UUID.randomUUID().toString().substring(0,8);
    private boolean attemptedCreate;

    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); }
    private By button(String label) { return By.xpath("//button[normalize-space()='"+label+"']"); }
    private void editor() { open(EDITOR,"app-custom-fields-form"); visible(LABELS); }
    private List<WebElement> inputs() { return driver.findElements(LABELS); }
    private List<String> names() { return inputs().stream().map(e->e.getAttribute("value")).toList(); }
    private WebElement named(String name) {
        return inputs().stream().filter(e->name.equals(e.getAttribute("value"))).findFirst()
            .orElseThrow(()->new AssertionError("Run-owned custom field was not found: "+name));
    }
    private void save() {
        assertRepublic(); click(button("Save"));
        wait.until(ExpectedConditions.urlToBe(ORIGIN+"/settings/custom-fields")); ready();
    }
    private void remove(String name) {
        Assert.assertTrue(name.startsWith(prefix),"Cannot remove another run's custom field");
        WebElement row=named(name).findElement(By.xpath("./ancestor::div[contains(@class,'command-field-row')]"));
        row.findElement(By.cssSelector("button")).click();
    }

    @Test(description="Duplicate custom field labels are rejected before saving")
    public void duplicateLabelsValidation() {
        editor();
        List<String> baseline=names();
        click(button("Add Another Field"));
        List<WebElement> labels=inputs(); labels.get(labels.size()-1).sendKeys(prefix);
        click(button("Add Another Field"));
        labels=inputs(); labels.get(labels.size()-1).sendKeys(prefix);
        visible(By.xpath("//p[contains(@class,'error-message')][contains(.,'Duplicate field name')]"));
        Assert.assertFalse(driver.findElement(button("Preview")).isEnabled(),"Invalid duplicate field configuration must not be previewable");
        driver.navigate().refresh(); ready(); visible(LABELS);
        Assert.assertEquals(names(),baseline,"Unsaved custom fields persisted unexpectedly");
    }

    @Test(description="Create, reload, rename and delete only a run-owned asset custom field")
    public void customFieldLifecycle() {
        editor();
        List<String> baseline=names();
        if(baseline.stream().noneMatch(s->s!=null&&!s.isBlank()))
            throw new SkipException("Custom field UI cannot remove its last row; lifecycle needs an existing baseline field for safe UI cleanup");
        click(button("Add Another Field"));
        List<WebElement> labels=inputs(); labels.get(labels.size()-1).sendKeys(prefix);
        attemptedCreate=true; save();
        editor(); named(prefix); Reporter.log("Custom field CREATE and READ verified: "+prefix,true);
        WebElement own=named(prefix); own.clear(); own.sendKeys(prefix+"-updated"); save();
        editor(); named(prefix+"-updated");
        Assert.assertFalse(names().contains(prefix),"Old custom field label remains after rename");
        Reporter.log("Custom field UPDATE verified: "+prefix,true);
        remove(prefix+"-updated"); save();
        editor(); Assert.assertEquals(names(),baseline,"Custom field cleanup must preserve all existing field labels");
        attemptedCreate=false; Reporter.log("Custom field DELETE verified: "+prefix,true);
    }

    @AfterClass(alwaysRun=true) public void cleanup() {
        if(attemptedCreate && driver!=null) {
            editor();
            List<String> owned=names().stream().filter(n->n!=null&&n.startsWith(prefix)).toList();
            for(String name:owned) remove(name);
            if(!owned.isEmpty()) save();
            editor(); Assert.assertTrue(names().stream().noneMatch(n->n.startsWith(prefix)),"Run-owned custom field still needs cleanup");
        }
    }
}
