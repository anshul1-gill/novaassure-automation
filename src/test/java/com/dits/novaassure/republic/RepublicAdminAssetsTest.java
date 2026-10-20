package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicAssetsPage;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicAdminAssetsTest extends RepublicTestBase {
    private RepublicAssetsPage assets;
    private String prefix,ownedName,ownedPath;
    private Path ledger;
    private boolean intent;
    private final Set<String> names=new LinkedHashSet<>();
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); assets=new RepublicAssetsPage(driver,true);
        String prior=System.getProperty("republic.cleanupAdminAssetRun",""); if(!prior.isBlank()) recover(prior);
        configure(UUID.randomUUID().toString().substring(0,8)); Files.createDirectories(ledger.getParent());
    }
    private void configure(String id) { Assert.assertTrue(id.matches("[0-9a-f]{8}")); prefix="E2E-Republic-AdminAsset-"+id; ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); ownedName=null; ownedPath=null; intent=false; names.clear(); }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Admin asset "+step,true); }
    private void own() { assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),ownedPath); Assert.assertTrue(names.contains(ownedName)&&ownedName.startsWith(prefix)); Assert.assertEquals(assets.name(),ownedName); }
    @DataProvider public Object[][] types() { return new Object[][]{{"Vehicle"},{"Mobile"},{"Fixed"}}; }
    @Test(dataProvider="types",description="Admin standalone asset CRUD, reload, edit/delete cancellation and search")
    public void adminAssetLifecycle(String type) throws Exception {
        Assert.assertFalse(intent,"Previous fixture must be reconciled before creating another asset");
        open("/admin/assets/add","app-asset-add"); ownedName=prefix+"-"+type; names.clear(); names.add(ownedName); intent=true; record("CREATE_INTENT "+ownedName);
        ownedPath=assets.create(ownedName,type); record("CREATED "+ownedPath+" "+ownedName); ready(); own(); driver.navigate().refresh(); ready(); own(); record("READ_AFTER_RELOAD "+ownedName);
        String cancelled=ownedName+"-cancelled"; names.add(cancelled); record("EDIT_CANCEL_INTENT "+cancelled);
        assets.beginEdit(); Assert.assertEquals(assets.selected("Type"),type); Assert.assertEquals(assets.selected("Tracking Class"),"Trip view (Default)"); assets.enter("Name",cancelled); assets.cancelEdit(); driver.navigate().refresh(); ready(); own(); record("EDIT_CANCEL_PRESERVED "+ownedName);
        String updated=ownedName+"-updated"; names.add(updated); record("UPDATE_INTENT "+updated); assets.rename(updated); ownedName=updated;
        driver.navigate().refresh(); ready(); own();
        assets.beginEdit(); Assert.assertEquals(assets.selected("Type"),type); Assert.assertEquals(assets.selected("Tracking Class"),"Trip view (Default)"); assets.cancelEdit(); own(); record("UPDATED_AFTER_RELOAD "+ownedName);
        open("/admin/assets","app-assets"); assets.search(ownedName); Assert.assertTrue(assets.containsRow(ownedName));
        driver.get(ORIGIN+ownedPath); ready(); own(); assets.requestDelete(); assets.cancelDelete(); driver.navigate().refresh(); ready(); own(); record("DELETE_CANCEL_PRESERVED "+ownedName);
        deleteOwned();
    }
    @DataProvider public Object[][] invalidNames() { return new Object[][]{{""},{"   "},{"A".repeat(256)}}; }
    @Test(dataProvider="invalidNames",description="Admin name validation rejects blank, whitespace and overlength on an otherwise valid form")
    public void invalidName(String value) {
        open("/admin/assets/add","app-asset-add"); assets.prepare(prefix+"-unsaved","Vehicle"); Assert.assertTrue(assets.canCreate());
        assets.enter("Name",value); if(value.isBlank()) Assert.assertTrue(assets.value("Name").isBlank(),"The blank candidate must actually replace the previous name"); Assert.assertFalse(assets.canCreate()); assets.enter("Name",prefix+"-restored"); Assert.assertTrue(assets.canCreate());
    }
    @DataProvider public Object[][] invalidFields() { return new Object[][]{
        {"Vehicle","VIN","Invalid!VIN","VALIDVIN123"},
        {"Vehicle","Account ID","Invalid!Account","ACCOUNT123"},
        {"Mobile","Serial","Invalid!Serial","SERIAL123"},
        {"Vehicle","Fuel Efficiency (MPG)","-1","1"},
        {"Vehicle","Fuel Efficiency (MPG)","1000","1"}
    }; }
    @Test(dataProvider="invalidFields",description="Identifier formats and fuel-efficiency bounds reject invalid values and accept correction")
    public void invalidField(String type,String field,String invalid,String valid) {
        open("/admin/assets/add","app-asset-add"); assets.prepare(prefix+"-unsaved",type); Assert.assertTrue(assets.canCreate());
        assets.enter(field,invalid); Assert.assertFalse(assets.canCreate(),"Invalid visible field must prevent creation"); assets.enter(field,valid); Assert.assertTrue(assets.canCreate(),"Correcting the field must restore validity");
    }
    private void deleteOwned() throws Exception {
        own(); assets.delete(); open("/admin/assets","app-assets"); assets.search(ownedName); Assert.assertFalse(assets.containsRow(ownedName));
        record("DELETED_AND_VERIFIED "+ownedPath+" "+ownedName); intent=false; ownedPath=null;
    }
    private void reconcile() throws Exception {
        if(!intent) return;
        String expectedPath=ownedPath;
        for(String candidate:names) {
            open("/admin/assets","app-assets"); assets.search(candidate);
            if(!assets.containsRow(candidate)) continue;
            click(By.xpath("//app-assets//td[normalize-space()='"+candidate+"']")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/admin/assets/detail/[0-9]+"));
            ownedPath=URI.create(driver.getCurrentUrl()).getPath(); if(expectedPath!=null) Assert.assertEquals(ownedPath,expectedPath);
            ownedName=candidate; ready(); own(); deleteOwned(); return;
        }
        record("OWNED_NAMES_ABSENT "+String.join(",",names)); intent=false; ownedPath=null;
    }
    private void recover(String id) throws Exception {
        configure(id); Assert.assertTrue(Files.isRegularFile(ledger),"Recovery requires a matching fixture ledger");
        Map<String,String> created=new LinkedHashMap<>(); Set<String> completed=new HashSet<>();
        for(String line:Files.readAllLines(ledger)) {
            String[] p=line.split(" ");
            if(p[0].equals("CREATE_INTENT")) { Assert.assertTrue(p[1].matches(prefix+"-(Vehicle|Mobile|Fixed)")); created.putIfAbsent(p[1],null); }
            if(p[0].equals("CREATED")) { Assert.assertTrue(p[1].matches("/admin/assets/detail/[0-9]+")); Assert.assertTrue(created.containsKey(p[2])); created.put(p[2],p[1]); }
            if(p[0].equals("DELETED_AND_VERIFIED")) completed.add(p[2].replaceFirst("-updated$",""));
        }
        record("RECOVERY_STARTED "+prefix);
        for(var fixture:created.entrySet()) if(!completed.contains(fixture.getKey())) {
            names.clear(); names.add(fixture.getKey()); names.add(fixture.getKey()+"-updated"); names.add(fixture.getKey()+"-cancelled"); ownedName=fixture.getKey(); ownedPath=fixture.getValue(); intent=true; reconcile();
        }
        record("RECOVERY_COMPLETED "+prefix);
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception { if(driver!=null&&assets!=null) reconcile(); }
}
