package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicMaintenancePage;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.By;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicMaintenanceTest extends RepublicTestBase {
    private RepublicMaintenancePage templates;
    private final String prefix="E2E-Republic-Template-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> names=new LinkedHashSet<>();
    private boolean attemptedCreate;
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); templates=new RepublicMaintenancePage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Maintenance "+step,true);
    }
    @Test(description="An incomplete maintenance template is rejected with required field errors")
    public void requiredTemplateFields() {
        open("/maintenance/templates/add","app-template-editor"); templates.submitEmpty();
        visible(By.cssSelector(".error-message"));
        Assert.assertEquals(java.net.URI.create(driver.getCurrentUrl()).getPath(),"/maintenance/templates/add");
    }
    @Test(description="Adding and removing a service row changes only the unsaved template form")
    public void serviceRows() {
        open("/maintenance/templates/add","app-template-editor"); Assert.assertEquals(templates.serviceRows(),1);
        templates.addServiceRow(); Assert.assertEquals(templates.serviceRows(),2);
        templates.removeLastServiceRow(); Assert.assertEquals(templates.serviceRows(),1);
    }
    @Test(description="Create, read, rename and delete an unassigned run-owned maintenance template")
    public void templateLifecycle() throws Exception {
        open("/maintenance/templates/add","app-template-editor");
        String classification=templates.prepare(prefix); names.add(prefix);
        assertRepublic(); record("CREATE_INTENT "+prefix+" existing classification="+classification);
        attemptedCreate=true; templates.create(); templates.row(prefix); record("CREATED "+prefix);
        String path=templates.edit(prefix); Assert.assertEquals(templates.name(),prefix); record("READ "+path);
        driver.navigate().refresh(); ready(); Assert.assertEquals(templates.name(),prefix);
        String updated=prefix+"-updated"; names.add(updated); assertRepublic(); templates.rename(updated);
        templates.edit(updated); Assert.assertEquals(templates.name(),updated); record("UPDATED "+updated);
        open("/maintenance/templates","app-templates-page"); assertRepublic();
        templates.requestDelete(updated); templates.cancelDelete(); templates.row(updated); record("DELETE_CANCEL_PRESERVED");
        templates.requestDelete(updated); templates.confirmDelete();
        driver.navigate().refresh(); ready();
        Assert.assertFalse(templates.hasRow(updated),"Deleted template remains in the listing");
        attemptedCreate=false; record("DELETED_AND_VERIFIED "+updated);
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(attemptedCreate&&driver!=null) {
            open("/maintenance/templates","app-templates-page");
            for(String name:names) if(templates.hasRow(name)) {
                Assert.assertTrue(name.startsWith(prefix)); assertRepublic();
                templates.requestDelete(name); templates.confirmDelete();
                driver.navigate().refresh(); ready(); Assert.assertFalse(templates.hasRow(name)); record("CLEANED "+name);
            }
        }
    }
}
