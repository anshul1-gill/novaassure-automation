package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicDevicesTest extends RepublicTestBase {
    private RepublicDevicesPage devices;
    private RepublicModelsPage models;
    private RepublicCustomersPage customers;
    private RepublicAccessDefinitionPage profiles;
    private String prefix,imei,modelName,customerName,profileName;
    private final Set<String> deviceNames=new LinkedHashSet<>();
    private boolean modelIntent,customerIntent,profileIntent;
    private String modelPath,customerPath,profilePath,devicePath,ownedName;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); devices=new RepublicDevicesPage(driver); models=new RepublicModelsPage(driver);
        customers=new RepublicCustomersPage(driver); profiles=new RepublicAccessDefinitionPage(driver,Kind.CUSTOMER_PROFILE);
        String previousRun=System.getProperty("republic.cleanupDeviceRun","");
        if(!previousRun.isBlank()) for(String id:previousRun.split(",")) recoverPreviousRun(id.trim());
        configureRun(UUID.randomUUID().toString().substring(0,8)); Files.createDirectories(ledger.getParent());
    }
    private void configureRun(String id) {
        Assert.assertTrue(id.matches("[0-9a-f]{8}"),"Device fixture run ID must be exactly eight hexadecimal characters");
        prefix="E2E-Republic-Device-"+id; imei=prefix; modelName=prefix+"-model"; customerName=prefix+"-customer"; profileName=prefix+"-profile";
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); deviceNames.clear();
        modelIntent=false; customerIntent=false; profileIntent=false; modelPath=null; customerPath=null; profilePath=null; devicePath=null; ownedName=null;
    }
    private void recoverPreviousRun(String id) throws Exception {
        configureRun(id); Assert.assertTrue(Files.isRegularFile(ledger),"An existing fixture ledger is required before recovery");
        List<String> lines=Files.readAllLines(ledger);
        Assert.assertTrue(lines.contains("PROFILE_CREATE_INTENT "+profileName),"Ledger profile name does not match the requested run");
        profileIntent=true;
        for(String line:lines) {
            if(line.equals("CUSTOMER_CREATE_INTENT "+customerName)) customerIntent=true;
            if(line.equals("MODEL_CREATE_INTENT "+modelName)) modelIntent=true;
            if(line.startsWith("PROFILE_CREATED ")) profilePath=line.substring("PROFILE_CREATED ".length());
            if(line.equals("CREATE_INTENT "+prefix+" imei="+imei)) { deviceNames.add(prefix); deviceNames.add(prefix+"-updated"); deviceNames.add(prefix+"-duplicate"); }
        }
        if(profilePath!=null) Assert.assertTrue(profilePath.matches("/admin/settings/customer/profile/detail/[0-9]+"));
        record("RECOVERY_STARTED "+prefix); cleanup(); record("RECOVERY_COMPLETED "+prefix);
    }
    private void list() { open("/admin/devices","app-installed-devices"); }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Device "+step,true); }
    private void fixtures() throws Exception {
        open(Kind.CUSTOMER_PROFILE.route+"/add","app-customer-profile-add"); profiles.setName(profileName); profiles.selectNextReadPermission();
        profileIntent=true; record("PROFILE_CREATE_INTENT "+profileName); profilePath=profiles.create(); record("PROFILE_CREATED "+profilePath);
        open("/admin/customers/add","app-customers-add"); customerIntent=true; record("CUSTOMER_CREATE_INTENT "+customerName);
        customerPath=customers.create(customerName,profileName); record("CUSTOMER_CREATED "+customerPath);
        open("/admin/devices/models","app-model-listing"); click(By.xpath("//button[normalize-space()='Add Model']"));
        visible(By.cssSelector("app-model-add")); models.prepare(modelName); modelIntent=true; record("MODEL_CREATE_INTENT "+modelName);
        models.submit(); models.awaitList(); modelPath=models.view(modelName); record("MODEL_CREATED "+modelPath);
    }
    @Test(description="Create inactive standalone device; reload, reject duplicate IMEI, cancel edit/delete, update, delete")
    public void deviceLifecycle() throws Exception {
        fixtures(); list(); devices.add(); devices.prepare(prefix,imei,modelName,customerName); devices.assertDisabledConfiguration();
        ownedName=prefix; deviceNames.add(ownedName); assertRepublic(); record("CREATE_INTENT "+ownedName+" imei="+imei); devices.save(false);
        devicePath=devices.view(ownedName); record("CREATED "+devicePath); driver.navigate().refresh(); ready(); own(); verifyDisabled(); record("READ_AFTER_RELOAD "+ownedName);
        String duplicate=prefix+"-duplicate"; list(); devices.add(); devices.prepare(duplicate,imei,modelName,customerName); devices.assertDisabledConfiguration();
        deviceNames.add(duplicate); record("DUPLICATE_ATTEMPT "+duplicate); String error=devices.rejectDuplicate();
        Assert.assertTrue(error.toLowerCase(Locale.ROOT).contains("imei")&&error.toLowerCase(Locale.ROOT).contains("exists"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/devices/add"); record("DUPLICATE_REJECTED");
        list(); devices.search(duplicate); Assert.assertFalse(devices.hasRow(duplicate)); Assert.assertEquals(devices.view(ownedName),devicePath); own();
        list(); devices.edit(ownedName); devices.enter("Name",prefix+"-cancel"); devices.cancelEdit();
        driver.navigate().refresh(); ready(); Assert.assertEquals(devices.view(ownedName),devicePath); own(); record("EDIT_CANCEL_PRESERVED");
        list(); devices.edit(ownedName); devices.assertDisabledConfiguration(); String renamed=prefix+"-updated"; deviceNames.add(renamed);
        devices.enter("Name",renamed); devices.enter("State","E2E updated state"); devices.save(true); ownedName=renamed;
        driver.navigate().refresh(); ready(); Assert.assertEquals(devices.view(ownedName),devicePath); driver.navigate().refresh(); ready(); own(); verifyDisabled();
        Assert.assertEquals(devices.detail("General Details","State"),"E2E updated state"); record("UPDATED_AFTER_RELOAD "+ownedName);
        devices.requestDelete(); devices.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED");
        deleteDevice();
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),devicePath);
        Assert.assertTrue(deviceNames.contains(ownedName)&&ownedName.startsWith(prefix));
        Assert.assertEquals(devices.detail("General Details","Name"),ownedName); Assert.assertEquals(devices.detail("General Details","Customer"),customerName);
        Assert.assertEquals(devices.detail("General Details","Device Type"),modelName);
        Assert.assertEquals(devices.detail("Network & Connectivity","IMEI"),imei);
    }
    private void verifyDisabled() {
        Assert.assertEquals(devices.detail("General Details","Active"),"Inactive"); Assert.assertEquals(devices.detail("General Details","Do Not Process"),"True");
        for(String label:new String[]{"Geotab Device","Wialon Device","Chirpstack Device"}) Assert.assertEquals(devices.detail("Integrations",label),"Inactive");
        Assert.assertEquals(devices.detail("Integrations","DNP Device"),"false"); Assert.assertEquals(devices.insight("Assign asset"),"-");
    }
    @DataProvider public Object[][] invalidImeis() { return new Object[][]{{"abc def"},{"abc!"},{"abc.def"}}; }
    @Test(dataProvider="invalidImeis",description="Invalid IMEI characters are rejected locally without submitting")
    public void invalidImei(String value) { list(); devices.add(); devices.enter("IMEI",value); Assert.assertFalse(devices.imeiError().isBlank()); devices.cancelEdit(); }
    @Test(description="Required device fields display errors without creating a record")
    public void requiredFields() { list(); devices.add(); devices.submitEmpty(); Assert.assertTrue(devices.errors()>=4); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/devices/add"); devices.cancelEdit(); }
    private void deleteDevice() throws Exception {
        own(); devices.requestDelete(); devices.confirmDelete(); list(); driver.navigate().refresh(); ready(); devices.search(ownedName);
        Assert.assertFalse(devices.hasRow(ownedName)); record("DELETED_AND_VERIFIED "+ownedName+" "+devicePath); devicePath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||devices==null) return;
        for(String name:deviceNames) { list(); devices.search(name); if(devices.hasRow(name)) { ownedName=name; devicePath=devices.view(name); deleteDevice(); } }
        if(modelIntent) {
            open("/admin/devices/models","app-model-listing"); models.search(modelName);
            if(models.hasRow(modelName)) { modelPath=models.view(modelName); ready(); Assert.assertEquals(models.name(),modelName); assertRepublic(); models.requestDelete(); models.confirmDelete(); driver.navigate().refresh(); ready(); models.search(modelName); Assert.assertFalse(models.hasRow(modelName)); record("MODEL_DELETED "+modelPath); }
        }
        if(customerIntent) {
            open("/admin/customers","app-customers"); customers.search(customerName);
            if(customers.hasRow(customerName)) { customerPath=customers.view(customerName); ready(); Assert.assertEquals(customers.detail("Name"),customerName); assertRepublic(); customers.requestDelete(); customers.confirmDelete(); driver.navigate().refresh(); ready(); customers.search(customerName); Assert.assertFalse(customers.hasRow(customerName)); record("CUSTOMER_DELETED "+customerPath); }
        }
        if(profileIntent) {
            open(Kind.CUSTOMER_PROFILE.route,"app-customer-profile");
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(By.cssSelector("app-customer-profile app-table")));
            if(!profiles.hasRow(profileName)) { record("PROFILE_ALREADY_ABSENT "+profileName); return; }
            if(profilePath!=null) driver.get(ORIGIN+profilePath);
            else { click(By.xpath("//td[normalize-space()='"+profileName+"']")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(Kind.CUSTOMER_PROFILE.route+"/detail/[0-9]+")); }
            ready(); Assert.assertEquals(profiles.name(),profileName); assertRepublic(); profiles.requestDelete(); profiles.confirmDelete(); driver.navigate().refresh(); ready(); Assert.assertFalse(profiles.hasRow(profileName)); record("PROFILE_DELETED "+profilePath);
        }
    }
}
