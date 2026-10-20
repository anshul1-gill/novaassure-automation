package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicGeofencesPage;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicGeofencesTest extends RepublicTestBase {
    private RepublicGeofencesPage fences;
    private final String prefix="E2E-Republic-Fence-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> aliases=new LinkedHashSet<>();
    private String ownedName;
    private String ownedPath;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); fences=new RepublicGeofencesPage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void add() { open("/settings/geofence/add","app-add-geofence"); fences.quickCoordinates(); }
    private void list() { open("/settings/geofence","app-geofence-list"); }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Geofence "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(fences.name(),ownedName); Assert.assertTrue(ownedName.startsWith(prefix));
    }
    @Test(description="Quick Add requires name, coordinates and radius")
    public void requiredQuickFields() { add(); Assert.assertFalse(fences.canCreate()); }
    @DataProvider public Object[][] invalidRadii() { return new Object[][]{{"0"},{"-1"},{"abc"}}; }
    @Test(dataProvider="invalidRadii",description="Quick Add rejects zero, negative and nonnumeric radii without submitting")
    public void invalidRadius(String radius) {
        add(); fences.prepare(prefix+"-unsaved"); fences.setRadius(radius); Assert.assertFalse(fences.radiusError().isBlank());
    }
    @DataProvider public Object[][] coordinateFields() { return new Object[][]{{"latitude"},{"longitude"}}; }
    @Test(dataProvider="coordinateFields",description="Quick Add displays validation for nonnumeric coordinates")
    public void invalidCoordinate(String field) {
        add(); fences.prepare(prefix+"-unsaved");
        if(field.equals("latitude")) fences.setLatitude("abc"); else fences.setLongitude("abc");
        Assert.assertFalse(fences.coordinateError(field).isBlank());
    }
    @Test(description="Create, reload, cancel edit, rename and delete a synthetic geofence without alert links")
    public void geofenceLifecycle() throws Exception {
        add(); ownedName=prefix; aliases.add(ownedName); fences.prepare(ownedName); assertRepublic(); record("CREATE_INTENT"); fences.create();
        list(); ownedPath=fences.view(ownedName); record("CREATED"); ready(); own();
        driver.navigate().refresh(); ready(); own(); Assert.assertEquals(fences.linkedAlerts(),0); record("READ_AFTER_RELOAD");
        fences.edit(); fences.editName(ownedName+"-cancelled"); fences.cancelEdit(); driver.navigate().refresh(); ready(); own(); record("EDIT_CANCEL_PRESERVED");
        fences.edit(); String renamed=ownedName+"-updated"; aliases.add(renamed); fences.editName(renamed); fences.save(); ownedName=renamed;
        driver.navigate().refresh(); ready(); own(); record("UPDATED_AFTER_RELOAD");
        fences.requestDelete(); fences.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED"); deleteOwned();
    }
    private void deleteOwned() throws Exception {
        own(); fences.requestDelete(); fences.confirmDelete(); driver.navigate().refresh(); ready(); fences.search(ownedName);
        Assert.assertFalse(fences.hasRow(ownedName)); record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver!=null&&fences!=null) for(String candidate:aliases) {
            list(); fences.search(candidate);
            if(fences.hasRow(candidate)) { ownedName=candidate; ownedPath=fences.view(candidate); ready(); deleteOwned(); }
        }
    }
}
