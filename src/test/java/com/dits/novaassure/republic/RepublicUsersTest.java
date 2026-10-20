package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicUsersTest extends RepublicTestBase {
    private final String runId=UUID.randomUUID().toString().substring(0,8);
    private record Fixture(boolean admin,String email,String role,String rolePath) {}
    private final List<Fixture> fixtures=new ArrayList<>();
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); ledger=Path.of("reports","republic","E2E-Republic-Users-"+runId+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
        reconcilePreviousRole();
    }
    private void panel(boolean admin) {
        if(URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/")!=admin) {
            wait.until(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed));
            switchPanel(admin);
        }
    }
    private void record(String step,Fixture f) throws Exception {
        Files.writeString(ledger,step+" "+f.email()+" role="+f.role()+" path="+f.rolePath()+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("User "+step+" ("+(f.admin()?"admin":"customer")+" fixture)",true);
    }
    private void reconcilePreviousRole() throws Exception {
        String name=System.getProperty("republic.cleanupRole",""); if(name.isBlank()) return;
        Assert.assertTrue(name.matches("E2E-Republic-UserRole-[0-9a-f]{8}-(admin|customer)"),"Only an exact prior run-owned UserRole name is accepted");
        boolean admin=name.endsWith("-admin"); panel(admin); Kind kind=admin?Kind.ADMIN_ROLE:Kind.CUSTOMER_ROLE;
        RepublicAccessDefinitionPage roles=new RepublicAccessDefinitionPage(driver,kind); open(kind.route,"app-roles");
        click(By.xpath("//td[normalize-space()='"+name+"']"));
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(kind.route+"/detail/[0-9]+")); ready();
        Assert.assertEquals(roles.name(),name); assertRepublic(); roles.requestDelete(); roles.confirmDelete(); driver.navigate().refresh(); ready();
        Assert.assertFalse(roles.hasRow(name));
        Files.writeString(ledger,"RECOVERED_ROLE_DELETED "+name+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Recorded prior run-owned UserRole deleted and verified",true);
    }
    @DataProvider public Object[][] panels() { return new Object[][]{{false},{true}}; }
    @Test(dataProvider="panels",description="Required user fields are validated without sending an invitation")
    public void requiredFields(boolean admin) {
        panel(admin); RepublicUsersPage users=new RepublicUsersPage(driver,admin); open(users.route+"/add","app-users-add");
        users.submitEmpty(); Assert.assertTrue(users.visibleErrors()>=3,"Required identity fields must display errors");
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),users.route+"/add");
    }
    @Test(dataProvider="panels",description="Invite an own user, verify role/read persistence, cancel edit/delete, update and delete")
    public void userLifecycle(boolean admin) throws Exception {
        panel(admin); Kind kind=admin?Kind.ADMIN_ROLE:Kind.CUSTOMER_ROLE;
        RepublicAccessDefinitionPage roles=new RepublicAccessDefinitionPage(driver,kind);
        String role="E2E-Republic-UserRole-"+runId+(admin?"-admin":"-customer");
        String email="anshul.gill+nova-e2e-"+runId+(admin?"-admin":"-customer")+"@ditstek.com";
        Fixture fixture=new Fixture(admin,email,role,null); fixtures.add(fixture); record("ROLE_CREATE_INTENT",fixture);
        open(kind.route+"/add","app-roles-add"); roles.setName(role); roles.selectNextReadPermission();
        String rolePath=roles.create();
        fixture=new Fixture(admin,email,role,rolePath); fixtures.set(fixtures.size()-1,fixture); record("ROLE_CREATED",fixture);
        RepublicUsersPage users=new RepublicUsersPage(driver,admin);
        String first="E2E-Republic-"+runId,last=admin?"AdminFixture":"CustomerFixture";
        open(users.route+"/add","app-users-add"); users.prepare(first,last,email,role); assertRepublic(); record("INVITE_INTENT",fixture);
        String detailPath=users.save(false); record("CREATED",fixture);
        driver.navigate().refresh(); ready(); own(users,fixture,detailPath); Assert.assertEquals(users.value("First Name"),first);
        Assert.assertEquals(users.value("Last Name"),last); Assert.assertEquals(users.value("Roles"),role);
        if(admin) Assert.assertEquals(users.value("Super Admin"),"No"); record("READ_AFTER_RELOAD",fixture);
        users.edit(first); users.enter("First Name",first+"-cancel"); users.cancelEdit(detailPath);
        Assert.assertEquals(users.value("First Name"),first); record("EDIT_CANCEL_PRESERVED",fixture);
        users.edit(first); users.enter("First Name",first+"-updated"); users.enter("Company","E2E disposable fixture");
        Assert.assertEquals(users.save(true),detailPath); driver.navigate().refresh(); ready(); own(users,fixture,detailPath);
        Assert.assertEquals(users.value("First Name"),first+"-updated"); Assert.assertEquals(users.value("Company"),"E2E disposable fixture");
        Assert.assertEquals(users.value("Roles"),role); record("UPDATED_AFTER_RELOAD",fixture);
        open(users.route,"app-users"); users.search(email); Assert.assertTrue(users.hasRow(email));
        Assert.assertTrue(users.rowText(email).contains(first+"-updated"),"Updated name must persist in the list");
        Assert.assertTrue(users.rowText(email).contains(role),"Own role must persist in the list");
        if(admin) Assert.assertTrue(users.rowText(email).toUpperCase(Locale.ROOT).contains("INVITED"),"Admin list must show the new user's invited status");
        Assert.assertEquals(users.view(email),detailPath); own(users,fixture,detailPath); users.requestDelete(); users.cancelDelete();
        driver.navigate().refresh(); ready(); own(users,fixture,detailPath); record("DELETE_CANCEL_PRESERVED",fixture);
        deleteUser(users,fixture,detailPath);
    }
    private void own(RepublicUsersPage users,Fixture f,String path) {
        assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),path);
        Assert.assertEquals(users.value("Email"),f.email()); Assert.assertTrue(f.email().contains("+nova-e2e-"+runId));
        Assert.assertNotEquals(f.email(),required("email"));
    }
    private void deleteUser(RepublicUsersPage users,Fixture f,String path) throws Exception {
        own(users,f,path); users.requestDelete(); users.confirmDelete(); driver.navigate().refresh(); ready(); users.search(f.email());
        Assert.assertFalse(users.hasRow(f.email())); record("DELETED_AND_VERIFIED",f);
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null) return;
        for(Fixture f:fixtures) {
            panel(f.admin()); RepublicUsersPage users=new RepublicUsersPage(driver,f.admin()); open(users.route,"app-users"); users.search(f.email());
            if(users.hasRow(f.email())) deleteUser(users,f,users.view(f.email()));
            Kind kind=f.admin()?Kind.ADMIN_ROLE:Kind.CUSTOMER_ROLE;
            RepublicAccessDefinitionPage roles=new RepublicAccessDefinitionPage(driver,kind);
            if(f.rolePath()!=null) { driver.get(ORIGIN+f.rolePath()); ready(); }
            else {
                open(kind.route,"app-roles");
                if(!roles.hasRow(f.role())) continue;
                click(By.xpath("//td[normalize-space()='"+f.role()+"']"));
                wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches(kind.route+"/detail/[0-9]+")); ready();
            }
            Assert.assertEquals(roles.name(),f.role()); roles.requestDelete(); roles.confirmDelete(); record("ROLE_DELETED",f);
        }
    }
}
