package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicImportTemplatesPage;
import com.dits.novaassure.utilities.RepublicXlsx;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicImportTemplatesTest extends RepublicTestBase {
    private RepublicImportTemplatesPage templates;
    private String prefix;
    private Path ledger;
    private final Set<String> owned=new LinkedHashSet<>();
    private Set<String> baseline;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); switchPanel(true); templates=new RepublicImportTemplatesPage(driver);
        String prior=System.getProperty("republic.cleanupImportTemplateRun","");
        if(!prior.isBlank()) {
            configure(prior); Assert.assertTrue(Files.isRegularFile(ledger),"Recovery requires its own fixture ledger");
            for(String line:Files.readAllLines(ledger)) if(line.startsWith("CREATE_INTENT ")) { String name=line.substring(14); Assert.assertTrue(name.matches(prefix+"-((assets|device)-(crud|reuse|noidentity)|dnp-reuse)")); owned.add(name); }
            record("RECOVERY_STARTED "+prefix); cleanup(); record("RECOVERY_COMPLETED "+prefix);
        }
        configure(UUID.randomUUID().toString().substring(0,8)); Files.createDirectories(ledger.getParent()); list(); baseline=templates.names();
    }
    private void configure(String id) { Assert.assertTrue(id.matches("[0-9a-f]{8}")); prefix="E2E-Republic-ImportTemplate-"+id; ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); owned.clear(); baseline=null; }
    private void record(String step) throws Exception { Files.writeString(ledger,step+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Import template "+step,true); }
    private void list() { open("/admin/templates","app-templates"); templates.loaded(); }
    private List<String> configureFields(String module,Set<String> fields) {
        templates.module(module); Assert.assertTrue(new HashSet<>(templates.available()).containsAll(fields),"Required import schema fields must be available");
        for(String field:fields) templates.choose(field,true); return templates.headers();
    }
    private Set<String> base(String module) { return module.equals("Assets")?new LinkedHashSet<>(List.of("Name","Tracking Class")):new LinkedHashSet<>(List.of("Device Name","Device Model Type")); }
    private void own(String name) { assertRepublic(); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/templates"); Assert.assertTrue(name.startsWith(prefix)&&owned.contains(name)); }
    private void create(String name) throws Exception {
        Assert.assertTrue(name.startsWith(prefix)); Assert.assertFalse(templates.exists(name),"A new fixture must never replace an existing library record");
        templates.name(name); owned.add(name); record("CREATE_INTENT "+name); own(name); templates.save(); templates.awaitExists(name,true); record("CREATED "+name);
    }
    private void read(String name,List<String> expected) { own(name); Assert.assertTrue(templates.exists(name)); Assert.assertEquals(templates.preview(name),expected); templates.closePreview(); }
    private void delete(String name) throws Exception { own(name); templates.requestDelete(name); templates.confirmDelete(); templates.awaitExists(name,false); record("DELETED_AND_VERIFIED "+name); }
    private void baselinePreserved() { if(baseline!=null) Assert.assertTrue(templates.names().containsAll(baseline),"Existing library names must remain present"); }
    @DataProvider public Object[][] modules() { return new Object[][]{{"Assets"},{"Device"}}; }
    @Test(dataProvider="modules",description="Own Assets/Device import template create, reload, preview, same-name field update and delete/cancel")
    public void templateLifecycle(String module) throws Exception {
        list(); Set<String> fields=base(module); List<String> original=configureFields(module,fields); String name=prefix+"-"+module.toLowerCase(Locale.ROOT)+"-crud"; create(name);
        list(); read(name,original); record("READ_AFTER_RELOAD "+name); download(name,original,false);
        configureFields(module,fields); templates.name(name+"-cancelled"); templates.choose(module.equals("Assets")?"Type":"Imei",true);
        list(); Assert.assertFalse(templates.exists(name+"-cancelled")); read(name,original); record("UNSAVED_CHANGE_CANCELLED "+name);
        fields.add(module.equals("Assets")?"Type":"Imei"); List<String> updated=configureFields(module,fields); templates.name(name); own(name); Assert.assertTrue(templates.exists(name)); record("UPDATE_INTENT "+name); templates.save();
        list(); read(name,updated); record("UPDATED_FIELDS_AFTER_RELOAD "+name); download(name,updated,false);
        templates.requestDelete(name); templates.cancelDelete(); list(); read(name,updated); record("DELETE_CANCEL_PRESERVED "+name); delete(name); list(); Assert.assertFalse(templates.exists(name)); baselinePreserved();
    }
    @Test(dataProvider="modules",description="Reuse restores module, template name and selected fields without saving changes")
    public void reuseSelection(String module) throws Exception {
        list(); List<String> fields=configureFields(module,base(module)); String name=prefix+"-"+module.toLowerCase(Locale.ROOT)+"-reuse"; create(name);
        list(); read(name,fields); templates.reuse(name); Assert.assertEquals(templates.module(),module); Assert.assertEquals(templates.name(),name); Assert.assertEquals(templates.headers(),fields);
        templates.clear(); list(); read(name,fields); delete(name); baselinePreserved();
    }
    @Test(dataProvider="modules",description="Regression: Reuse preserves a valid saved field selection without Name/Device Name")
    public void reuseWithoutIdentityPreservesFields(String module) throws Exception {
        list(); Set<String> selected=module.equals("Assets")?new LinkedHashSet<>(List.of("Type","Tracking Class")):new LinkedHashSet<>(List.of("Device Model Type","Imei"));
        List<String> fields=configureFields(module,selected); String name=prefix+"-"+module.toLowerCase(Locale.ROOT)+"-noidentity"; create(name);
        list(); read(name,fields); templates.reuse(name); Assert.assertEquals(templates.headers(),fields,"Reuse must restore the fields of the valid saved template"); delete(name);
    }
    @Test(description="An untouched import builder cannot save or download without a module/fields")
    public void initialRequiredState() { list(); Assert.assertTrue(templates.headers().isEmpty()); Assert.assertFalse(templates.canSave()); Assert.assertFalse(templates.canDownload()); }
    @Test(dataProvider="modules",description="A template name is required with valid selected fields")
    public void requiredName(String module) { list(); configureFields(module,base(module)); templates.name(""); Assert.assertEquals(templates.name(),""); Assert.assertFalse(templates.canSave()); Assert.assertTrue(templates.canDownload()); }
    @Test(dataProvider="modules",description="At least one field is required even when a template name is present")
    public void requiredFields(String module) { list(); templates.module(module); templates.name(prefix+"-unsaved"); Assert.assertTrue(templates.headers().isEmpty()); Assert.assertFalse(templates.canSave()); Assert.assertFalse(templates.canDownload()); }
    @Test(dataProvider="modules",description="Select All mirrors the offered schema; Clear removes it and blocks save/download")
    public void selectAllAndClear(String module) { list(); templates.module(module); List<String> available=templates.available(); Assert.assertFalse(available.isEmpty()); templates.selectAll(); Assert.assertEquals(templates.headers(),available); templates.name(prefix+"-unsaved"); Assert.assertTrue(templates.canSave()); templates.clear(); Assert.assertTrue(templates.headers().isEmpty()); Assert.assertFalse(templates.canSave()); Assert.assertFalse(templates.canDownload()); }
    @Test(description="DNP nested metadata and additional group fields appear in the actual workbook header; no import or device action")
    public void dnpNestedWorkbook() throws Exception {
        list(); templates.module("Device"); templates.dnpSample(); Assert.assertEquals(templates.headers().size(),3); templates.addDnpGroupField();
        List<String> fields=templates.headers(); Assert.assertEquals(fields.size(),4); Assert.assertTrue(fields.stream().anyMatch(s->s.startsWith("Default Group 1 - "))); templates.name(prefix+"-dnp-unsaved"); download(null,fields,true);
    }
    @Test(description="Regression: Reuse must restore nested DNP fields saved in the import template")
    public void dnpReusePreservesNestedFields() throws Exception {
        list(); templates.module("Device"); templates.choose("Device Name",true); templates.dnpSample(); List<String> fields=templates.headers(); String name=prefix+"-dnp-reuse"; create(name);
        list(); read(name,fields); templates.reuse(name); Assert.assertEquals(templates.module(),"Device"); Assert.assertEquals(templates.headers(),fields,"Reuse must restore all saved nested fields"); delete(name);
    }
    private void download(String name,List<String> expected,boolean builder) throws Exception {
        if(!(driver instanceof ChromiumDriver chrome)) throw new SkipException("Workbook download verification requires local Chromium");
        Path folder=Path.of("reports","republic","downloads","import-template-"+UUID.randomUUID()).toAbsolutePath(); Files.createDirectories(folder);
        chrome.executeCdpCommand("Page.setDownloadBehavior",Map.of("behavior","allow","downloadPath",folder.toString()));
        if(builder) templates.downloadBuilder(); else { own(name); templates.download(name); }
        Path file=wait.until(d->{ try(var files=Files.list(folder)) { return files.filter(p->p.getFileName().toString().endsWith(".xlsx")).filter(p->{try{return Files.size(p)>0;}catch(Exception e){return false;}}).findFirst().orElse(null); } catch(Exception e) { throw new IllegalStateException(e); } });
        Assert.assertEquals(RepublicXlsx.header(file),expected,"Workbook header must equal the UI's selected/stored fields in order"); record("WORKBOOK_VERIFIED "+file+" columns="+expected.size());
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||templates==null||owned.isEmpty()) return;
        list(); for(String name:owned) if(templates.exists(name)) delete(name); baselinePreserved();
    }
}
