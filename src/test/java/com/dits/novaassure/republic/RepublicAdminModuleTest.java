package com.dits.novaassure.republic;

import org.testng.annotations.*;

public class RepublicAdminModuleTest extends RepublicTestBase {
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() {
        login();
        switchPanel(true);
    }
    @DataProvider public Object[][] adminModules() {
        return new Object[][]{
            {"/admin/organizations", "app-organization-list"},
            {"/admin/customers", "app-customers"},
            {"/admin/devices", "app-installed-devices"},
            {"/admin/devices/tools", "app-tools-wrapper"},
            {"/admin/devices/models", "app-model-listing"},
            {"/admin/settings/customer/profile", "app-customer-profile"},
            {"/admin/user", "app-users"}, {"/admin/roles", "app-roles"},
            {"/admin/templates", "app-templates"},
            {"/admin/admin-reports/automated", "app-reports-page"},
            {"/admin/assets", "app-assets"}, {"/admin/requests", "app-request-list"},
            {"/admin/tracking", "app-tracking"}, {"/admin/exceptions", "app-exceptions-list"}
        };
    }
    @Test(dataProvider="adminModules", description="Republic admin module renders without redirects or error toast")
    public void adminModule(String path, String component) { open(path, component); }
}
