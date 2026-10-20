package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicSavedViewsTest extends RepublicTestBase {
    private RepublicSavedViewsPage views;
    private RepublicAssetsPage assets;
    private String prefix;
    private String assetName;
    private Path ledger;
    private final Map<String,Boolean> owned=new LinkedHashMap<>();
    private String assetPath;
    private boolean assetIntent;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); views=new RepublicSavedViewsPage(driver); assets=new RepublicAssetsPage(driver);
        String prior=System.getProperty("republic.cleanupViewRun", "");
        if(!prior.isBlank()) recover(prior);
        configureRun(UUID.randomUUID().toString().substring(0,8));
        Files.createDirectories(ledger.getParent()); open("/assets/add","app-asset-add");
        assetIntent=true; record("ASSET_CREATE_INTENT "+assetName); assetPath=assets.create(assetName,"Vehicle"); record("ASSET_CREATED "+assetPath);
    }
    private void configureRun(String id) {
        Assert.assertTrue(id.matches("[0-9a-f]{8}")); prefix="E2E-Republic-View-"+id; assetName=prefix+"-asset";
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); owned.clear(); assetPath=null; assetIntent=false;
    }
    private void recover(String id) throws Exception {
        configureRun(id); Assert.assertTrue(Files.isRegularFile(ledger),"Recovery requires the matching own fixture ledger");
        var lines=Files.readAllLines(ledger); Assert.assertTrue(lines.contains("ASSET_CREATE_INTENT "+assetName)); assetIntent=true;
        for(String line:lines) {
            if(line.startsWith("ASSET_CREATED ")) { assetPath=line.substring("ASSET_CREATED ".length()); Assert.assertTrue(assetPath.matches("/assets/detail/[0-9]+")); }
            if(line.startsWith("CREATE_INTENT ")) {
                String[] parts=line.split(" "); String name=parts[1]; Assert.assertTrue(name.matches(prefix+"-(customer|admin|rename)"));
                Assert.assertTrue(parts[2].matches("true|false")); boolean admin=Boolean.parseBoolean(parts[2]); owned.put(name,admin); owned.put(name+"-updated",admin);
            }
        }
        record("RECOVERY_STARTED "+prefix); cleanup(); record("RECOVERY_COMPLETED "+prefix);
    }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Saved view "+step,true); }
    private void panel(boolean admin) {
        if(URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/")!=admin) {
            wait.until(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed)); switchPanel(admin);
        }
    }
    private void list(boolean admin) { panel(admin); open((admin?"/admin":"")+"/assets","app-assets"); views.open(); }
    private void unchanged(Set<String> baseline) { Assert.assertEquals(views.activeNames(),baseline,"Persisted active view must remain unchanged"); }
    private void create(String name,boolean admin) throws Exception {
        views.configureAsset(assetName); views.startSave(); views.name(name); owned.put(name,admin); assertRepublic(); record("CREATE_INTENT "+name+" "+admin); views.save(false);
        record("CREATED "+name);
    }
    private void assertSummary(String name) { views.edit(name); Assert.assertEquals(views.name(),name); Assert.assertTrue(views.summary().contains(assetName),"Saved criteria must still select the own asset"); }
    @DataProvider public Object[][] panels() { return new Object[][]{{false},{true}}; }
    @Test(dataProvider="panels",description="Inactive Assets saved-view CRUD in customer/admin without changing the shared active view")
    public void savedViewLifecycle(boolean admin) throws Exception {
        list(admin); Set<String> baseline=views.activeNames(); String name=prefix+(admin?"-admin":"-customer"),renamed=name+"-updated";
        create(name,admin); list(admin); unchanged(baseline); Assert.assertTrue(views.exists(name)); assertSummary(name); record("READ_AFTER_RELOAD "+name);
        views.name(name+"-cancelled"); views.closeModal(); list(admin); Assert.assertTrue(views.exists(name)); Assert.assertFalse(views.exists(name+"-cancelled")); record("EDIT_CANCEL_PRESERVED "+name);
        views.configureAsset(assetName); views.edit(name); views.name(renamed); owned.put(renamed,admin); record("UPDATE_INTENT "+renamed); views.save(true);
        list(admin); unchanged(baseline); Assert.assertFalse(views.exists(name)); assertSummary(renamed); record("UPDATED_CRITERIA_AFTER_RELOAD "+renamed);
        views.requestDelete(renamed); views.cancelDelete(); views.closeModal(); list(admin); Assert.assertTrue(views.exists(renamed)); record("DELETE_CANCEL_PRESERVED "+renamed);
        delete(renamed,admin); list(admin); unchanged(baseline);
    }
    @Test(description="Regression: renaming an inactive saved view after reload preserves its existing criteria")
    public void renamePreservesSavedCriteria() throws Exception {
        list(false); Set<String> baseline=views.activeNames(); String name=prefix+"-rename",renamed=name+"-updated";
        create(name,false); list(false); unchanged(baseline); assertSummary(name);
        views.name(renamed); owned.put(renamed,false); record("UPDATE_INTENT "+renamed); views.save(true);
        list(false); unchanged(baseline); Assert.assertFalse(views.exists(name)); assertSummary(renamed); views.closeModal(); record("RENAME_CRITERIA_PRESERVED "+renamed);
        delete(renamed,false);
    }
    @Test(dataProvider="panels",description="Saved-view name is required before save")
    public void requiredName(boolean admin) { list(admin); views.configureAsset(assetName); views.startSave(); Assert.assertEquals(views.name(),""); Assert.assertFalse(views.canSave(false)); views.closeModal(); }
    @Test(dataProvider="panels",description="Closing Save View does not create a definition")
    public void cancelSave(boolean admin) { list(admin); String name=prefix+(admin?"-admin":"-customer")+"-unsaved"; views.configureAsset(assetName); views.startSave(); views.name(name); Assert.assertTrue(views.canSave(false)); views.closeModal(); list(admin); Assert.assertFalse(views.exists(name)); }
    private void delete(String name,boolean admin) throws Exception {
        Assert.assertTrue(owned.containsKey(name)&&name.startsWith(prefix)); assertRepublic(); views.edit(name); views.requestDelete(name); views.confirmDelete(); list(admin); Assert.assertFalse(views.exists(name)); record("DELETED_AND_VERIFIED "+name);
    }
    private void assetSearch() {
        wait.until(d->!d.findElements(By.cssSelector("app-assets .p-datatable-thead th")).isEmpty()); assets.search(assetName);
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-assets .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-assets .p-datatable-tbody > tr")); return !rows.isEmpty()&&rows.stream().allMatch(r->r.getText().contains(assetName));
        }));
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||views==null) return;
        for(var f:owned.entrySet()) { list(f.getValue()); if(views.exists(f.getKey())) delete(f.getKey(),f.getValue()); }
        if(assetIntent) {
            panel(false);
            if(assetPath==null) {
                open("/assets","app-assets"); assetSearch(); if(!assets.containsRow(assetName)) return;
                click(By.xpath("//app-assets//td[normalize-space()='"+assetName+"']")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/assets/detail/[0-9]+")); assetPath=URI.create(driver.getCurrentUrl()).getPath();
            } else driver.get(ORIGIN+assetPath);
            ready(); Assert.assertEquals(assets.name(),assetName); assertRepublic(); assets.delete(); open("/assets","app-assets"); assetSearch(); Assert.assertFalse(assets.containsRow(assetName)); record("ASSET_DELETED_AND_VERIFIED "+assetName+" "+assetPath);
        }
    }
}
