package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicAccessDefinitionPage;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

/** Exercises Roles and Customer Profiles without changing the logged-in account's access. */
public class RepublicAccessDefinitionTest extends RepublicTestBase {
    private RepublicAccessDefinitionPage page;
    private String ownedPath;
    private String ownedName;
    private final Set<String> aliases=new HashSet<>();
    private final String prefix="E2E-Republic-Access-"+UUID.randomUUID().toString().substring(0,8);
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void context(Kind kind) {
        boolean admin=URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/");
        if(admin!=kind.admin) switchPanel(kind.admin);
        page=new RepublicAccessDefinitionPage(driver,kind);
    }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Access definition "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertNotNull(ownedPath);
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(page.name(),ownedName); Assert.assertTrue(ownedName.startsWith(prefix));
    }
    @DataProvider public Object[][] definitions() { return new Object[][]{{Kind.CUSTOMER_ROLE},{Kind.ADMIN_ROLE},{Kind.CUSTOMER_PROFILE}}; }
    @Test(dataProvider="definitions",description="Create, reload, update and delete an unassigned role/profile definition with read permissions")
    public void definitionLifecycle(Kind kind) throws Exception {
        Assert.assertNull(ownedPath,"Previous definition still needs cleanup"); context(kind);
        open(kind.route+"/add",kind==Kind.CUSTOMER_PROFILE?"app-customer-profile-add":"app-roles-add");
        ownedName=prefix+"-"+kind.name(); aliases.add(ownedName); page.setName(ownedName);
        String first=page.selectNextReadPermission(); assertRepublic(); record("CREATE_INTENT permission="+first);
        ownedPath=page.create(); record("CREATED"); ready(); own();
        driver.navigate().refresh(); ready(); own();
        Assert.assertTrue(page.selectedLabels().contains(first),"Selected permission did not persist"); record("READ_AFTER_RELOAD");
        page.edit(ownedName); String updated=ownedName+"-updated"; aliases.add(updated); page.setName(updated);
        String second=page.selectNextReadPermission(); page.update(); ownedName=updated;
        driver.navigate().refresh(); ready(); own();
        Assert.assertTrue(page.selectedLabels().containsAll(List.of(first,second)),"Updated permissions did not persist"); record("UPDATED_AFTER_RELOAD permission="+second);
        page.requestDelete(); page.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED");
        deleteOwned();
    }
    @DataProvider public Object[][] roles() { return new Object[][]{{Kind.CUSTOMER_ROLE},{Kind.ADMIN_ROLE}}; }
    @Test(dataProvider="roles",description="A role cannot be created without its required name")
    public void requiredRoleName(Kind kind) {
        context(kind); open(kind.route+"/add","app-roles-add"); Assert.assertFalse(page.canCreate());
    }
    private void deleteOwned() throws Exception {
        own(); page.requestDelete(); page.confirmDelete(); driver.navigate().refresh(); ready();
        Assert.assertFalse(page.hasRow(ownedName),"Deleted definition remains in the listing"); record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(ownedPath!=null&&driver!=null) {
            driver.get(ORIGIN+ownedPath); ready(); String actual=page.name();
            Assert.assertTrue(aliases.contains(actual),"Unexpected definition name; refusing cleanup"); ownedName=actual; deleteOwned();
        }
    }
}
