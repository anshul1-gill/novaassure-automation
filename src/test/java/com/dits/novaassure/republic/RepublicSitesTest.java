package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicSitesTest extends RepublicTestBase {
    private RepublicSitesPage sites;
    private RepublicGeofencesPage fences;
    private final String runId=UUID.randomUUID().toString().substring(0,8);
    private final String prefix="E2E-Site-"+runId;
    private final String fenceName="E2E-Republic-SiteFence-"+runId;
    private final Set<String> siteNames=new LinkedHashSet<>();
    private boolean fenceIntent;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); sites=new RepublicSitesPage(driver); fences=new RepublicGeofencesPage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void list() { open("/site-view","app-site-view-list"); }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Site "+step,true); }
    @Test(description="A blank site cannot be saved; cancelling creates no record")
    public void requiredFieldsAndCancel() {
        list(); sites.add(); Assert.assertFalse(sites.canSave(false)); sites.cancel(); Assert.assertTrue(driver.findElements(By.cssSelector("app-site-view-site-form")).isEmpty());
    }
    @DataProvider public Object[][] coordinates() { return new Object[][]{{"sf-lat","abc"},{"sf-lat","91"},{"sf-lng","abc"},{"sf-lng","181"}}; }
    @Test(dataProvider="coordinates",description="Site coordinates validate numeric values and geographic bounds without submitting")
    public void invalidCoordinates(String field,String value) {
        list(); sites.add(); sites.coordinates(); sites.latitude("0"); sites.longitude("0");
        if(field.equals("sf-lat")) sites.latitude(value); else sites.longitude(value);
        Assert.assertFalse(sites.coordinateError(field).isBlank()); sites.cancel();
    }
    @Test(description="Site CRUD with an own home geofence, without compactors, bins or kiosk tokens")
    public void siteLifecycle() throws Exception {
        open("/settings/geofence/add","app-add-geofence"); fences.quickCoordinates(); fences.prepare(fenceName); fences.setLatitude("1"); fences.setLongitude("1");
        fenceIntent=true; record("GEOFENCE_CREATE_INTENT "+fenceName); fences.create();
        open("/settings/geofence","app-geofence-list"); record("GEOFENCE_CREATED "+fences.view(fenceName));
        list(); sites.add(); sites.prepare(prefix,fenceName); siteNames.add(prefix); assertRepublic(); record("CREATE_INTENT "+prefix); sites.save(false);
        driver.navigate().refresh(); ready(); Assert.assertTrue(sites.hasRow(prefix)); String path=sites.view(prefix); record("CREATED "+prefix+" "+path);
        driver.navigate().refresh(); ready(); visible(By.cssSelector("app-site-view-details"));
        visible(By.cssSelector("app-site-view-details #sec-compactors")); visible(By.cssSelector("app-site-view-details #sec-unpaired"));
        record("DETAIL_RELOADED "+path);
        list(); sites.edit(prefix); Assert.assertEquals(sites.homeFence(),fenceName); Assert.assertEquals(sites.description(),"E2E standalone site"); unassigned();
        sites.name(prefix+"-cancel"); sites.cancel(); driver.navigate().refresh(); ready(); Assert.assertTrue(sites.hasRow(prefix)); record("EDIT_CANCEL_PRESERVED "+prefix);
        sites.edit(prefix); String renamed=prefix+"-updated"; siteNames.add(renamed); sites.name(renamed); sites.description("E2E updated standalone site"); sites.save(true);
        driver.navigate().refresh(); ready(); Assert.assertFalse(sites.hasRow(prefix)); Assert.assertTrue(sites.hasRow(renamed)); sites.edit(renamed);
        Assert.assertEquals(sites.name(),renamed); Assert.assertEquals(sites.description(),"E2E updated standalone site"); Assert.assertEquals(sites.homeFence(),fenceName); unassigned(); sites.cancel();
        Assert.assertEquals(sites.view(renamed),path); record("UPDATED_AFTER_RELOAD "+renamed+" "+path);
        list(); sites.requestDelete(renamed); sites.cancelDelete(); driver.navigate().refresh(); ready(); Assert.assertTrue(sites.hasRow(renamed)); record("DELETE_CANCEL_PRESERVED "+renamed);
        deleteSite(renamed);
    }
    private void deleteSite(String name) throws Exception {
        assertRepublic(); Assert.assertTrue(siteNames.contains(name)&&name.startsWith(prefix)); sites.requestDelete(name); sites.confirmDelete(); driver.navigate().refresh(); ready();
        Assert.assertFalse(sites.hasRow(name)); record("DELETED_AND_VERIFIED "+name);
    }
    private void unassigned() { Assert.assertEquals(sites.assetSelection("Compactors"),"Select compactors"); Assert.assertEquals(sites.assetSelection("Bins"),"Select bins"); }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||sites==null) return;
        for(String name:siteNames) { list(); if(sites.hasRow(name)) deleteSite(name); }
        if(fenceIntent) {
            open("/settings/geofence","app-geofence-list"); fences.search(fenceName);
            if(fences.hasRow(fenceName)) {
                fences.view(fenceName); ready(); Assert.assertEquals(fences.name(),fenceName); assertRepublic();
                fences.requestDelete(); fences.confirmDelete(); driver.navigate().refresh(); ready(); fences.search(fenceName);
                Assert.assertFalse(fences.hasRow(fenceName)); record("GEOFENCE_DELETED_AND_VERIFIED "+fenceName);
            }
        }
    }
}
