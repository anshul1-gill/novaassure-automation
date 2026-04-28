package com.dits.novaassure.TrackingPage.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.TrackingPageFilters;
import com.dits.novaassure.pages.TrackingPage;

public class TrackingPageFiltersTest extends BaseTest {

    private TrackingPageFilters trackingFilters;
    private TrackingPage trackingPage;

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);

        trackingPage = new TrackingPage(driver);
        trackingFilters = new TrackingPageFilters(driver);

        trackingPage.openTrackingFromSidebar();
        trackingPage.openFilters();
    }

    @Test(priority = 1, description = "Verify Search functionality in Filter Panel")
    public void testSearchFilter() {
        trackingFilters.searchText("IMEI");
        // Verification would depend on the listing page results updating
    }

    @Test(priority = 2, description = "Verify Assets Filter checkboxes")
    public void testAssetsFilterCheckboxes() throws InterruptedException {
        trackingFilters.setAssetFilter("Asset Name", true);
        trackingFilters.setAssetFilter("Type", true);
        trackingFilters.setAssetFilter("Imei", false);
    }

    @Test(priority = 3, description = "Verify Manage Columns toggles")
    public void testManageColumnsToggles() {
        trackingFilters.setFilteringToggle(true);
        trackingFilters.setColumnVisibility("Battery Level", true);
        trackingFilters.setColumnVisibility("Temperature", false);
    }

    @Test(priority = 4, description = "Verify Saved Views selection")
    public void testSavedViews() {
        trackingFilters.selectSavedView("Default View");
        trackingFilters.selectSavedView("Geofences");
    }

    @Test(priority = 5, description = "Verify Footer buttons")
    public void testFooterButtons() {
        trackingFilters.clickClear();
        trackingFilters.clickApply();
    }
}
