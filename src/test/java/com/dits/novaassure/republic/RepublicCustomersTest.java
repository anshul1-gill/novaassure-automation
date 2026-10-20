package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicCustomersPage;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicCustomersTest extends RepublicTestBase {
    private RepublicCustomersPage customers;
    private RepublicAccessDefinitionPage profile;
    private final String prefix="E2E-Republic-Customer-"+UUID.randomUUID().toString().substring(0,8);
    private String profilePath;
    private String ownedName;
    private String ownedPath;
    private final Set<String> aliases=new HashSet<>();
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); customers=new RepublicCustomersPage(driver);
        profile=new RepublicAccessDefinitionPage(driver,Kind.CUSTOMER_PROFILE);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+" profile="+profilePath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Customer "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(customers.detail("Name"),ownedName); Assert.assertTrue(ownedName.startsWith(prefix));
    }
    @Test(description="A new customer cannot be submitted without required name and profile")
    public void requiredCustomerFields() {
        open("/admin/customers/add","app-customers-add"); Assert.assertFalse(customers.canCreate());
        customers.setName(prefix+"-unsaved"); Assert.assertFalse(customers.canCreate(),"Customer Profile must remain required");
    }
    @Test(description="Create a fixture profile and customer, verify settings and rename, then delete customer before profile")
    public void customerLifecycle() throws Exception {
        open(Kind.CUSTOMER_PROFILE.route+"/add","app-customer-profile-add");
        profile.setName(prefix+"-profile"); profile.selectNextReadPermission(); assertRepublic();
        profilePath=profile.create(); record("PROFILE_CREATED"); ready();
        Assert.assertEquals(profile.name(),prefix+"-profile");
        open("/admin/customers/add","app-customers-add");
        ownedName=prefix; aliases.add(ownedName); record("CREATE_INTENT");
        ownedPath=customers.create(ownedName,prefix+"-profile"); record("CREATED"); ready(); own();
        driver.navigate().refresh(); ready(); own();
        Assert.assertEquals(customers.detail("Profile"),prefix+"-profile");
        Assert.assertEquals(customers.detail("Status").toLowerCase(Locale.ROOT),"inactive"); record("READ_AFTER_RELOAD");
        customers.edit(ownedName); String updated=ownedName+"-updated"; aliases.add(updated); customers.setName(updated);
        customers.select("Status","Suspended"); customers.select("Metric (Imperial/Metric)","Metric");
        customers.update(); ownedName=updated; driver.navigate().refresh(); ready(); own();
        Assert.assertEquals(customers.detail("Status").toLowerCase(Locale.ROOT),"suspended");
        Assert.assertEquals(customers.detail("Unit System").toLowerCase(Locale.ROOT),"metric"); record("UPDATED_SETTINGS_AFTER_RELOAD");
        customers.requestDelete(); customers.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED");
        deleteOwned(); deleteProfile();
    }
    private void deleteOwned() throws Exception {
        own(); customers.requestDelete(); customers.confirmDelete(); driver.navigate().refresh(); ready(); customers.search(ownedName);
        Assert.assertFalse(customers.hasRow(ownedName),"Deleted customer remains in list"); record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    private void deleteProfile() throws Exception {
        if(profilePath==null) return;
        driver.get(ORIGIN+profilePath); ready(); assertRepublic();
        Assert.assertEquals(profile.name(),prefix+"-profile"); profile.requestDelete(); profile.confirmDelete();
        record("PROFILE_DELETED"); profilePath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null) return;
        if(ownedPath!=null) {
            driver.get(ORIGIN+ownedPath); ready(); String actual=customers.detail("Name");
            Assert.assertTrue(aliases.contains(actual),"Unexpected customer name; refusing cleanup"); ownedName=actual; deleteOwned();
        }
        for(String candidate:aliases) {
            open("/admin/customers","app-customers"); customers.search(candidate);
            if(customers.hasRow(candidate)) {
                ownedName=candidate; ownedPath=customers.view(candidate); ready(); deleteOwned();
            }
        }
        deleteProfile();
    }
}
