package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicRequestValidationPage;
import java.net.URI;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicRequestValidationTest extends RepublicTestBase {
    private RepublicRequestValidationPage requests;
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); requests=new RepublicRequestValidationPage(driver); }
    @DataProvider public Object[][] modes() { return new Object[][]{{false,"HAUL"},{false,"MAINTENANCE"},{true,"HAUL"},{true,"MAINTENANCE"}}; }
    private void openForm(boolean admin,String kind) {
        if(requests.isOpen()) requests.close();
        if(URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/")!=admin) {
            wait.until(d->d.findElements(By.cssSelector(".p-toast-message")).stream().noneMatch(WebElement::isDisplayed)); switchPanel(admin);
        }
        open((admin?"/admin":"")+"/requests","app-request-list"); requests.open(kind);
        Assert.assertEquals(requests.type(),kind.equals("HAUL")?"Haul":"Maintenance"); Assert.assertTrue(requests.typeDisabled());
        Assert.assertTrue(requests.emptyAssets()); Assert.assertFalse(requests.date(kind).isBlank());
        if(kind.equals("MAINTENANCE")) Assert.assertEquals(requests.selectedMaintenanceType(),"Select Maint Type");
    }
    @Test(dataProvider="modes",description="Haul/Maintenance require an asset; Maintenance also requires its type, in both panels")
    public void requiredFields(boolean admin,String kind) {
        openForm(admin,kind); requests.validateWithoutAsset(); requests.awaitRequired("Asset");
        if(kind.equals("MAINTENANCE")) requests.awaitRequired("Maintenance Type");
        Assert.assertTrue(requests.isOpen()); Assert.assertFalse(requests.confirmationVisible()); Assert.assertFalse(requests.resultVisible()); requests.close();
    }
    @Test(dataProvider="modes",description="Closing Haul/Maintenance leaves no request summary or cost confirmation; reopening resets required selections")
    public void cancelForm(boolean admin,String kind) {
        openForm(admin,kind); requests.close(); Assert.assertFalse(requests.isOpen()); Assert.assertFalse(requests.confirmationVisible()); Assert.assertFalse(requests.resultVisible());
        requests.open(kind); Assert.assertTrue(requests.emptyAssets()); requests.close();
    }
}
