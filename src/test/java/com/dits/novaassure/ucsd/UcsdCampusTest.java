package com.dits.novaassure.ucsd;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.config.ConfigManager;
import com.dits.novaassure.driverfactory.DriverFactory;
import com.dits.novaassure.pages.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.*;
import org.testng.annotations.*;

/** Separate UCSD/Nova Assure scope; Republic fixtures and operational hardware are never selected. */
public class UcsdCampusTest extends BaseTest {
    private WebDriverWait wait;
    private UcsdContextPage context;
    private UcsdFacilitiesPage facilities;
    private final String prefix="E2E-UCSD-Facility-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> aliases=new LinkedHashSet<>();
    private Path ledger;
    private Set<String> baseline;
    @Override @BeforeClass(alwaysRun=true) public void browserSetUp() {
        prop=ConfigManager.loadProperties(); prop.setProperty("url",UcsdContextPage.ORIGIN+"/login"); prop.setProperty("headless",System.getProperty("headless","true"));
        driverFactory=new DriverFactory(); driver=driverFactory.initDriver(prop); driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60)); wait=new WebDriverWait(driver,Duration.ofSeconds(45));
    }
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        ledger=Path.of("reports","ucsd",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent()); context=new UcsdContextPage(driver,Path.of("reports","ucsd","context",prefix+".txt"));
        context.loginAndEnter(prop.getProperty("email"),prop.getProperty("password")); facilities=new UcsdFacilitiesPage(driver,context,prefix); facilities.list(); baseline=facilities.names(); record("CONTEXT_READY");
    }
    private void record(String text) throws Exception { Files.writeString(ledger,text+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("UCSD "+text,true); }
    private void draft(String name,boolean map) { facilities.add(); if(map) facilities.map(); else facilities.connectToMap(); facilities.set("Title",name); facilities.set("Latitude","1"); facilities.set("Longitude","1"); }
    private void read(String name,double latitude,double longitude) { facilities.list(); facilities.search(name); Assert.assertTrue(facilities.exists(name)); facilities.edit(name); Assert.assertEquals(facilities.value("Title"),name); Assert.assertEquals(Double.parseDouble(facilities.value("Latitude")),latitude,0.000001); Assert.assertEquals(Double.parseDouble(facilities.value("Longitude")),longitude,0.000001); Assert.assertEquals(facilities.mapLabel(),"Street map"); facilities.cancel(); }
    @DataProvider public Object[][] modules() { return new Object[][]{
        {"/settings/campus/markers","campus-marker",List.of("ICON","MARKER NAME","ACTIONS")},
        {"/settings/campus/facility","campus-facilities",List.of("IMAGE","FACILITY","ACTIONS")},
        {"/settings/campus/gateway","campus-gateways",List.of("ICON","FACILITY","BUILDING","FLOOR / AREA","GATEWAY ID","GATEWAY NAME","ACTIONS")},
        {"/settings/campus/devices","campus-add-device",List.of("IMAGE","GATEWAY","DEVICE ID","DEVICE NAME","ACTIONS")}}; }
    @Test(dataProvider="modules",description="UCSD Campus modules must load their real tables without visible service errors; markers must also load usable icons")
    public void campusReadiness(String route,String component,List<String> expected) {
        context.open(route,component); Assert.assertTrue(driver.findElements(By.cssSelector(".p-toast-message-error")).stream().noneMatch(WebElement::isDisplayed),"Campus service error on "+route);
        var headers=wait.until(ExpectedConditions.refreshed(d->{var h=d.findElements(By.cssSelector(component+" thead th")).stream().map(e->e.getText().trim().toUpperCase(Locale.ROOT)).toList();return h.isEmpty()?null:h;})); Assert.assertEquals(headers,expected);
        if(component.equals("campus-marker")) Assert.assertTrue(driver.findElements(By.cssSelector("campus-marker .shape-grid img")).stream().anyMatch(i->Integer.parseInt(i.getDomProperty("naturalWidth"))>0),"Marker palette must load an image");
    }
    @DataProvider public Object[][] requiredFields() { return new Object[][]{{"Title"},{"Latitude"},{"Longitude"}}; }
    @Test(dataProvider="requiredFields",description="Required facility fields block an otherwise completed map form; no valid save")
    public void requiredFacilityField(String field) { facilities.list(); draft(prefix+"-validation",true); facilities.set(field,""); Assert.assertFalse(facilities.valid()); facilities.invalidSubmit(field); facilities.cancel(); }
    @Test(description="Map selection is required before a facility using coordinates can be saved")
    public void requiredFacilityMap() { facilities.list(); draft(prefix+"-validation-map",false); Assert.assertFalse(facilities.valid()); facilities.invalidSubmit("Maps"); facilities.cancel(); }
    @Test(description="Cancelling a completed facility draft creates no record and reopening starts with an empty title")
    public void cancelFacilityCreate() { String name=prefix+"-unsaved"; facilities.list(); draft(name,true); Assert.assertTrue(facilities.valid()); facilities.cancel(); facilities.add(); Assert.assertEquals(facilities.value("Title"),""); facilities.cancel(); facilities.list(); facilities.search(name); Assert.assertFalse(facilities.exists(name)); }
    @Test(priority=10,description="Own map-based UCSD facility CRUD: full reload, persisted coordinates/map type, edit/delete cancellation and deletion; no assigned hardware")
    public void facilityLifecycle() throws Exception {
        String original=prefix,updated=prefix+"-updated"; facilities.list(); facilities.search(original); Assert.assertFalse(facilities.exists(original)); facilities.search(""); draft(original,true); Assert.assertTrue(facilities.valid()); aliases.add(original); record("CREATE_INTENT "+original); facilities.save("Add Facility"); record("CREATED "+original); read(original,1,1); record("READ_AFTER_RELOAD "+original);
        facilities.edit(original); facilities.set("Title",prefix+"-cancelled"); facilities.set("Latitude","9"); facilities.cancel(); read(original,1,1); record("EDIT_CANCEL_PRESERVED "+original);
        facilities.edit(original); facilities.set("Title",updated); facilities.set("Latitude","1.25"); facilities.set("Longitude","1.5"); aliases.add(updated); record("UPDATE_INTENT "+updated); facilities.save("Update Facility"); read(updated,1.25,1.5); record("UPDATED_AFTER_RELOAD "+updated);
        facilities.requestDelete(updated); facilities.cancelDelete(); facilities.list(); facilities.search(updated); Assert.assertTrue(facilities.exists(updated)); record("DELETE_CANCEL_PRESERVED "+updated); delete(updated); facilities.list(); Assert.assertTrue(facilities.names().containsAll(baseline),"Existing visible facility names must remain present");
    }
    private void delete(String name) throws Exception { context.assertUcsd(); Assert.assertTrue(aliases.contains(name)); facilities.requestDelete(name); facilities.confirmDelete(name); facilities.list(); facilities.search(name); Assert.assertFalse(facilities.exists(name)); record("DELETED_AND_VERIFIED "+name); }
    @AfterMethod(alwaysRun=true) public void failureEvidence(ITestResult result) throws Exception {
        if(!result.isSuccess()&&driver!=null) { Path folder=Path.of("reports","ucsd","failures"); Files.createDirectories(folder); Path file=folder.resolve(result.getMethod().getMethodName()+"-"+System.nanoTime()+".png"); Files.copy(((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE).toPath(),file); Reporter.log("UCSD failure screenshot: "+file.toAbsolutePath()); }
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        try {
            try { if(facilities!=null) for(String name:aliases) { facilities.list(); facilities.search(name); if(facilities.exists(name)) delete(name); } }
            finally { if(context!=null) context.restore(); }
        } finally { if(driver!=null) { driver.quit(); driver=null; } }
    }
}
