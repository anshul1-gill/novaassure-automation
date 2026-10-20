package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicModelsPage;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.By;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicModelsTest extends RepublicTestBase {
    private RepublicModelsPage models;
    private final String prefix="E2E-Republic-Model-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> aliases=new LinkedHashSet<>();
    private String ownedName;
    private String ownedPath;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); models=new RepublicModelsPage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void list() { open("/admin/devices/models","app-model-listing"); }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Device model "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(models.name(),ownedName); Assert.assertTrue(ownedName.startsWith(prefix));
    }
    @Test(description="A device model requires a name")
    public void requiredName() {
        open("/admin/devices/models/add","app-model-add"); models.submit(); visible(By.cssSelector(".error-message"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/devices/models/add");
    }
    @Test(description="Command rows can be added and removed in an unsaved model definition")
    public void commandRows() {
        open("/admin/devices/models/add","app-model-add"); Assert.assertEquals(models.commandRows(),1);
        models.addCommandRow(); Assert.assertEquals(models.commandRows(),2); models.removeLastCommandRow(); Assert.assertEquals(models.commandRows(),1);
    }
    @Test(description="Create, reload, edit and delete an unattached model definition without issuing device commands")
    public void modelLifecycle() throws Exception {
        open("/admin/devices/models/add","app-model-add"); ownedName=prefix; aliases.add(ownedName);
        models.prepare(ownedName); assertRepublic(); record("CREATE_INTENT"); models.submit(); models.awaitList();
        ownedPath=models.view(ownedName); record("CREATED"); ready(); own();
        driver.navigate().refresh(); ready(); own(); Assert.assertEquals(models.command(),"NO_DEVICE_ATTACHED"); record("READ_AFTER_RELOAD");
        models.edit(ownedName); String renamed=ownedName+"-updated"; aliases.add(renamed);
        models.enter("Enter name",renamed); models.enter("Enter command value","STILL_NOT_TRANSMITTED"); models.update(); ownedName=renamed;
        Assert.assertEquals(models.view(ownedName),ownedPath); ready(); driver.navigate().refresh(); ready(); own();
        Assert.assertEquals(models.command(),"STILL_NOT_TRANSMITTED"); record("UPDATED_AFTER_RELOAD");
        models.requestDelete(); models.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED");
        deleteOwned();
    }
    private void deleteOwned() throws Exception {
        own(); models.requestDelete(); models.confirmDelete(); driver.navigate().refresh(); ready(); models.search(ownedName);
        Assert.assertFalse(models.hasRow(ownedName)); record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver!=null&&models!=null) for(String candidate:aliases) {
            list(); models.search(candidate);
            if(models.hasRow(candidate)) { ownedName=candidate; ownedPath=models.view(candidate); ready(); deleteOwned(); }
        }
    }
}
