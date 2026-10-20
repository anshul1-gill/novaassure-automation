package com.dits.novaassure.republic;

import com.dits.novaassure.pages.*;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import com.dits.novaassure.pages.RepublicMapMarkersPage.Marker;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicMapMarkersTest extends RepublicTestBase {
    private RepublicMapMarkersPage markers;
    private RepublicCustomersPage customers;
    private RepublicAccessDefinitionPage profile;
    private String prefix="E2E-Republic-Markers-"+UUID.randomUUID().toString().substring(0,8);
    private String profilePath;
    private Path ledger;
    private boolean admin=false,fixturesAttempted=false,fixturesReady=false;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() throws Exception {
        login(); markers=new RepublicMapMarkersPage(driver); customers=new RepublicCustomersPage(driver); profile=new RepublicAccessDefinitionPage(driver,Kind.CUSTOMER_PROFILE);
        String recover=System.getProperty("republic.cleanupMarkerRun","");
        if(!recover.isBlank()) {
            Assert.assertTrue(recover.matches("[0-9a-f]{8}"),"Recovery requires an exact eight-character run ID"); String fresh=prefix; prefix="E2E-Republic-Markers-"+recover;
            ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Assert.assertTrue(Files.isRegularFile(ledger),"Recovery requires its fixture ledger");
            var lines=Files.readAllLines(ledger); Assert.assertTrue(lines.contains("CUSTOMER_CREATE_INTENT "+a())&&lines.contains("CUSTOMER_CREATE_INTENT "+b()),"Recovery requires both owned create intents");
            var paths=lines.stream().filter(l->l.startsWith("PROFILE_CREATED ")).map(l->l.substring(16)).distinct().toList(); Assert.assertEquals(paths.size(),1); profilePath=paths.get(0); Assert.assertTrue(profilePath.matches("/admin/settings/customer/profile/detail/[0-9]+"));
            fixturesAttempted=true; record("RECOVERY_STARTED"); cleanup(); record("RECOVERY_COMPLETED"); prefix=fresh; fixturesAttempted=false; fixturesReady=false;
        }
        ledger=Path.of("reports","republic",prefix+"-fixtures.txt"); Files.createDirectories(ledger.getParent());
    }
    private String a() { return prefix+"-a"; }
    private String b() { return prefix+"-b"; }
    private void record(String text) throws Exception { Files.writeString(ledger,text+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND); Reporter.log("Map markers "+text,true); }
    private void panel(boolean next) { if(admin!=next) { switchPanel(next); admin=next; } }
    private void editor(boolean next) { panel(next); open(next?"/admin/settings/map-markers":"/settings/map-markers","app-marker-engine"); markers.loaded(); }
    private void ownEditor(String name) { assertRepublic(); Assert.assertTrue(Set.of(a(),b()).contains(name)); Assert.assertEquals(markers.customer(),name); Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/admin/settings/map-markers"); }
    private void select(String name) { if(!markers.customer().equals(name)) markers.customer(name); ownEditor(name); }
    private void fixtures() throws Exception {
        if(fixturesReady) return; Assert.assertFalse(fixturesAttempted,"Fixture initialization previously failed"); fixturesAttempted=true; panel(true);
        open(Kind.CUSTOMER_PROFILE.route+"/add","app-customer-profile-add"); profile.setName(prefix+"-profile"); profile.selectNextReadPermission(); record("PROFILE_CREATE_INTENT "+prefix+"-profile"); assertRepublic();
        profilePath=profile.create(); record("PROFILE_CREATED "+profilePath); ready(); Assert.assertEquals(profile.name(),prefix+"-profile");
        for(String name:List.of(a(),b())) {
            open("/admin/customers","app-customers"); customers.search(name); Assert.assertFalse(customers.hasRow(name),"Fixture name must not exist");
            open("/admin/customers/add","app-customers-add"); record("CUSTOMER_CREATE_INTENT "+name); String path=customers.create(name,prefix+"-profile"); record("CUSTOMER_CREATED "+name+" "+path); ready(); Assert.assertEquals(customers.detail("Name"),name);
            customers.edit(name); customers.select("Status","Active"); assertRepublic(); customers.update(); driver.navigate().refresh(); ready(); Assert.assertEquals(customers.detail("Name"),name); Assert.assertEquals(customers.detail("Status").toLowerCase(Locale.ROOT),"active"); record("CUSTOMER_ACTIVATED "+name);
        }
        fixturesReady=true;
    }
    @DataProvider public Object[][] palette() { return new Object[][]{{"Triangle",false},{"Square",false},{"Pentagon",false},{"Hexagon",false},{"Octagon",false},{"Circle",false},{"Bin",true},{"Plug",true}}; }
    @Test(dataProvider="palette",description="Customer shape/icon previews render locally without enabling save until a tracking class is selected")
    public void customerPalettePreview(String label,boolean icon) { editor(false); Assert.assertFalse(markers.canApply()); var before=markers.snapshot(); markers.choose(label,icon); Assert.assertEquals(markers.previewLabel(),label); wait.until(d->icon?markers.iconPreview():markers.shapePreview()); Assert.assertFalse(markers.canApply()); Assert.assertEquals(markers.snapshot(),before); }
    @Test(description="Customer color preview and Clear do not alter stored tracking-class settings")
    public void customerColorAndClear() {
        editor(false); var before=markers.snapshot(); markers.edit(markers.classes().get(0)); Assert.assertTrue(markers.canApply()); markers.choose("Circle",false); markers.color(0); Assert.assertEquals(markers.previewFill().toLowerCase(Locale.ROOT),"#ff0000");
        Assert.assertEquals(markers.snapshot(),before); markers.clear(); Assert.assertEquals(markers.previewLabel(),""); Assert.assertFalse(markers.canApply()); Assert.assertEquals(markers.snapshot(),before);
    }
    @Test(description="Reload discards unsaved customer marker edits; no customer-side Apply is clicked")
    public void customerUnsavedReload() { editor(false); var before=markers.snapshot(); markers.edit(markers.classes().get(0)); markers.choose("Square",false); markers.color(1); editor(false); Assert.assertEquals(markers.snapshot(),before); Assert.assertFalse(markers.canApply()); }
    @Test(priority=10,description="Admin saves shape/color, icon/color and two-row/two-customer bulk changes only to owned customers; verifies reload and cancellation")
    public void isolatedAdminLifecycle() throws Exception {
        fixtures(); editor(true); select(a()); var baseA=markers.snapshot(); List<String> classes=markers.classes(); Assert.assertTrue(classes.size()>=2); String first=classes.get(0),second=classes.get(1);
        select(b()); var baseB=markers.snapshot(); select(a());
        markers.edit(first); markers.choose("Square",false); markers.color(0); markers.applyDialog(); markers.ensureOnlyTarget(a()); Assert.assertEquals(markers.targets(),List.of(a())); markers.saveExactly(Set.of(a())); record("SHAPE_SAVED "+a()+" "+first);
        editor(true); select(a()); markers.awaitMarker(first,new Marker("square","rgba(255, 0, 0, 1)")); var savedA=markers.snapshot(); for(String name:classes) if(!name.equals(first)) Assert.assertEquals(savedA.get(name),baseA.get(name));
        select(b()); Assert.assertEquals(markers.snapshot(),baseB,"Single-customer update must leave the other fixture unchanged");
        select(a()); markers.edit(first); markers.choose("Bin",true); markers.color(1); markers.applyDialog(); markers.ensureOnlyTarget(a()); markers.saveExactly(Set.of(a())); record("ICON_SAVED "+a()+" "+first);
        editor(true); select(a()); markers.awaitMarker(first,new Marker("bin","rgba(0, 255, 0, 1)")); var beforeCancel=markers.snapshot();
        markers.edit(first); markers.choose("Circle",false); markers.color(4); markers.applyDialog(); markers.ensureOnlyTarget(a()); markers.toggleTarget(a()); Assert.assertTrue(markers.targets().isEmpty()); Assert.assertFalse(markers.canConfirm()); markers.cancelDialog(); editor(true); select(a()); Assert.assertEquals(markers.snapshot(),beforeCancel); record("EMPTY_TARGET_AND_CANCEL_VERIFIED "+a());
        markers.check(first); markers.check(second); markers.choose("Hexagon",false); markers.color(4); markers.applyDialog(); markers.ensureOnlyTarget(a()); markers.toggleTarget(b()); Assert.assertEquals(new HashSet<>(markers.targets()),Set.of(a(),b())); markers.saveExactly(Set.of(a(),b())); record("BULK_SAVED "+a()+" "+b()+" "+first+" "+second);
        for(String customer:List.of(a(),b())) { editor(true); select(customer); markers.awaitMarker(first,new Marker("hexagon","rgba(255, 0, 255, 1)")); markers.awaitMarker(second,new Marker("hexagon","rgba(255, 0, 255, 1)")); var current=markers.snapshot(); var baseline=customer.equals(a())?baseA:baseB; for(String name:classes) if(!Set.of(first,second).contains(name)) Assert.assertEquals(current.get(name),baseline.get(name)); }
        record("BULK_RELOAD_VERIFIED");
    }
    @Test(priority=20,description="Regression: cancelling Apply for customer A must not carry A into a later Apply for customer B")
    public void cancelledCustomerTargetsDoNotLeak() throws Exception {
        fixtures(); editor(true); select(a()); markers.edit(markers.classes().get(0)); markers.applyDialog(); markers.ensureOnlyTarget(a()); Assert.assertEquals(markers.targets(),List.of(a())); markers.cancelDialog();
        select(b()); markers.edit(markers.classes().get(0)); markers.applyDialog(); var actual=markers.targets(); record("CANCEL_SWITCH_TARGETS "+actual); markers.cancelDialog(); Assert.assertFalse(actual.contains(a()),"Cancelled target must not silently affect another customer's later save: "+actual);
    }
    @AfterClass(alwaysRun=true) public void cleanup() throws Exception {
        if(driver==null||!fixturesAttempted) return; panel(true); List<Throwable> failures=new ArrayList<>();
        for(String name:List.of(a(),b())) try {
            open("/admin/customers","app-customers"); customers.search(name); if(customers.hasRow(name)) { String path=customers.view(name); ready(); assertRepublic(); Assert.assertTrue(path.matches("/admin/customers/detail/[0-9]+")); Assert.assertEquals(customers.detail("Name"),name); customers.requestDelete(); customers.confirmDelete(); driver.navigate().refresh(); ready(); customers.search(name); Assert.assertFalse(customers.hasRow(name)); record("CUSTOMER_DELETED_AND_VERIFIED "+name); }
        } catch(Throwable e) { failures.add(e); record("CUSTOMER_CLEANUP_FAILED "+name+" "+e.getClass().getSimpleName()); }
        if(failures.isEmpty()&&profilePath!=null) { driver.get(ORIGIN+profilePath); ready(); assertRepublic(); Assert.assertEquals(profile.name(),prefix+"-profile"); profile.requestDelete(); profile.confirmDelete(); record("PROFILE_DELETED "+profilePath); profilePath=null; }
        if(!failures.isEmpty()) { AssertionError e=new AssertionError("Owned marker customers could not be deleted; see fixture ledger"); failures.forEach(e::addSuppressed); throw e; }
    }
}
