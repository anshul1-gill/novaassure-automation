package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicAlertDefinitionsTest extends RepublicTestBase {
    private RepublicAlertDefinitionsPage alerts;
    private RepublicGeofencesPage fences;
    private final String prefix="E2E-Republic-Alert-"+UUID.randomUUID().toString().substring(0,8),fenceName=prefix+"-fence";
    private final Set<String> names=new LinkedHashSet<>();
    private boolean fenceIntent;
    private String fencePath,ownedName,ownedPath;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); alerts=new RepublicAlertDefinitionsPage(driver); fences=new RepublicGeofencesPage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void list() { open("/settings/alerts/manage","app-alerts"); }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Alert definition "+step,true); }
    private void fence() throws Exception {
        if(fencePath!=null) return;
        open("/settings/geofence/add","app-add-geofence"); fences.quickCoordinates(); fences.prepare(fenceName); fences.setLatitude("1"); fences.setLongitude("1");
        fenceIntent=true; record("FENCE_CREATE_INTENT "+fenceName); fences.create(); open("/settings/geofence","app-geofence-list"); fencePath=fences.view(fenceName); record("FENCE_CREATED "+fencePath);
    }
    @Test(description="Inactive geofence alert CRUD without recipients, asset assignments or notification actions")
    public void alertLifecycle() throws Exception {
        fence(); list(); alerts.add(); ownedName=prefix; names.add(ownedName); alerts.prepare(ownedName,fenceName); alerts.next(); alerts.schedule("20","0");
        assertRepublic(); record("CORE_CREATE_INTENT "+ownedName); alerts.next(); alerts.awaitAssignments(); ownedPath=alerts.finish(false); record("CREATED "+ownedPath);
        driver.navigate().refresh(); ready(); own(); Assert.assertEquals(alerts.value("Repeat Interval"),"20 seconds"); record("READ_AFTER_RELOAD");
        alerts.edit(ownedName); alerts.name(prefix+"-cancel"); alerts.cancel(); driver.navigate().refresh(); ready(); own(); record("EDIT_CANCEL_PRESERVED");
        alerts.edit(ownedName); String renamed=prefix+"-updated"; names.add(renamed); alerts.name(renamed); alerts.next(); alerts.schedule("60","2");
        record("CORE_UPDATE_INTENT "+renamed); alerts.next(); alerts.awaitAssignments(); Assert.assertEquals(alerts.finish(true),ownedPath); ownedName=renamed;
        driver.navigate().refresh(); ready(); own(); Assert.assertEquals(alerts.value("Repeat Interval"),"60 seconds"); Assert.assertEquals(alerts.value("Alert Delay"),"2 minutes"); record("UPDATED_AFTER_RELOAD");
        alerts.requestDelete(); alerts.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED"); deleteOwned();
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath); Assert.assertTrue(names.contains(ownedName)&&ownedName.startsWith(prefix));
        Assert.assertEquals(alerts.value("Name"),ownedName); Assert.assertEquals(alerts.value("Status"),"Inactive"); Assert.assertEquals(alerts.value("Geofences"),fenceName);
        Assert.assertEquals(alerts.value("Schedule Mode"),"Weekly"); Assert.assertEquals(alerts.actionMethods(),0); Assert.assertEquals(alerts.assignments(),0); Assert.assertEquals(alerts.recipients(),0);
    }
    @Test(description="Step one requires alert name and type before advancing")
    public void requiredBasicFields() { list(); alerts.add(); alerts.next(); Assert.assertTrue(alerts.basicVisible()); Assert.assertTrue(alerts.basicErrors()>=2); alerts.cancel(); }
    @Test(description="An empty repeat interval cannot advance to the step that saves the core alert")
    public void requiredRepeatInterval() throws Exception {
        fence(); list(); alerts.add(); String name=prefix+"-repeat-unsaved"; names.add(name); alerts.prepare(name,fenceName); alerts.next(); alerts.schedule("20","0");
        alerts.number("repeat-interval",""); Assert.assertEquals(alerts.repeatValue(),""); record("INVALID_REPEAT_CORE_GUARD "+name); alerts.next();
        Assert.assertFalse(alerts.repeatError().isBlank()); alerts.cancel(); list(); alerts.search(name); Assert.assertFalse(alerts.hasRow(name)); record("INVALID_REPEAT_NOT_CREATED");
    }
    @Test(description="Cancelling the first step creates no alert")
    public void cancelBeforePersistence() throws Exception {
        list(); alerts.add(); String name=prefix+"-cancel-unsaved"; alerts.name(name); alerts.cancel(); driver.navigate().refresh(); ready(); alerts.search(name); Assert.assertFalse(alerts.hasRow(name)); record("CANCEL_BEFORE_CORE_NOT_CREATED");
    }
    private void deleteOwned() throws Exception { own(); alerts.requestDelete(); alerts.confirmDelete(); driver.navigate().refresh(); ready(); alerts.search(ownedName); Assert.assertFalse(alerts.hasRow(ownedName)); record("DELETED_AND_VERIFIED "+ownedName+" "+ownedPath); ownedPath=null; }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||alerts==null) return;
        for(String name:names) { list(); alerts.search(name); if(alerts.hasRow(name)) { ownedName=name; ownedPath=alerts.view(name); deleteOwned(); } }
        if(fenceIntent) {
            open("/settings/geofence","app-geofence-list"); fences.search(fenceName);
            if(fences.hasRow(fenceName)) { fencePath=fences.view(fenceName); ready(); Assert.assertEquals(fences.name(),fenceName); assertRepublic(); fences.requestDelete(); fences.confirmDelete(); driver.navigate().refresh(); ready(); fences.search(fenceName); Assert.assertFalse(fences.hasRow(fenceName)); record("FENCE_DELETED "+fencePath); }
        }
    }
}
