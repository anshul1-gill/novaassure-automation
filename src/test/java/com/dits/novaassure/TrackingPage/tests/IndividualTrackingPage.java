package com.dits.novaassure.TrackingPage.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.DashboardPage;
import com.dits.novaassure.pages.RequestPage;
import com.dits.novaassure.pages.TrackingPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class IndividualTrackingPage extends BaseTest {

    private static final String ORGANIZATION_NAME = "Republic Services";
    private static final String ASSET_NAME = "radar 1";
    private static final String REQUEST_USER = "Anshul Gill";
    private static final String HAUL_TARGET_STATUS = "CANCELED";
    private static final List<String> CHART_RANGE_OPTIONS = List.of(
            "Today",
            "Yesterday",
            "Last 7 Days",
            "Last 30 Days",
            "This Month",
            "Last Month",
            "Custom range");

    // All compactor types available in the Fill Level Estimation dropdown.
    // A different value is selected on each run using a timestamp-based rotation.
    private static final List<String> COMPACTOR_TYPES = List.of(
            "Standard Compactor",
            "Industrial Compactor",
            "Commercial Compactor",
            "Residential Compactor",
            "Auger Bin",
            "Standard Bin");

    // Picks a different compactor type per run (rotates through the list).
    private static final String SELECTED_COMPACTOR_TYPE = COMPACTOR_TYPES
            .get((int) ((System.currentTimeMillis() / 1000) % COMPACTOR_TYPES.size()));

    // All material types available in the Fill Level Estimation dropdown.
    private static final List<String> MATERIAL_TYPES = List.of(

            "Cardboard",
            "Plastic",
            "Organic Waste",
            "Metal",
            "Glass",
            "Textiles",
            "Wood", "Mixed Waste");

    // Picks a different material type per run (rotates through the list).
    // Offset by 1 so it doesn't always pair the same compactor + material.
    private static final String SELECTED_MATERIAL_TYPE = MATERIAL_TYPES
            .get((int) ((System.currentTimeMillis() / 1000 + 1) % MATERIAL_TYPES.size()));

    private TrackingPage trackingPage;
    private RequestPage requestPage;
    private AdminOrganizationPage adminOrganizationPage;
    private DashboardPage currentDashboardPage;

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        currentDashboardPage = new DashboardPage(driver);
        adminOrganizationPage = new AdminOrganizationPage(driver);
        trackingPage = new TrackingPage(driver);
        requestPage = new RequestPage(driver);

        currentDashboardPage.switchToAdmin();
        adminOrganizationPage.navigateToOrganizations();
        adminOrganizationPage.searchOrganization(ORGANIZATION_NAME);
        adminOrganizationPage.clickOrganizationByTitle(ORGANIZATION_NAME);
        adminOrganizationPage.openActionsDropdown();
        adminOrganizationPage.clickSwitchOrganization();

        loginPage = new DashboardPage(driver).logout();
        dashboardPage = loginPage.doLogin(email, password);
        currentDashboardPage = new DashboardPage(driver);
        trackingPage.openTrackingFromSidebar();
    }

     @Test(priority = 1, description = "Verify Individual Tracking haul request flow and request-page cancel update")
     public void testIndividualTrackingRequestFlow() {
     try {
     trackingPage.openTrackingFromSidebar();
     trackingPage.submitIndividualTrackingRequest(ASSET_NAME, REQUEST_USER);

     Assert.assertFalse(
     trackingPage.hasTrackingRequestErrorToast(),
     "Individual Tracking request showed an error toast before updating to " +
     HAUL_TARGET_STATUS + ".");

     requestPage.openRequestPageFromSidebar();
     requestPage.updateLatestPendingHaulRequestStatus(ASSET_NAME,
     HAUL_TARGET_STATUS);

     Assert.assertTrue(
     requestPage.isHaulRequestVisibleWithStatus(ASSET_NAME, HAUL_TARGET_STATUS),
     "Haul request for asset '" + ASSET_NAME + "' was not updated to " +
     HAUL_TARGET_STATUS + ".");
     Assert.assertFalse(
     requestPage.hasErrorToast(),
     "Request page showed an error toast while updating haul request to " +
     HAUL_TARGET_STATUS + ".");
     } catch (Exception e) {
     ScreenshotUtils.captureScreenshot(driver,
     "testIndividualTrackingRequestFlow");
     Assert.fail("Individual Tracking request flow failed: " + e.getMessage(), e);
     }
     }

     @Test(priority = 2, description = "Verify Individual Tracking chart range options from Today through Custom range")
     public void testIndividualTrackingChartDateRanges() {
     try {
     trackingPage.openTrackingFromSidebar();
     trackingPage.openIndividualTrackingPageForAsset(ASSET_NAME);

      Assert.assertTrue(
      trackingPage.isChartCalendarVisible(),
      "Chart calendar button should be visible on Individual Tracking page.");

     for (String rangeLabel : CHART_RANGE_OPTIONS) {
     if (rangeLabel.equals("Custom range")) {
     trackingPage.applyIndividualTrackingChartCustomRange(
     "May", "2025", 5,
     "May", "2025", 26);
     } else {
     trackingPage.applyIndividualTrackingChartPresetRange(rangeLabel);
     if (rangeLabel.equals("Today")) {
     trackingPage.clickChartCalendarButton();
     }
     }
     }

     Assert.assertFalse(
     trackingPage.hasTrackingRequestErrorToast(),
     "Chart date range flow showed an error toast.");
     } catch (Exception e) {
     ScreenshotUtils.captureScreenshot(driver,
     "testIndividualTrackingChartDateRanges");
     Assert.fail("Individual Tracking chart date range flow failed: " +
     e.getMessage(), e);
     }
     }

    @Test(priority = 3, description = "Verify Fill Level Estimation Configuration")
    public void testFillLevelEstimationConfiguration() {
        try {
            System.out.println("[TEST] Starting Fill Level Estimation Configuration Test");

            trackingPage.openTrackingFromSidebar();
            trackingPage.openIndividualTrackingPageForAsset(ASSET_NAME);

            System.out.println("[TEST] Opening Configuration Modal...");
            trackingPage.clickFillLevelConfigIcon();
            ScreenshotUtils.captureScreenshot(driver, "04_config_modal_opened");

            System.out.println("[TEST] Clicking Configure button in modal...");
            trackingPage.clickConfigureInModal();
            ScreenshotUtils.captureScreenshot(driver, "05_configure_asset_modal_opened");

            System.out.println("[TEST] Filling Configuration Details...");
            System.out.println("[TEST] Selected Compactor Type for this run: " + SELECTED_COMPACTOR_TYPE);
            System.out.println("[TEST] Selected Material Type for this run: " + SELECTED_MATERIAL_TYPE);
            trackingPage.configureFillLevelEstimation(
                    SELECTED_COMPACTOR_TYPE, // Compactor Type — rotates each run
                    SELECTED_MATERIAL_TYPE, // Material Type — rotates each run
                    "15", // Haul Debounce Cycle
                    "8" // Fill Level Smoothing Cycle
            );

            System.out.println("[TEST] Clicking Save button...");
            trackingPage.clickSaveFillLevelButton();
            ScreenshotUtils.captureScreenshot(driver, "06_config_saved");
            System.out.println("[TEST] ✓ Configuration saved");

            Assert.assertFalse(
                    trackingPage.hasTrackingRequestErrorToast(),
                    "Configuration flow showed an error toast.");

            System.out.println("[TEST] ✓✓✓ FILL LEVEL CONFIG TEST PASSED!");

        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "FAILURE_fill_level_config");
            Assert.fail("Fill Level Estimation Configuration failed: " + e.getMessage(), e);
        }
    }
}