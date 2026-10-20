package com.dits.novaassure.republic;
import com.dits.novaassure.pages.*;
import com.dits.novaassure.pages.RepublicAccessDefinitionPage.Kind;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicViewWorkflowTest extends RepublicTestBase {
    private final String prefix="E2E-Republic-ViewFlow-"+UUID.randomUUID().toString().substring(0,8);
    private Path ledger;private RepublicCustomerContextPage context;private RepublicViewWorkflowPage workflow;private RepublicSavedViewsPage views;private RepublicAssetsPage assets;private RepublicCustomersPage customers;private RepublicAccessDefinitionPage profile;
    private String customerPath,profilePath;private boolean customerIntent,profileIntent;private final Map<String,String> assetPaths=new LinkedHashMap<>();private final Set<String> viewIntents=new LinkedHashSet<>();private final Map<Boolean,Set<String>> baseline=new HashMap<>();
    private String customer(){return prefix+"-customer";}private String profile(){return prefix+"-profile";}private String asset(String suffix){return prefix+"-asset-"+suffix;}private String view(String suffix){return prefix+"-view-"+suffix;}
    private void record(String line)throws Exception{Files.writeString(ledger,line+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);Reporter.log("View workflow "+line,true);}
    private void scrollClick(By by){WebElement e=wait.until(ExpectedConditions.elementToBeClickable(by));((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});",e);e.click();}
    private void profileModule(String name){scrollClick(By.xpath("//button[contains(@class,'permission-category')][span[normalize-space()='"+name+"']]"));By toggle=By.cssSelector(".permission-panel__header .module-toggle");if(visible(toggle).getText().trim().equals("Select all"))scrollClick(toggle);Assert.assertEquals(visible(toggle).getText().trim(),"Clear all");}
    private void list(boolean admin){context.panel(admin);context.open((admin?"/admin":"")+"/assets","app-assets");wait.until(d->!d.findElements(By.cssSelector("app-assets thead th")).isEmpty());ready();}
    private void ownList(boolean admin){list(admin);context.assertFixture();}
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate()throws Exception{
        try {
        login();ledger=Path.of("reports","republic",prefix+"-fixtures.txt");Files.createDirectories(ledger.getParent());context=new RepublicCustomerContextPage(driver,ledger);workflow=new RepublicViewWorkflowPage(driver,context,prefix);views=workflow.definitions();assets=new RepublicAssetsPage(driver);customers=new RepublicCustomersPage(driver);profile=new RepublicAccessDefinitionPage(driver,Kind.CUSTOMER_PROFILE);
        context.captureOriginal();for(boolean admin:List.of(false,true)){list(admin);baseline.put(admin,views.activeNames());record("REPUBLIC_ACTIVE_BASELINE "+admin+" "+baseline.get(admin));}
        context.panel(true);context.open(Kind.CUSTOMER_PROFILE.route+"/add","app-customer-profile-add");profile.setName(profile());profileModule("Assets");profileModule("Asset Fields");profileIntent=true;record("PROFILE_CREATE_INTENT "+profile());profilePath=profile.create();record("PROFILE_CREATED "+profilePath);wait.until(ExpectedConditions.refreshed(d->profile().equals(profile.name())));
        context.open("/admin/customers/add","app-customers-add");customerIntent=true;record("CUSTOMER_CREATE_INTENT "+customer());customerPath=customers.create(customer(),profile());record("CUSTOMER_CREATED "+customerPath);customers.edit(customer());customers.select("Status","Active");customers.update();driver.navigate().refresh();ready();Assert.assertEquals(customers.detail("Name"),customer());Assert.assertEquals(customers.detail("Status").toLowerCase(Locale.ROOT),"active");
        context.enter(customer(),customerPath);ownList(false);workflow.rows(Set.of());Assert.assertEquals(views.activeNames(),Set.of("Default"));
        for(String suffix:List.of("a","b")){context.open("/assets/add","app-asset-add");context.assertFixture();String name=asset(suffix);assetPaths.put(name,null);record("ASSET_CREATE_INTENT "+name);String path=assets.create(name,"Vehicle");assetPaths.put(name,path);record("ASSET_CREATED "+name+" "+path);wait.until(ExpectedConditions.refreshed(d->name.equals(assets.name())));}
        for(String suffix:List.of("a","b")){ownList(false);workflow.rows(Set.of(asset("a"),asset("b")));String name=view(suffix);workflow.configureAsset(asset(suffix));filterEvidence(asset(suffix));views.startSave();views.name(name);context.assertFixture();viewIntents.add(name);record("VIEW_CREATE_INTENT "+name);views.save(false);record("VIEW_CREATED "+name);}
        ownList(false);workflow.active("Default");workflow.rows(Set.of(asset("a"),asset("b")));record("FIXTURES_READY");
        } catch(Exception|AssertionError e) {
            Path folder=Path.of("reports","republic","failures");Files.createDirectories(folder);Files.copy(((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE).toPath(),folder.resolve(prefix+"-setup.png"));
            if(ledger!=null)record("SETUP_FAILED "+e.getClass().getSimpleName());throw e;
        }
    }
    private void filterEvidence(String name)throws Exception {
        By field=By.xpath("//div[contains(@class,'filter-assets-container')]//div[contains(@class,'filter-item')][.//label[normalize-space()='Asset Name']]");
        WebElement e=visible(field);String selected=e.findElement(By.cssSelector(".p-multiselect-label")).getText();boolean checked=e.findElement(By.cssSelector("input[type=checkbox]")).isSelected();
        record("FILTER_DOM checked="+checked+" selected="+selected);
        Assert.assertTrue(checked,"Asset Name criterion must remain checked");Assert.assertTrue(selected.contains(name),"The multiselect must retain the exact owned asset");
    }
    private void defaultRows(boolean admin){if(admin)assets.search(prefix+"-asset-");workflow.rows(Set.of(asset("a"),asset("b")));}
    private void defaultView(boolean admin){ownList(admin);workflow.choose("Default");defaultRows(admin);ownList(admin);workflow.active("Default");defaultRows(admin);}
    @DataProvider public Object[][] panels(){return new Object[][]{{false},{true}};}
    @Test(priority=10,dataProvider="panels",description="Apply an owned saved view, verify immediate/reloaded filtering and Default reset in customer/admin") public void applyAndDefault(boolean admin)throws Exception{
        defaultView(admin);workflow.choose(view("a"));workflow.rows(Set.of(asset("a")));ownList(admin);workflow.active(view("a"));workflow.rows(Set.of(asset("a")));record("APPLY_RELOAD_VERIFIED "+admin);defaultView(admin);record("DEFAULT_RELOAD_VERIFIED "+admin);
    }
    @Test(priority=20,description="Customer/admin share the fixture customer's active view; changing selection in either portal persists in the other") public void crossPortalSelection()throws Exception{
        defaultView(false);workflow.choose(view("a"));workflow.rows(Set.of(asset("a")));ownList(true);workflow.active(view("a"));workflow.rows(Set.of(asset("a")));workflow.choose(view("b"));workflow.rows(Set.of(asset("b")));ownList(false);workflow.active(view("b"));workflow.rows(Set.of(asset("b")));record("CROSS_PORTAL_SELECTION_VERIFIED");defaultView(false);
    }
    @Test(priority=30,description="Applying unsaved criteria filters locally without changing the persisted Default view") public void localFilterDoesNotPersist()throws Exception{
        defaultView(false);workflow.configureAsset(asset("a"));workflow.localApply();workflow.rows(Set.of(asset("a")));ownList(false);workflow.active("Default");workflow.rows(Set.of(asset("a"),asset("b")));record("LOCAL_FILTER_RELOAD_RESET_VERIFIED");
    }
    @Test(priority=40,description="Deleting the active owned saved view falls back to Default while preserving the other owned view") public void deleteActiveView()throws Exception{
        defaultView(false);workflow.choose(view("a"));workflow.rows(Set.of(asset("a")));ownList(false);workflow.active(view("a"));views.edit(view("a"));views.requestDelete(view("a"));context.assertFixture();views.confirmDelete();ownList(false);Assert.assertFalse(views.exists(view("a")));Assert.assertTrue(views.exists(view("b")));workflow.active("Default");workflow.rows(Set.of(asset("a"),asset("b")));record("ACTIVE_VIEW_DELETE_FALLBACK_VERIFIED");
    }
    @AfterClass(alwaysRun=true) public void cleanup()throws Exception{
        List<Throwable> failures=new ArrayList<>();try{
            if(context==null)return;
            if(!assetPaths.isEmpty()||!viewIntents.isEmpty()){
                try{context.enter(customer(),customerPath);ownList(false);}catch(Throwable e){failures.add(e);}
                if(failures.isEmpty()){
                    for(String name:viewIntents)try{ownList(false);if(views.exists(name)){views.edit(name);views.requestDelete(name);context.assertFixture();views.confirmDelete();ownList(false);Assert.assertFalse(views.exists(name));record("VIEW_DELETED_AND_VERIFIED "+name);}}catch(Throwable e){failures.add(e);record("VIEW_CLEANUP_FAILED "+name+" "+e.getClass().getSimpleName());}
                    for(var item:assetPaths.entrySet())try{
                        if(item.getValue()==null){ownList(false);assets.search(item.getKey());if(!assets.containsRow(item.getKey()))continue;new org.openqa.selenium.interactions.Actions(driver).contextClick(visible(By.xpath("//app-assets//td[normalize-space()='"+item.getKey()+"']"))).perform();click(By.xpath("//a[.//span[normalize-space()='View Details']]"));wait.until(d->URI.create(d.getCurrentUrl()).getPath().matches("/assets/detail/[0-9]+"));}else context.open(item.getValue(),"app-asset-detail");
                        context.assertFixture();Assert.assertEquals(assets.name(),item.getKey());assets.delete();ownList(false);assets.search(item.getKey());Assert.assertFalse(assets.containsRow(item.getKey()));record("ASSET_DELETED_AND_VERIFIED "+item.getKey());
                    }catch(Throwable e){failures.add(e);record("ASSET_CLEANUP_FAILED "+item.getKey()+" "+e.getClass().getSimpleName());}
                }
            }
            try{context.restore();}catch(Throwable e){failures.add(e);record("RESTORE_FAILED "+e.getClass().getSimpleName());}
            for(boolean admin:baseline.keySet())try{list(admin);Assert.assertEquals(views.activeNames(),baseline.get(admin),"Republic active view must remain unchanged");record("REPUBLIC_ACTIVE_UNCHANGED "+admin);}catch(Throwable e){failures.add(e);record("BASELINE_CHECK_FAILED "+admin+" "+e.getClass().getSimpleName());}
            if(failures.isEmpty()){
                context.panel(true);
                if(customerIntent){context.open("/admin/customers","app-customers");customers.search(customer());if(customers.hasRow(customer())){String path=customers.view(customer());if(customerPath!=null)Assert.assertEquals(path,customerPath);Assert.assertEquals(customers.detail("Name"),customer());customers.requestDelete();customers.confirmDelete();context.open("/admin/customers","app-customers");customers.search(customer());Assert.assertFalse(customers.hasRow(customer()));record("CUSTOMER_DELETED_AND_VERIFIED "+customer());}}
                if(profileIntent){if(profilePath==null){context.open(Kind.CUSTOMER_PROFILE.route,"app-customer-profile");By row=By.xpath("//td[normalize-space()='"+profile()+"']");if(!driver.findElements(row).isEmpty())click(row);else return;}else driver.get(ORIGIN+profilePath);ready();Assert.assertEquals(profile.name(),profile());profile.requestDelete();profile.confirmDelete();record("PROFILE_DELETED "+profile());}
            }
            if(!failures.isEmpty()){AssertionError e=new AssertionError("View workflow fixtures need recovery; see "+ledger);failures.forEach(e::addSuppressed);throw e;}
        }finally{if(driver!=null){try{driver.quit();}finally{driver=null;}}}
    }
}
