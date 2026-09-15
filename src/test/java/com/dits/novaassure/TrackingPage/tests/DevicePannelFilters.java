package com.dits.novaassure.TrackingPage.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.TrackingPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class DevicePannelFilters extends BaseTest {

    private TrackingPage trackingPage;

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        trackingPage = new TrackingPage(driver);
        trackingPage.openTrackingFromSidebar();
    }

    @Test(priority = 1, description = "Verify Device Panel Asset Name sort and filter flow on Tracking page")
    public void testDevicePanelAssetNameFilter() {
        List<String> assetNames = List.of("Flake Sorter", "Bin Asset", "North Auger");

        try {
            trackingPage.openTrackingFromSidebar();
            List<String> appliedAssetNames = trackingPage.applyDevicePanelAssetNameFilter(assetNames);

            Assert.assertEquals(
                    appliedAssetNames,
                    assetNames,
                    "Applied Device Panel asset names did not match the requested values.");
            Assert.assertTrue(
                    trackingPage.areAnyDevicePanelAssetsVisible(assetNames),
                    "Filtered Device Panel results did not show any selected asset: " + assetNames);

            System.out.println("[PASS] Device Panel Asset Name filter applied for assets: " + assetNames);
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testDevicePanelAssetNameFilter");
            Assert.fail("Device Panel Asset Name filter flow failed: " + e.getMessage(), e);
        }
    }
}
