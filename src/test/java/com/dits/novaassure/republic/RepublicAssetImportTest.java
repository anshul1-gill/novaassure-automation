package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import com.dits.novaassure.utilities.RepublicWorkbook;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicAssetImportTest extends RepublicTestBase {
    private RepublicAssetImportPage bulk;
    private RepublicAssetsPage assets;
    private final String prefix="E2E-Republic-Import-"+UUID.randomUUID().toString().substring(0,8);
    private final Set<String> owned=new LinkedHashSet<>();
    private final Set<String> allowedPrefixes=new HashSet<>(Set.of(prefix));
    private final List<String> headers=List.of("Name","Type","Tracking Class","Lat","Lng");
    private Path folder,ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate()throws Exception {
        login(); bulk=new RepublicAssetImportPage(driver); assets=new RepublicAssetsPage(driver);
        folder=Path.of("reports","republic","downloads",prefix).toAbsolutePath(); bulk.downloads(folder);
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt");
        String recovery=System.getProperty("republic.cleanupAssetImportRun");
        if(recovery!=null) {
            Assert.assertTrue(recovery.matches("[0-9a-f]{8}"),"Recovery needs an exact eight-character run ID");
            String previous="E2E-Republic-Import-"+recovery;
            Path source=Path.of("reports","republic",previous+"-fixtures.txt"); Assert.assertTrue(Files.isRegularFile(source),"Recovery fixture ledger required");
            var names=new LinkedHashSet<String>();
            for(String line:Files.readAllLines(source))if(line.startsWith("IMPORT_ROW_INTENT ")) {String name=line.substring("IMPORT_ROW_INTENT ".length()); Assert.assertTrue(name.matches(java.util.regex.Pattern.quote(previous)+"-[a-z-]+"),"Unexpected recovery row name"); names.add(name);}
            Assert.assertFalse(names.isEmpty(),"Recovery ledger has no import intent"); allowedPrefixes.add(previous); owned.addAll(names);
            record("RECOVERY_LEDGER",source.toString());
            for(String name:names)if(exists(name))remove(name); else record("RECOVERY_VERIFIED_ABSENT",name);
        }
    }
    private void record(String event,String name)throws Exception { Files.writeString(ledger,event+" "+name+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); }
    private void form(String caseName)throws Exception { open("/assets","app-assets"); bulk.downloads(folder.resolve(caseName)); bulk.open(); }
    private Path workbook(String caseName,List<List<String>> rows)throws Exception {
        var all=new ArrayList<List<String>>(); all.add(headers); all.addAll(rows);
        for(var row:rows) {String name=row.get(0); Assert.assertTrue(name.startsWith(prefix+"-")); owned.add(name); record("IMPORT_ROW_INTENT",name);}
        Path file=folder.resolve("input").resolve(caseName+".xlsx"); RepublicWorkbook.write(file,all); return file;
    }
    private List<String> row(String suffix,String type,String tracking) {return List.of(prefix+"-"+suffix,type,tracking,"1","1");}
    private boolean exists(String name) {open("/assets","app-assets"); assets.search(name); return assets.containsRow(name);}
    private void absent(String name) { Assert.assertFalse(exists(name),"Unexpected imported asset: "+name); }
    private void view(String name) {
        Assert.assertTrue(owned.contains(name)&&allowedPrefixes.stream().anyMatch(p->name.startsWith(p+"-"))); Assert.assertTrue(exists(name),"Imported asset missing: "+name);
        new org.openqa.selenium.interactions.Actions(driver).contextClick(visible(By.xpath("//app-assets//td[normalize-space()='"+name+"']"))).perform(); click(By.xpath("//a[.//span[normalize-space()='View Details']]")); wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/assets/detail/[0-9]+")); ready();
        Assert.assertEquals(assets.name(),name); assertRepublic();
    }
    private void remove(String name)throws Exception {view(name); String path=URI.create(driver.getCurrentUrl()).getPath(); record("DELETE_INTENT "+path,name); assets.delete(); absent(name); record("DELETED_AND_VERIFIED",name);}
    private void errorWorkbook(String caseName,String invalidName)throws Exception {
        var rows=RepublicWorkbook.rows(bulk.downloadedWorkbook(folder.resolve(caseName))); Assert.assertEquals(rows.size(),2,"Only rejected row should be returned");
        int error=rows.get(0).indexOf("Error Reason"); Assert.assertTrue(error>=0,"Error Reason column missing"); Assert.assertEquals(rows.get(1).get(0),invalidName); Assert.assertFalse(rows.get(1).get(error).isBlank());
    }
    @Test(description="Empty asset upload has disabled Upload and can be cancelled") public void noFile()throws Exception {form("empty"); Assert.assertFalse(bulk.uploadEnabled()); bulk.cancel();}
    @DataProvider public Object[][] rejectedFiles(){return new Object[][]{{"wrong-type",".txt",10},{"oversize",".xlsx",100001}};}
    @Test(dataProvider="rejectedFiles",description="Invalid file type and oversized files are rejected before any server upload") public void rejectedFile(String key,String extension,int size)throws Exception {
        Path file=folder.resolve("input").resolve(key+extension); Files.createDirectories(file.getParent()); Files.write(file,new byte[size]); form(key); bulk.select(file);
        bulk.rejected(key.equals("oversize")); Assert.assertFalse(bulk.uploadEnabled()); bulk.cancel();
    }
    @Test(description="Downloaded asset import template contains required asset headers; sample rows are never uploaded") public void downloadTemplate()throws Exception {
        form("template"); bulk.template(); var rows=RepublicWorkbook.rows(bulk.downloaded(folder.resolve("template"),"Assets-bulk-edit-template.xlsx")); Assert.assertFalse(rows.isEmpty());
        for(String header:List.of("Name (Required)","Type (Required)","Tracking Class (Required)","Device names"))Assert.assertTrue(rows.get(0).contains(header),"Missing template header: "+header); bulk.cancel();
    }
    @Test(description="Cancelling a selected valid workbook creates no asset") public void cancelSelected()throws Exception {
        var row=row("cancelled","Vehicle","TRIP_VIEW"); Path file=workbook("cancelled",List.of(row)); form("cancelled"); bulk.select(file); wait.until(d->bulk.uploadEnabled()); bulk.cancel(); absent(row.get(0)); record("CANCELLED_VERIFIED_ABSENT",row.get(0));
    }
    @Test(description="Header-only asset workbook is rejected with no valid asset records") public void headerOnly()throws Exception {
        Path file=workbook("header-only",List.of()); form("header-only"); bulk.select(file); bulk.upload(); bulk.toast("no valid asset records");
    }
    @Test(description="All-invalid asset workbook returns rejected-row evidence and creates no fixture") public void allInvalid()throws Exception {
        var bad=row("all-invalid","Vehicle","NOT_A_TRACKING_CLASS"); Path file=workbook("all-invalid",List.of(bad)); form("all-invalid"); bulk.select(file); bulk.upload(); errorWorkbook("all-invalid",bad.get(0)); absent(bad.get(0)); record("REJECTED_VERIFIED_ABSENT",bad.get(0));
    }
    @Test(description="Partial import persists only the valid row and downloads invalid-row reasons; created fixture is deleted") public void partialImport()throws Exception {
        var good=row("partial-good","Vehicle","TRIP_VIEW"); var bad=row("partial-bad","Vehicle","NOT_A_TRACKING_CLASS"); Path file=workbook("partial",List.of(good,bad)); form("partial"); bulk.select(file); bulk.upload(); errorWorkbook("partial",bad.get(0)); absent(bad.get(0)); view(good.get(0)); driver.navigate().refresh(); ready(); Assert.assertEquals(assets.name(),good.get(0)); remove(good.get(0));
    }
    @Test(description="Bulk create standalone Vehicle, Mobile and Fixed assets; verify type/class after reload and delete each fixture") public void supportedTypes()throws Exception {
        var rows=List.of(row("vehicle","Vehicle","TRIP_VIEW"),row("mobile","Mobile","TRIP_VIEW"),row("fixed","Fixed","TRIP_VIEW")); Path file=workbook("supported-types",rows); form("supported-types"); bulk.select(file); bulk.upload(); bulk.toast("All assets created successfully");
        for(var row:rows) {view(row.get(0)); driver.navigate().refresh(); ready(); Assert.assertEquals(assets.name(),row.get(0)); assets.beginEdit(); Assert.assertEquals(assets.selected("Type"),row.get(1)); Assert.assertEquals(assets.selected("Tracking Class"),"Trip view (Default)"); assets.cancelEdit(); remove(row.get(0));}
    }
    @AfterClass(alwaysRun=true) public void cleanup()throws Exception {
        try {
            if(driver==null||assets==null)return; List<String> failures=new ArrayList<>();
            for(String name:owned)try {if(exists(name))remove(name); else record("CLEANUP_VERIFIED_ABSENT",name);}catch(Exception|AssertionError e){failures.add(name+": "+e.getClass().getSimpleName());}
            Assert.assertTrue(failures.isEmpty(),"Asset import fixtures need cleanup: "+failures);
        } finally {
            if(driver!=null) {try {driver.quit();} finally {driver=null;}}
        }
    }
}
