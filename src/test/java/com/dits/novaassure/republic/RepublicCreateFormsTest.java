package com.dits.novaassure.republic;

import java.nio.file.*;
import java.util.*;
import org.json.*;
import org.openqa.selenium.*;
import org.testng.*;
import org.testng.annotations.*;

/** Checks add-form routes without saving records, sending invitations or issuing device commands. */
public class RepublicCreateFormsTest extends RepublicTestBase {
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); }
    @DataProvider public Object[][] forms() {
        return new Object[][]{
            {false,"/assets/add","app-asset-add"},
            {false,"/settings/geofence/add","app-add-geofence"},
            {false,"/settings/roles/add","app-roles-add"},
            {false,"/settings/users/add","app-users-add"},
            {false,"/maintenance/templates/add","app-template-editor"},
            {true,"/admin/organizations/add","app-organization-add"},
            {true,"/admin/customers/add","app-customers-add"},
            {true,"/admin/devices/add","app-add-device"},
            {true,"/admin/devices/models/add","app-model-add"},
            {true,"/admin/user/add","app-users-add"},
            {true,"/admin/roles/add","app-roles-add"},
            {true,"/admin/settings/customer/profile/add","app-customer-profile-add"}
        };
    }
    @Test(dataProvider="forms",description="Add form renders its required controls; export locator metadata without field values")
    public void createForm(boolean admin,String path,String component) throws Exception {
        boolean currentAdmin=java.net.URI.create(driver.getCurrentUrl()).getPath().startsWith("/admin/");
        if(currentAdmin!=admin) switchPanel(admin);
        open(path,component);
        List<WebElement> required=driver.findElements(By.cssSelector(component+" input[required], "+component+" textarea[required], "+component+" p-dropdown[required]"));
        Assert.assertTrue(required.stream().anyMatch(WebElement::isDisplayed),"Expected required controls in the add form");
        JSONArray controls=new JSONArray();
        for(WebElement control:driver.findElements(By.cssSelector(component+" input, "+component+" textarea, "+component+" select, "+component+" p-dropdown"))) {
            controls.put(new JSONObject().put("tag",control.getTagName())
                .put("type",Objects.toString(control.getAttribute("type"),""))
                .put("placeholder",Objects.toString(control.getAttribute("placeholder"),""))
                .put("formControlName",Objects.toString(control.getAttribute("formcontrolname"),""))
                .put("id",Objects.toString(control.getAttribute("id"),""))
                .put("required",control.getAttribute("required")!=null));
        }
        Path folder=Path.of("reports","republic","forms"); Files.createDirectories(folder);
        Files.writeString(folder.resolve(path.substring(1).replace('/','-')+".json"),
            new JSONObject().put("route",path).put("component",component).put("controls",controls).toString(2));
    }
}
