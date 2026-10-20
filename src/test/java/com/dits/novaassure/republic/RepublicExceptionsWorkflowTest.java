package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import java.net.URI;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicExceptionsWorkflowTest extends RepublicTestBase {
    private RepublicExceptionsPage exceptions;
    private RepublicDateRangePage dates;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); exceptions=new RepublicExceptionsPage(driver); dates=new RepublicDateRangePage(driver,"app-exceptions-list"); }
    private void list(boolean admin) {
        if(URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/")!=admin) { wait.until(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed)); switchPanel(admin); }
        open((admin?"/admin":"")+"/exceptions","app-exceptions-list"); exceptions.ready();
    }
    @DataProvider public Object[][] panels() { return new Object[][]{{false},{true}}; }
    @DataProvider public Object[][] filters() { List<Object[]> out=new ArrayList<>(); for(boolean admin:new boolean[]{false,true}) for(String label:new String[]{"New today","New this week","Open","Open & Manually Resolved"}) out.add(new Object[]{admin,label}); return out.toArray(Object[][]::new); }
    private List<Map<String,String>> requireRows() { var rows=exceptions.rows(); if(rows.isEmpty()) throw new SkipException("No exception fixture is available for this read workflow"); return rows; }
    @Test(dataProvider="filters",description="Quick filters constrain displayed statuses/timestamps and toggling off restores the local table")
    public void quickFilterResults(boolean admin,String label) {
        list(admin); var before=requireRows(); exceptions.toggle(label); Assert.assertTrue(exceptions.active(label));
        Set<String> allowed=label.equals("Open & Manually Resolved")?Set.of("Open","Reopened","Resolved","Manually resolved"):Set.of("Open","Reopened");
        exceptions.awaitRows(rows->rows.stream().allMatch(r->allowed.contains(r.get("STATUS"))));
        boolean closedSeen=false;
        ZoneId browserZone=ZoneId.of((String)((JavascriptExecutor)driver).executeScript("return Intl.DateTimeFormat().resolvedOptions().timeZone;"));
        for(var row:exceptions.rows()) {
            String status=row.get("STATUS"); Assert.assertTrue(allowed.contains(status));
            if(label.equals("Open & Manually Resolved")) { if(!Set.of("Open","Reopened").contains(status)) closedSeen=true; else Assert.assertFalse(closedSeen,"Open exceptions must precede resolved exceptions"); }
            if(label.startsWith("New ")) {
                String displayed=row.get("OPEN TIME").replaceAll("(?i)\\s+(AM|PM)$","").trim();
                Instant opened=LocalDateTime.parse(displayed,DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss")).atZone(browserZone).toInstant();
                long seconds=Duration.between(opened,Instant.now()).getSeconds(); Assert.assertTrue(seconds>=-60&&seconds<=(label.equals("New today")?86400:604800)+60,"New filters must stay within their rolling time window");
            }
        }
        if(label.equals("Open & Manually Resolved")) {
            var filtered=exceptions.rows();
            for(int i=0;i<filtered.size();i++) if("Resolved".equals(filtered.get(i).get("STATUS"))) {
                exceptions.view(i); Assert.assertTrue(exceptions.summaryCanReopen(),"A legacy Resolved result in the manual filter must be eligible to reopen"); exceptions.cancelSummary(); break;
            }
        }
        exceptions.toggle(label); Assert.assertFalse(exceptions.active(label)); exceptions.awaitRows(before::equals); Assert.assertEquals(exceptions.rows(),before);
    }
    @Test(dataProvider="panels",description="Search finds a displayed exception and an unmatched query clears results; Escape restores them")
    public void searchAndClear(boolean admin) {
        list(admin); var before=requireRows(); String asset=before.get(0).get("ASSET NAME"); Assert.assertFalse(asset.isBlank());
        exceptions.search(asset.toLowerCase(Locale.ROOT)); exceptions.awaitRows(rows->!rows.isEmpty()&&rows.stream().allMatch(r->r.values().stream().anyMatch(v->v.toLowerCase(Locale.ROOT).contains(asset.toLowerCase(Locale.ROOT)))));
        exceptions.search("E2E-no-exception-"+UUID.randomUUID()); exceptions.awaitRows(List::isEmpty); Assert.assertTrue(exceptions.rows().isEmpty());
        exceptions.clearSearch(); exceptions.awaitRows(before::equals); Assert.assertEquals(exceptions.rows(),before);
    }
    @Test(dataProvider="panels",description="Summary matches its selected list row and Cancel preserves its status")
    public void readSummaryAndCancel(boolean admin) {
        list(admin); var before=requireRows(); var first=before.get(0); exceptions.viewFirst();
        Assert.assertEquals(exceptions.summaryAsset(),first.get("ASSET NAME")); Assert.assertEquals(exceptions.summaryType(),first.get("EXCEPTION")); Assert.assertEquals(exceptions.summaryStatus(),first.get("STATUS"));
        exceptions.cancelSummary(); Assert.assertEquals(exceptions.rows(),before);
    }
    @Test(dataProvider="panels",description="Quick filters clear the date restriction; explicit date clear returns the unbounded picker state")
    public void datesAndQuickFilter(boolean admin) {
        list(admin); Assert.assertTrue(dates.value().isBlank()); Assert.assertFalse(dates.hasClear());
        dates.preset("Last 7 Days"); exceptions.ready(); Assert.assertFalse(dates.value().isBlank()); Assert.assertTrue(dates.hasClear());
        exceptions.toggle("Open"); wait.until(d->dates.value().isBlank()); Assert.assertFalse(dates.hasClear()); Assert.assertTrue(exceptions.active("Open"));
        exceptions.awaitRows(rows->rows.stream().allMatch(r->Set.of("Open","Reopened").contains(r.get("STATUS"))));
        exceptions.toggle("Open"); dates.preset("Today"); exceptions.ready(); Assert.assertTrue(dates.hasClear());
        ZoneId zone=ZoneId.of((String)((JavascriptExecutor)driver).executeScript("return Intl.DateTimeFormat().resolvedOptions().timeZone;"));
        for(var row:exceptions.rows()) { String text=row.get("OPEN TIME").replaceAll("(?i)\\s+(AM|PM)$","").trim(); LocalDate opened=LocalDateTime.parse(text,DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss")).toLocalDate(); Assert.assertEquals(opened,LocalDate.now(zone),"Today must restrict exceptions by opening date"); }
        dates.clear(); exceptions.ready(); Assert.assertTrue(dates.value().isBlank()); Assert.assertFalse(dates.hasClear());
    }
}
