package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicAdminReportDraftPage;
import com.dits.novaassure.pages.RepublicAdminReportDraftPage.Snapshot;
import java.nio.file.*;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicAdminReportDraftTest extends RepublicTestBase {
    private static final String PATH="/admin/admin-reports/automated";
    private static final List<String> TABS=List.of("Billing Report","Health Report","Trial Health Report");
    private final String id=UUID.randomUUID().toString().substring(0,8);
    private final String alias="anshul.gill+nova-e2e-report-"+id+"@ditstek.com";
    private RepublicAdminReportDraftPage report;private final Map<String,Snapshot> baseline=new LinkedHashMap<>();private Path ledger;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate()throws Exception{
        login();switchPanel(true);report=new RepublicAdminReportDraftPage(driver);ledger=Path.of("reports","republic","E2E-Republic-AdminReport-"+id+"-fingerprints.txt");Files.createDirectories(ledger.getParent());
        for(String tab:TABS){form(tab);baseline.put(tab,report.snapshot());record("BASELINE",tab,baseline.get(tab));}
        form(TABS.get(0));report.edit();report.changeTime();report.cancel();unchanged(TABS.get(0));record("TIME_PICKER_CANCEL_VERIFIED",TABS.get(0),report.snapshot());
    }
    private void form(String tab){open(PATH,"app-reports-page");report.tab(tab);report.scope();}
    private void record(String step,String tab,Snapshot value)throws Exception{Files.writeString(ledger,step+" "+tab+" sha256="+value.fingerprint()+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
    private void unchanged(String tab){Assert.assertTrue(report.snapshot().equals(baseline.get(tab)),"Stored report configuration changed; recipient values are omitted");}
    private void validDraft(){report.edit();report.changeTime();report.onlyEmail(alias);Assert.assertTrue(report.valid(),"Expected an otherwise-valid draft; no Save is permitted");}
    private void cancelAndReload(String tab){report.cancel();Assert.assertTrue(report.readonly());unchanged(tab);form(tab);unchanged(tab);}
    @DataProvider public Object[][] tabs(){return TABS.stream().map(t->new Object[]{t}).toArray(Object[][]::new);}
    @DataProvider public Object[][] malformed(){var rows=new ArrayList<Object[]>();for(String tab:TABS)for(String value:List.of("not-an-email","automation@","@ditstek.com"))rows.add(new Object[]{tab,value});return rows.toArray(Object[][]::new);}
    @Test(dataProvider="tabs",description="Admin report schedule and recipient fields are read-only until Edit; Trigger is present but never clicked") public void readonlyConfiguration(String tab){form(tab);Assert.assertTrue(report.readonly());Assert.assertFalse(report.editing());Assert.assertTrue(report.triggerVisible());Assert.assertTrue(report.timeReadonly());unchanged(tab);}
    @Test(dataProvider="tabs",description="Cancel discards a complete unsaved time/recipient draft and restores stored values after reload") public void cancelDraft(String tab){form(tab);validDraft();Assert.assertFalse(report.snapshot().equals(baseline.get(tab)));cancelAndReload(tab);}
    @Test(dataProvider="tabs",description="Reload discards a complete unsaved report draft without saving or triggering it") public void reloadDraft(String tab){form(tab);validDraft();form(tab);Assert.assertTrue(report.readonly());unchanged(tab);}
    @Test(dataProvider="tabs",description="An empty recipient list blocks an otherwise valid report draft; Save is only clicked on a DOM-invalid form") public void requiredRecipients(String tab){form(tab);validDraft();report.clearEmails();Assert.assertTrue(report.invalidEmails());report.submitInvalidEmails();Assert.assertTrue(report.emailError().toLowerCase().contains("required"));cancelAndReload(tab);}
    @Test(dataProvider="malformed",description="Malformed recipient chips block an otherwise valid draft without updating the shared schedule") public void malformedRecipient(String tab,String value){form(tab);validDraft();report.onlyEmail(value);Assert.assertTrue(report.invalidEmails());report.submitInvalidEmails();Assert.assertTrue(report.emailError().toLowerCase().contains("valid"));cancelAndReload(tab);}
    @Test(dataProvider="tabs",description="Recipient chip whitespace is trimmed in the unsaved draft; Cancel/reload restores the stored configuration") public void trimRecipient(String tab){form(tab);report.edit();report.changeTime();report.onlyEmail("  "+alias+"  ");Assert.assertEquals(report.snapshot().emails(),List.of(alias));Assert.assertTrue(report.valid());cancelAndReload(tab);}
    @Test(dataProvider="tabs",description="Leaving a report tab discards its draft; revisiting restores read-only persisted values") public void switchTabDiscardsDraft(String tab){form(tab);validDraft();String next=TABS.get((TABS.indexOf(tab)+1)%TABS.size());report.tab(next);Assert.assertTrue(report.readonly());Assert.assertTrue(report.snapshot().equals(baseline.get(next)),"The other tab must retain its stored configuration");report.tab(tab);Assert.assertTrue(report.readonly());unchanged(tab);}
    @Test(dataProvider="tabs",description="Editing an existing recipient chip then Cancel must restore the complete original recipient list")
    public void editExistingRecipientCancel(String tab)throws Exception{
        form(tab);Snapshot before=baseline.get(tab);if(before.emails().isEmpty())throw new SkipException("No existing recipient chip available; no configuration is seeded");
        report.edit();report.editFirstEmail(alias);Assert.assertTrue(report.snapshot().emails().contains(alias));report.cancel();Snapshot cancelled=report.snapshot();
        record("CHIP_CANCEL",tab,cancelled);
        String slug=tab.replace(' ','-');Path screenshot=Path.of("reports","republic","failures","E2E-Republic-AdminReport-"+id+"-chip-cancel-"+slug+".png");Files.createDirectories(screenshot.getParent());
        if(!cancelled.equals(before))Files.copy(((org.openqa.selenium.TakesScreenshot)driver).getScreenshotAs(org.openqa.selenium.OutputType.FILE).toPath(),screenshot);
        form(tab);Snapshot reloaded=report.snapshot();record("CHIP_CANCEL_RELOAD",tab,reloaded);
        String evidence="{\n  \"tab\": \""+tab+"\",\n  \"beforeRecipientCount\": "+before.emails().size()+",\n  \"afterCancelRecipientCount\": "+cancelled.emails().size()+",\n  \"cancelTimeUnchanged\": "+cancelled.time().equals(before.time())+",\n  \"cancelRecipientsSubsetOfOriginal\": "+before.emails().containsAll(cancelled.emails())+",\n  \"afterReloadMatchesStoredBaseline\": "+reloaded.equals(before)+",\n  \"baselineSha256\": \""+before.fingerprint()+"\",\n  \"afterCancelSha256\": \""+cancelled.fingerprint()+"\",\n  \"afterReloadSha256\": \""+reloaded.fingerprint()+"\"\n}\n";
        Files.writeString(Path.of("reports","republic","E2E-Republic-AdminReport-"+id+"-chip-cancel-"+slug+".json"),evidence);
        unchanged(tab);Assert.assertTrue(cancelled.equals(before),"Cancel did not restore the original recipient chips; values omitted");
    }
    @AfterClass(alwaysRun=true) public void verifyUnchangedAndClose()throws Exception{
        try{if(report!=null){for(String tab:baseline.keySet()){form(tab);unchanged(tab);Assert.assertTrue(report.readonly());record("FINAL_UNCHANGED",tab,report.snapshot());}}}finally{if(driver!=null){try{driver.quit();}finally{driver=null;}}}
    }
}
