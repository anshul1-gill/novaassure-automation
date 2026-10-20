package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicOrganizationsPage;
import com.dits.novaassure.utilities.RepublicFixtures;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.By;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicOrganizationsTest extends RepublicTestBase {
    private RepublicOrganizationsPage orgs;
    private final String prefix="E2E-Republic-Org-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> aliases=new LinkedHashSet<>();
    private Path logo;
    private Path ledger;
    private String ownedName;
    private String ownedPath;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); orgs=new RepublicOrganizationsPage(driver); logo=RepublicFixtures.logo(prefix);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt");
    }
    private void list() { open("/admin/organizations","app-organization-list"); }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Organization "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(orgs.name(),ownedName); Assert.assertTrue(ownedName.startsWith(prefix));
    }
    @Test(description="Incomplete organization fields are rejected before creation")
    public void requiredFields() {
        list(); orgs.add(); orgs.submit(); visible(By.cssSelector(".error-message"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/organizations/add");
    }
    @Test(description="Organization creation requires all four branding logos")
    public void requiredLogos() throws Exception {
        list(); orgs.add(); String name=prefix+"-no-logos"; aliases.add(name); orgs.dummySettings(name);
        orgs.submit(); visible(By.xpath("//*[contains(@class,'p-toast-detail')][contains(.,'Please upload')]"));
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/organizations/add");
    }
    @Test(description="Create, reload, rename and delete a disposable organization using dummy SMTP and generated logos")
    public void organizationLifecycle() throws Exception {
        list(); orgs.add(); ownedName=prefix; aliases.add(ownedName);
        orgs.dummySettings(ownedName); orgs.logos(logo); assertRepublic(); record("CREATE_INTENT");
        orgs.submit(); orgs.awaitList(); ownedPath=orgs.view(ownedName); record("CREATED"); ready(); own(); orgs.awaitLogos();
        driver.navigate().refresh(); ready(); own(); orgs.awaitLogos(); record("READ_AND_LOGOS_AFTER_RELOAD");
        String renamed=ownedName+"-updated"; aliases.add(renamed); orgs.rename(renamed); ownedName=renamed;
        driver.navigate().refresh(); ready(); own(); record("UPDATED_AFTER_RELOAD");
        orgs.requestDelete(); orgs.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED");
        deleteOwned();
    }
    private void deleteOwned() throws Exception {
        own(); orgs.requestDelete(); orgs.confirmDelete(); driver.navigate().refresh(); ready(); orgs.search(ownedName);
        Assert.assertFalse(orgs.hasRow(ownedName),"Deleted organization remains in list"); record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver!=null&&orgs!=null) for(String candidate:aliases) {
            list(); orgs.search(candidate);
            if(orgs.hasRow(candidate)) {
                ownedName=candidate; ownedPath=orgs.view(candidate); ready(); deleteOwned();
            }
        }
    }
}
