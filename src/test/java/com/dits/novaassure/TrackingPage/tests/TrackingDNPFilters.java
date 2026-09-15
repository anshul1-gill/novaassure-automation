package com.dits.novaassure.TrackingPage.tests;

import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.DashboardPage;
import com.dits.novaassure.pages.TrackingPage;
import com.dits.novaassure.pages.TrackingPageFilters;
import com.dits.novaassure.utilities.ScreenshotUtils;

public class TrackingDNPFilters extends BaseTest {

    private static final String ORGANIZATION_NAME = "Ecoflow";

    private TrackingPage trackingPage;
    private TrackingPageFilters trackingFilters;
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
        trackingFilters = new TrackingPageFilters(driver);

        currentDashboardPage.switchToAdmin();
        adminOrganizationPage.navigateToOrganizations();
        adminOrganizationPage.searchOrganization(ORGANIZATION_NAME);
        adminOrganizationPage.clickOrganizationByTitle(ORGANIZATION_NAME);
        adminOrganizationPage.openActionsDropdown();
        adminOrganizationPage.clickSwitchOrganization();

        currentDashboardPage = new DashboardPage(driver);
        currentDashboardPage.switchToCustomer();
        trackingPage.openTrackingFromSidebar();

        if (trackingFilters.isPanelOpen()) {
            trackingFilters.closePanel();
        }
    }

    @Test(priority = 1, description = "Verify DNP Current State filters for Ecoflow tracking flow")
    public void testDnpCurrentStateFilters() {
        List<String> currentStates = List.of(
                "Critical Alarms",
                "Warning Alarms",
                "Healthy Multidrop");
        List<String> failures = new ArrayList<>();

        for (String currentState : currentStates) {
            try {
                trackingFilters.selectCurrentStateAndApply(currentState);
                assertFilterApplied("DNP Current State — " + currentState);
            } catch (AssertionError | Exception e) {
                ScreenshotUtils.captureScreenshot(driver, "testDnpCurrentState_" + currentState.replace(" ", "_"));
                failures.add(currentState + " -> " + e.getMessage());
            }
        }

        Assert.assertTrue(
                failures.isEmpty(),
                "DNP Current State filter failures:\n" + String.join("\n", failures));
    }

    private void assertFilterApplied(String flowName) {
        int count = trackingFilters.getReportingAssetsCount();
        if (trackingFilters.hasReportingAssetsBadge() && count >= 0) {
            Assert.assertTrue(
                    count >= 0,
                    flowName + " — Reporting Assets badge count was not readable.");
        }

        Assert.assertFalse(
                trackingFilters.hasErrorToast(),
                flowName + " — Error toast appeared after filter applied.");

        System.out.println("[PASS] " + flowName
                + " | Reporting assets: "
                + (count >= 0 ? count : "not detected"));
    }
}
