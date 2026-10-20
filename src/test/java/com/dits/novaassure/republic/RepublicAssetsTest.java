package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicAssetsPage;
import java.nio.file.*;
import java.util.UUID;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicAssetsTest extends RepublicTestBase {
    private RepublicAssetsPage assets;
    private final String prefix="E2E-Republic-Asset-"+UUID.randomUUID().toString().substring(0,8);
    private String ownedPath;
    private String ownedName;
    private final java.util.Set<String> ownedNames=new java.util.HashSet<>();
    private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); assets=new RepublicAssetsPage(driver);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private void record(String step) throws Exception {
        Files.writeString(ledger,step+" "+ownedName+" "+ownedPath+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        Reporter.log("Asset "+step+" "+ownedName,true);
    }
    private void own() {
        assertRepublic(); Assert.assertNotNull(ownedPath);
        Assert.assertTrue(ownedName.startsWith(prefix));
        Assert.assertEquals(java.net.URI.create(driver.getCurrentUrl()).getPath(),ownedPath);
        Assert.assertEquals(assets.name(),ownedName,"Only this run's named asset may be changed");
    }
    @DataProvider public Object[][] invalidNames() { return new Object[][]{{""},{"   "},{"A".repeat(256)}}; }
    @Test(dataProvider="invalidNames",description="Blank, whitespace-only and overlength asset names cannot be submitted")
    public void invalidAssetName(String name) {
        open("/assets/add","app-asset-add"); assets.enter("Name",name);
        Assert.assertFalse(assets.canCreate(),"Invalid asset name left Add Asset enabled");
    }
    @DataProvider public Object[][] types() { return new Object[][]{{"Vehicle"},{"Mobile"},{"Fixed"}}; }
    @Test(dataProvider="types",description="Create, reload, rename, search and delete a standalone test asset")
    public void assetLifecycle(String type) throws Exception {
        Assert.assertNull(ownedPath,"Previous test fixture needs cleanup before another asset is created");
        open("/assets/add","app-asset-add"); ownedName=prefix+"-"+type; ownedNames.add(ownedName); record("CREATE_INTENT");
        ownedPath=assets.create(ownedName,type); record("CREATED"); ready(); own();
        driver.navigate().refresh(); ready(); own(); record("READ_AFTER_RELOAD");
        String renamed=ownedName+"-updated"; ownedNames.add(renamed); assets.rename(renamed); ownedName=renamed;
        driver.navigate().refresh(); ready(); own(); record("UPDATED_AFTER_RELOAD");
        open("/assets","app-assets"); assets.search(ownedName);
        wait.until(d->assets.containsRow(ownedName)); record("FOUND_BY_SEARCH");
        driver.get(ORIGIN+ownedPath); ready(); own(); deleteOwned();
    }
    private void deleteOwned() throws Exception {
        own(); assets.delete(); driver.navigate().refresh(); ready(); assets.search(ownedName);
        Assert.assertFalse(assets.containsRow(ownedName),"Deleted test asset remains in the listing");
        record("DELETED_AND_VERIFIED"); ownedPath=null;
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(ownedPath!=null&&driver!=null) {
            driver.get(ORIGIN+ownedPath); ready();
            String actual=assets.name();
            Assert.assertTrue(ownedNames.contains(actual),"Cleanup found an unexpected asset name; refusing deletion");
            ownedName=actual; deleteOwned();
        }
    }
}
