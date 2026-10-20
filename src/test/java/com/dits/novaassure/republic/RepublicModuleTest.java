package com.dits.novaassure.republic;

import org.testng.annotations.*;

/** Route rendering checks, not claims of CRUD coverage. Fail on redirects or API error toasts. */
public class RepublicModuleTest extends RepublicTestBase {
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); }

    @DataProvider public Object[][] customerModules() {
        return new Object[][]{
            {"/tracking", "app-tracking"}, {"/assets", "app-assets"},
            {"/alerts", "app-alerts-listing"}, {"/activity", "app-activity"},
            {"/requests", "app-request-list"}, {"/reports", "app-report-category-list"},
            {"/site-view", "app-site-view-list"}, {"/exceptions", "app-exceptions-list"},
            {"/devices", "app-remote-device-management"}, {"/video", "app-device-list"},
            {"/maintenance/templates", "app-templates-page"},
            {"/maintenance/alerts", "app-alerts-page"},
            {"/settings/groups", "app-groups"}, {"/settings/geofence", "app-geofence-list"},
            {"/settings/roles", "app-roles"}, {"/settings/users", "app-users"},
            {"/settings/alerts/manage", "app-alerts"},
            {"/settings/custom-fields", "app-custom-field-management"},
            {"/settings/monitoring", "app-dynamic-monitoring"},
            {"/settings/compactor", "app-compactor-config"}
        };
    }
    @Test(dataProvider="customerModules", description="Republic customer module renders without redirects or error toast")
    public void customerModule(String path, String component) { open(path, component); }
}
