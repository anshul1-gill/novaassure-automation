package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicSavedReportsTest extends RepublicTestBase {
    private RepublicSavedReportsPage reports;
    private RepublicAssetsPage assets;
    private String prefix,assetName;
    private String assetPath;
    private boolean assetIntent;
    private Path ledger;
    private record Fixture(boolean admin,boolean custom,String path,Set<String> names) {}
    private final List<Fixture> fixtures=new ArrayList<>();
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); reports=new RepublicSavedReportsPage(driver); assets=new RepublicAssetsPage(driver);
        String prior=System.getProperty("republic.cleanupReportRun","");
        if(!prior.isBlank()) recover(prior);
        configureRun(UUID.randomUUID().toString().substring(0,8)); Files.createDirectories(ledger.getParent());
        open("/reports","app-report-category-list"); reports.awaitCatalogue();
        Assert.assertTrue(reports.categoryExists("Asset Reports"),"Asset Reports must be offered by the Republic catalogue");
        Assert.assertTrue(reports.categoryExists("Custom Reports"),"Custom Reports must be offered by the Republic catalogue");
        open("/assets/add","app-asset-add"); assetIntent=true; record("ASSET_CREATE_INTENT "+assetName);
        assetPath=assets.create(assetName,"Vehicle"); record("ASSET_CREATED "+assetPath);
    }
    private void configureRun(String id) {
        Assert.assertTrue(id.matches("[0-9a-f]{8}")); prefix="E2E-Republic-Report-"+id; assetName=prefix+"-asset";
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); fixtures.clear(); assetIntent=false; assetPath=null;
    }
    private void recover(String id) throws Exception {
        configureRun(id); Assert.assertTrue(Files.isRegularFile(ledger),"Recovery requires the suite's recorded fixture ledger");
        var lines=Files.readAllLines(ledger); Assert.assertTrue(lines.contains("ASSET_CREATE_INTENT "+assetName)); assetIntent=true;
        for(String line:lines) {
            if(line.startsWith("ASSET_CREATED ")) { assetPath=line.substring("ASSET_CREATED ".length()); Assert.assertTrue(assetPath.matches("/assets/detail/[0-9]+")); }
            if(line.startsWith("CREATE_INTENT ")) {
                String[] parts=line.split(" "); String name=parts[1],path=parts[2];
                Assert.assertTrue(name.matches(prefix+"-(customer|admin)-(asset|custom)(-detail)?")); Assert.assertTrue(path.matches("(/admin)?/reports/detail/[0-9]+"));
                Set<String> aliases=new LinkedHashSet<>(); aliases.add(name); aliases.add(name+"-updated"); fixtures.add(new Fixture(path.startsWith("/admin/"),name.endsWith("-custom"),path,aliases));
            }
        }
        record("RECOVERY_STARTED "+prefix); cleanup(); record("RECOVERY_COMPLETED "+prefix);
    }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Saved report "+step,true); }
    private void panel(boolean admin) {
        if(URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/")!=admin) {
            wait.until(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed)); switchPanel(admin);
        }
    }
    private String start(boolean admin,boolean custom) {
        panel(admin); open((admin?"/admin":"")+"/reports","app-report-category-list");
        return reports.startCategory(custom?"Custom Reports":"Asset Reports");
    }
    private void list(Fixture f) { panel(f.admin()); open(f.path(),"app-parent-report-view"); reports.awaitList(); }
    private void configure(boolean custom) { reports.configure(custom,assetName); Assert.assertEquals(reports.selectedAssets(custom),assetName); Assert.assertTrue(reports.canNext()); }
    private void finalStep() { reports.preview(); reports.finalizeStep(); Assert.assertFalse(reports.automated()); }
    @DataProvider public Object[][] modes() { return new Object[][]{{false,false},{false,true},{true,false},{true,true}}; }
    @Test(dataProvider="modes",description="Nonautomated Asset/Custom report CRUD and persistence, in both customer and admin panels")
    public void reportLifecycle(boolean admin,boolean custom) throws Exception {
        lifecycle(admin,custom,false);
    }
    private void lifecycle(boolean admin,boolean custom,boolean detailDelete) throws Exception {
        String path=start(admin,custom),name=prefix+(admin?"-admin":"-customer")+(custom?"-custom":"-asset")+(detailDelete?"-detail":"");
        Fixture f=new Fixture(admin,custom,path,new LinkedHashSet<>()); fixtures.add(f); f.names().add(name);
        configure(custom); finalStep(); reports.reportName(name); reports.description("E2E report for one own standalone asset");
        assertRepublic(); record("CREATE_INTENT "+name+" "+path); reports.save(false); record("CREATED "+name);
        driver.navigate().refresh(); ready(); reports.awaitList(); reports.search(name); Assert.assertTrue(reports.hasRow(name)); Assert.assertTrue(reports.rowText(name).contains("Table"));
        reports.edit(name); Assert.assertEquals(reports.selectedAssets(custom),assetName); finalStep();
        Assert.assertEquals(reports.reportName(),name); Assert.assertEquals(reports.description(),"E2E report for one own standalone asset"); Assert.assertFalse(reports.automated()); record("READ_AFTER_RELOAD "+name);
        reports.reportName(name+"-cancelled"); reports.cancelFinal(); driver.navigate().refresh(); ready(); reports.awaitList(); reports.search(name); Assert.assertTrue(reports.hasRow(name)); record("EDIT_CANCEL_PRESERVED "+name);
        reports.edit(name); Assert.assertEquals(reports.selectedAssets(custom),assetName); finalStep(); String renamed=name+"-updated"; f.names().add(renamed);
        reports.reportName(renamed); reports.description("E2E updated report definition"); Assert.assertFalse(reports.automated()); record("UPDATE_INTENT "+renamed); reports.save(true);
        driver.navigate().refresh(); ready(); reports.awaitList(); reports.search(name); Assert.assertFalse(reports.hasRow(name));
        reports.edit(renamed); Assert.assertEquals(reports.selectedAssets(custom),assetName); finalStep(); Assert.assertEquals(reports.reportName(),renamed); Assert.assertEquals(reports.description(),"E2E updated report definition"); Assert.assertFalse(reports.automated()); reports.cancelFinal(); record("UPDATED_AFTER_RELOAD "+renamed);
        reports.view(renamed); reports.closePreview(); record("SAVED_PREVIEW_READ "+renamed);
        if(detailDelete) {
            own(f,renamed); reports.requestDelete(renamed); reports.cancelDelete(); list(f); reports.search(renamed); Assert.assertTrue(reports.hasRow(renamed));
            reports.requestDelete(renamed); reports.confirmDelete(); driver.navigate().refresh(); ready(); reports.awaitList(); reports.search(renamed); Assert.assertFalse(reports.hasRow(renamed)); record("DETAIL_DELETED_AND_VERIFIED "+renamed);
        } else {
            own(f,renamed); catalogueDelete(f,renamed); reports.cancelDelete(); list(f); reports.search(renamed); Assert.assertTrue(reports.hasRow(renamed)); record("DELETE_CANCEL_PRESERVED "+renamed); delete(f,renamed);
        }
    }
    private void own(Fixture f,String name) { assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),f.path()); Assert.assertTrue(f.names().contains(name)&&name.startsWith(prefix)); reports.search(name); Assert.assertTrue(reports.hasRow(name)); }
    private void catalogueDelete(Fixture f,String name) { panel(f.admin()); open((f.admin()?"/admin":"")+"/reports","app-report-category-list"); reports.catalogueDelete(f.custom()?"Custom Reports":"Asset Reports",name); }
    private void delete(Fixture f,String name) throws Exception { own(f,name); catalogueDelete(f,name); reports.confirmDelete(); list(f); reports.search(name); Assert.assertFalse(reports.hasRow(name)); record("DELETED_AND_VERIFIED "+name+" "+f.path()); }
    @Test(description="Regression: report detail Delete must open confirmation and delete the selected record")
    public void detailDeleteShowsConfirmation() throws Exception {
        lifecycle(false,false,true);
    }
    @DataProvider public Object[][] panels() { return new Object[][]{{false},{true}}; }
    @Test(dataProvider="panels",description="Standard report configuration requires a metric and selected items")
    public void requiredConfiguration(boolean admin) { start(admin,false); Assert.assertFalse(reports.canNext()); reports.cancelConfiguration(); }
    @Test(description="A report cannot be finalized without a name")
    public void requiredReportName() { start(false,true); configure(true); finalStep(); Assert.assertEquals(reports.reportName(),""); Assert.assertFalse(reports.canSave(false)); reports.cancelFinal(); }
    @Test(description="Cancelling the first wizard step leaves no report")
    public void cancelConfiguration() { start(false,true); reports.cancelConfiguration(); Assert.assertTrue(driver.findElements(By.cssSelector(".steps-section")).isEmpty()); }
    @Test(description="Unsaved automated-report setup requires schedule time and recipients")
    public void automationRequiresScheduleAndRecipients() {
        start(false,true); configure(true); finalStep(); reports.reportName(prefix+"-unsaved-automation"); reports.automation(true);
        Assert.assertTrue(reports.automated()); Assert.assertFalse(reports.canSave(false));
        visible(By.xpath("//app-dynamic-dropdown[.//label[contains(.,'Scheduling Period')]]"));
        reports.automation(false); Assert.assertFalse(reports.automated()); reports.cancelFinal();
    }
    private void awaitAssetSearch() {
        wait.until(d->!d.findElements(By.cssSelector("app-assets .p-datatable-thead th")).isEmpty()); assets.search(assetName);
        wait.until(ExpectedConditions.refreshed(d->{
            if(d.findElements(By.cssSelector("app-assets .no-data-text")).stream().anyMatch(WebElement::isDisplayed)) return true;
            var rows=d.findElements(By.cssSelector("app-assets .p-datatable-tbody > tr")); return !rows.isEmpty()&&rows.stream().allMatch(row->row.getText().contains(assetName));
        }));
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||reports==null) return;
        for(Fixture f:fixtures) for(String name:f.names()) { list(f); reports.search(name); if(reports.hasRow(name)) delete(f,name); }
        if(assetIntent) {
            panel(false);
            if(assetPath==null) {
                open("/assets","app-assets"); awaitAssetSearch(); if(!assets.containsRow(assetName)) return;
                click(By.xpath("//app-assets//td[normalize-space()='"+assetName+"']")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/assets/detail/[0-9]+")); assetPath=URI.create(driver.getCurrentUrl()).getPath();
            } else driver.get(ORIGIN+assetPath);
            ready(); Assert.assertEquals(assets.name(),assetName); assertRepublic(); assets.delete();
            open("/assets","app-assets"); awaitAssetSearch(); Assert.assertFalse(assets.containsRow(assetName)); record("ASSET_DELETED_AND_VERIFIED "+assetName+" "+assetPath);
        }
    }
}
