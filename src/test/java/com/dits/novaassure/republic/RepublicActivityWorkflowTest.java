package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import com.dits.novaassure.utilities.RepublicCsv;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicActivityWorkflowTest extends RepublicTestBase {
    private RepublicActivityPage activity;
    private RepublicDateRangePage dates;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); activity=new RepublicActivityPage(driver); dates=new RepublicDateRangePage(driver,"app-activity"); }
    private void list() { open("/activity","app-activity"); activity.ready(); }
    private List<Map<String,String>> requireRows() { var rows=activity.rows(); if(rows.isEmpty()) throw new SkipException("No Activity records exist for the selected read-only date range"); return rows; }
    private void ungrouped() { list(); activity.grouping("Default"); dates.preset("Last 30 Days"); activity.ready(); }
    @DataProvider public Object[][] groupings() { return new Object[][]{{"Default"},{"Assets"},{"Groups"},{"Events"}}; }
    @Test(dataProvider="groupings",description="Activity grouping renders records, expands/collapses grouped children and persists after reload")
    public void groupingAndExpansion(String label) {
        list(); dates.preset("Last 30 Days"); activity.grouping(label); requireRows(); Assert.assertEquals(activity.grouping(),label);
        if(label.equals("Default")) Assert.assertEquals(activity.toggles(),0);
        else { Assert.assertTrue(activity.toggles()>0,"Grouped records must offer drill-down"); activity.expandFirst(); Assert.assertTrue(activity.children()>0); activity.collapseFirst(); Assert.assertEquals(activity.children(),0); }
        driver.navigate().refresh(); ready(); activity.ready(); Assert.assertEquals(activity.grouping(),label,"The UI must restore its saved local grouping");
    }
    @Test(description="Activity search matches visible data, unmatched search empties results, and clearing restores the table")
    public void searchAndClear() {
        ungrouped(); var before=requireRows(); String sample=before.get(0).get("ASSET"); Assert.assertNotNull(sample); Assert.assertFalse(sample.isBlank());
        activity.search(" "+sample.toUpperCase(Locale.ROOT)+" ");
        activity.awaitRows(rows->!rows.isEmpty()&&rows.stream().allMatch(r->r.values().stream().anyMatch(v->v.toLowerCase(Locale.ROOT).contains(sample.toLowerCase(Locale.ROOT)))));
        activity.search("E2E-no-activity-"+UUID.randomUUID()); activity.awaitRows(List::isEmpty); Assert.assertTrue(activity.rows().isEmpty());
        activity.search(""); activity.awaitRows(before::equals); Assert.assertEquals(activity.rows(),before);
    }
    @DataProvider public Object[][] ranges() { return new Object[][]{{"Last 7 Days",6L},{"Last 30 Days",29L}}; }
    @Test(dataProvider="ranges",description="Activity date presets return records within the displayed calendar-day interval")
    public void datePresetResults(String label,long daysBack) {
        list(); activity.grouping("Default"); dates.preset(label); activity.ready(); var rows=requireRows();
        ZoneId zone=ZoneId.of((String)((JavascriptExecutor)driver).executeScript("return Intl.DateTimeFormat().resolvedOptions().timeZone;")); LocalDate today=LocalDate.now(zone);
        for(var row:rows) { LocalDate day=LocalDateTime.parse(row.get("DATE"),DateTimeFormatter.ofPattern("MM/dd/yyyy, hh:mm:ss a",Locale.US)).toLocalDate(); Assert.assertFalse(day.isBefore(today.minusDays(daysBack))); Assert.assertFalse(day.isAfter(today)); }
        Assert.assertFalse(dates.value().isBlank());
    }
    @Test(description="Downloaded Activity CSV is well-formed, matches the filtered UI count, and contains the selected displayed record")
    public void filteredCsvContents() throws Exception {
        ungrouped(); var baseline=requireRows(); String asset=baseline.get(0).get("ASSET"); activity.search(asset);
        activity.awaitRows(rows->!rows.isEmpty()&&rows.stream().allMatch(r->r.values().stream().anyMatch(v->v.toLowerCase(Locale.ROOT).contains(asset.toLowerCase(Locale.ROOT))))); var selected=activity.rows().get(0); int total=activity.totalFilteredRecords();
        if(!(driver instanceof ChromiumDriver chrome)) throw new SkipException("CSV download verification currently requires local Chromium");
        Path folder=Path.of("reports","republic","downloads","activity-"+UUID.randomUUID()).toAbsolutePath(); Files.createDirectories(folder);
        chrome.executeCdpCommand("Page.setDownloadBehavior",Map.of("behavior","allow","downloadPath",folder.toString())); activity.exportCsv();
        Path file=wait.until(d->{ try(var files=Files.list(folder)) { return files.filter(p->p.getFileName().toString().endsWith(".csv")).filter(p->{try{return Files.size(p)>0;}catch(Exception e){return false;}}).findFirst().orElse(null); } catch(Exception e) { throw new IllegalStateException("Cannot inspect download evidence",e); } });
        var csv=RepublicCsv.parse(Files.readString(file)); Assert.assertTrue(csv.size()>1); var header=csv.get(0).stream().map(s->s.trim().toUpperCase(Locale.ROOT)).toList();
        Assert.assertEquals(csv.size()-1,total,"Export must contain exactly the filtered UI records, including other pages");
        for(var row:csv) Assert.assertEquals(row.size(),header.size(),"CSV must preserve quoted commas and multiline fields");
        for(String name:new String[]{"DATE","ASSET","EVENT"}) Assert.assertTrue(header.contains(name),"CSV must include "+name);
        Assert.assertTrue(csv.subList(1,csv.size()).stream().anyMatch(r->List.of("DATE","ASSET","EVENT").stream().allMatch(key->selected.get(key).equals(r.get(header.indexOf(key))))),"CSV must contain the selected visible record");
        Reporter.log("Activity CSV verified: "+file+"; records="+total,true);
    }
}
