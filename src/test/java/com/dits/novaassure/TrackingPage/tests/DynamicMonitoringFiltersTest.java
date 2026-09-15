package com.dits.novaassure.TrackingPage.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.TrackingPage;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class DynamicMonitoringFiltersTest extends BaseTest {

    private TrackingPage trackingPage;

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        trackingPage = new TrackingPage(driver);
        trackingPage.openTrackingFromSidebar();
    }

    @Test(priority = 1)
    public void testDynamicMonitoringFilters() {
        try {
            trackingPage.applyDynamicMonitoringReceiverBinFillLevel();
            trackingPage.clickDynamicMonitoringRange0To50();
            trackingPage.clickDynamicMonitoringRange51To80();
            trackingPage.clickDynamicMonitoringRange81To100();
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testDynamicMonitoringFilters");
            Assert.fail("Dynamic Monitoring Filters flow failed: " + e.getMessage(), e);
        }
    }

    @Test(priority = 2)
    public void testDynamicMonitoringHaulRequestFilters() {
        try {
            trackingPage.applyDynamicMonitoringReceiverBinHaulRequest();
            trackingPage.clickDynamicMonitoringCompletedRequest();
            trackingPage.clickDynamicMonitoringHaulRequestStatus();
            trackingPage.clickDynamicMonitoringExpiredStatus();
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testDynamicMonitoringHaulRequestFilters");
            Assert.fail("Dynamic Monitoring Haul Request flow failed: " + e.getMessage(), e);
        }
    }

    @Test(priority = 3)
    public void testDynamicMonitoringMaintenanceScheduledFilters() {
        try {
            trackingPage.applyDynamicMonitoringMaintenanceScheduled();
            trackingPage.clickDynamicMonitoringOpenForService();
            trackingPage.clickDynamicMonitoringServiceCompleted();
            trackingPage.clickDynamicMonitoringMaintenanceExpired();
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testDynamicMonitoringMaintenanceScheduledFilters");
            Assert.fail("Dynamic Monitoring Maintenance Scheduled flow failed: " + e.getMessage(), e);
        }
    }
}
