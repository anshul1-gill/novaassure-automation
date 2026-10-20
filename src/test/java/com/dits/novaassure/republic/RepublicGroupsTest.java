package com.dits.novaassure.republic;

import java.net.URI;
import com.dits.novaassure.pages.RepublicGroupsPage;
import java.nio.file.*;
import java.util.UUID;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicGroupsTest extends RepublicTestBase {
    private RepublicGroupsPage groups;
    private String ownedPath;
    private String ownedName;
    private final java.util.Set<String> ownedNames = new java.util.HashSet<>();
    private final String prefix = "E2E-Republic-" + UUID.randomUUID().toString().substring(0,8);
    private Path ledger;

    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login();
        groups = new RepublicGroupsPage(driver);
        ledger = Path.of("reports", "republic", prefix + "-fixtures.txt");
        Files.createDirectories(ledger.getParent());
    }

    private void list() { open("/settings/groups", "app-groups"); }
    private void addDialog() { groups.addDialog(); }
    private void fillName(String name) { groups.enterName(name); }
    private void assertName(String name) {
        groups.awaitName(name);
        Assert.assertEquals(groups.name(), name);
    }
    private void own() {
        Assert.assertNotNull(ownedPath, "Cannot mutate an unowned group");
        Assert.assertTrue(ownedName.startsWith(prefix), "Run-specific fixture name required");
        assertRepublic();
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        assertName(ownedName);
    }
    private void record(String action) throws Exception {
        Files.writeString(ledger,action + " " + ownedName + " " + ownedPath + System.lineSeparator(),
            StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log(action + " " + ownedName, true);
    }

    @Test(description="A group requires a name and closing the dialog does not create a record")
    public void requiredNameAndCancel() {
        list(); addDialog();
        Assert.assertFalse(groups.canCreate());
        fillName(prefix + "-cancelled");
        groups.closeDialog();
        driver.navigate().refresh(); ready();
        groups.search(prefix + "-cancelled");
        Assert.assertFalse(groups.hasRow(prefix + "-cancelled"));
    }

    @DataProvider public Object[][] groupTypes() { return new Object[][]{{"Asset"},{"Geofence"}}; }
    @Test(dataProvider="groupTypes", description="Create, reload, edit, search and delete a run-owned group")
    public void groupLifecycle(String type) throws Exception {
        Assert.assertNull(ownedPath,"A previous fixture still needs cleanup; refusing to create more");
        list(); addDialog();
        ownedName = prefix + "-" + type;
        ownedNames.add(ownedName);
        record("CREATE_INTENT");
        fillName(ownedName);
        groups.selectType(type);
        ownedPath=groups.submitCreate();
        record("CREATED");
        assertName(ownedName);
        driver.navigate().refresh(); ready(); assertName(ownedName);
        record("READ_AFTER_RELOAD");
        own(); groups.edit();
        ownedNames.add(ownedName + "-updated");
        fillName(ownedName + "-cancelled");
        groups.closeDialog();
        driver.navigate().refresh(); ready(); assertName(ownedName);
        record("EDIT_CANCEL_PRESERVES_RECORD");
        own(); groups.edit();
        fillName(ownedName + "-updated");
        groups.update();
        ownedName += "-updated";
        assertName(ownedName);
        driver.navigate().refresh(); ready(); assertName(ownedName);
        record("UPDATED_AFTER_RELOAD");
        list();
        groups.search(ownedName);
        groups.openResult(ownedName);
        own(); record("FOUND_BY_SEARCH");
        groups.requestDelete();
        groups.cancelDelete();
        driver.navigate().refresh(); ready(); own();
        record("DELETE_CANCEL_PRESERVES_RECORD");
        deleteOwned();
    }

    private void deleteOwned() throws Exception {
        own();
        String deletedName=ownedName;
        groups.requestDelete();
        groups.confirmDelete();
        ready();
        driver.navigate().refresh(); ready();
        groups.search(deletedName);
        Assert.assertFalse(groups.hasRow(deletedName),"Deleted group remains in list");
        record("DELETED_AND_VERIFIED");
        ownedPath=null;
    }

    @AfterClass(alwaysRun=true) public void cleanOwnedFixture() throws Exception {
        if(ownedPath != null && driver != null) {
            driver.get(ORIGIN + ownedPath); ready();
            String actual=groups.name();
            Assert.assertTrue(ownedNames.contains(actual),"Cleanup found an unexpected group name; refusing deletion");
            ownedName=actual; deleteOwned();
        }
    }
}
