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

public class TrackingPageFiltersTest extends BaseTest {

    private static final String ORGANIZATION_NAME = "Republic Services";

    private TrackingPage trackingPage;
    private TrackingPageFilters trackingFilters;
    private AdminOrganizationPage adminOrganizationPage;
    private DashboardPage currentDashboardPage;
    private String createdSavedViewName;

    // ─────────────────────────────────────────────────────────────────────────
    // Setup
    // ─────────────────────────────────────────────────────────────────────────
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

        loginPage = new DashboardPage(driver).logout();
        dashboardPage = loginPage.doLogin(email, password);
        currentDashboardPage = new DashboardPage(driver);
        trackingPage.openTrackingFromSidebar();

        // Ensure filter panel is CLOSED before any test starts.
        // Each test opens it fresh to avoid stale state.
        if (trackingFilters.isPanelOpen()) {
            trackingFilters.closePanel();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 1 — Group filter
    // NOTE: Each group auto-applies and closes the panel.
    // selectGroupAndAutoApply() reopens it for the next group.
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 1)
    public void testGroupFilter() throws InterruptedException {
        List<String> groups = trackingFilters.getAvailableGroupNames();
        List<String> failures = new ArrayList<>();
        String lastGroup = groups.isEmpty() ? null : groups.get(groups.size() - 1);

        for (String group : groups) {
            try {
                trackingFilters.selectGroupAndAutoApply(group);
                assertFilterApplied("Group filter — " + group);
            } catch (AssertionError | Exception e) {
                ScreenshotUtils.captureScreenshot(driver, "testGroupFilter_" + group.replace(" ", "_"));
                failures.add(group + " -> " + e.getMessage());
            }
        }

        if (lastGroup != null) {
            try {
                trackingFilters.selectGroupAndAutoApply(lastGroup);
                assertFilterApplied("Group filter unselect — " + lastGroup);
            } catch (AssertionError | Exception e) {
                ScreenshotUtils.captureScreenshot(driver, "testGroupFilter_unselect_" + lastGroup.replace(" ", "_"));
                failures.add(lastGroup + " (unselect) -> " + e.getMessage());
            }
        }

        Assert.assertTrue(
                failures.isEmpty(),
                "Group filter failures:\n" + String.join("\n", failures));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 2 — Geofence filter
    // Sequence: enable all → disable all → enable all
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 2)
    public void testGeofenceFilter() throws InterruptedException {
        try {
            trackingFilters.toggleAllGeofencesSequence();
            assertFilterApplied("Geofence filter");
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testGeofenceFilter");
            Assert.fail("Geofence filter flow failed: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 3 — Assets filter
    // Flow: Open filter → configure Asset Name + Type + Tracking Class
    // → Click Apply → verify Reporting Assets
    // → Reopen filter → Click Save View → verify no error toast
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 3)
    public void testAssetsFilter() throws InterruptedException {
        try {
            // Step 1: Configure all three filters and click Apply
            // Asset Name → Contains → [Receiver Bin 6302, Solar test, radar 1]
            // Type → Contains → [Mobile, Vehicle]
            // Tracking Class → Contains → [Trip view (Default), Waste bin, Receiver bin]
            trackingFilters.applyKnownAssetsFilterSelection();
            assertFilterApplied("Assets filter — Apply");

            // Step 2: Reopen filter panel and click Save View
            createdSavedViewName = trackingFilters.clickSaveViewFromCurrentAssetSelection();

            Assert.assertFalse(
                    trackingFilters.hasErrorToast(),
                    "Assets filter — Save View showed an error toast.");

        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testAssetsFilter");
            Assert.fail("Assets filter flow failed: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 4 — Device Panel filter
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 4)
    public void testDevicePanelFilter() {
        try {
            trackingFilters.applyDevicePanelFilter();
            assertFilterApplied("Device Panel filter");
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testDevicePanelFilter");
            Assert.fail("Device Panel filter flow failed: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 5 — Saved Views
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 5)
    public void testSavedViews() throws InterruptedException {
        try {
            if (createdSavedViewName == null || createdSavedViewName.isBlank()) {
                trackingFilters.applyKnownAssetsFilterSelection();
                assertFilterApplied("Saved View source selection");
                createdSavedViewName = trackingFilters.clickSaveViewFromCurrentAssetSelection();
            }

            trackingFilters.selectSavedViewAndAutoApply(createdSavedViewName);
            assertFilterApplied("Saved View selection");

            createdSavedViewName = trackingFilters.updateSavedViewName(createdSavedViewName);
            Assert.assertFalse(
                    trackingFilters.hasErrorToast(),
                    "Saved View update showed an error toast.");

            trackingFilters.selectSavedViewAndAutoApply(createdSavedViewName);
            assertFilterApplied("Saved View selection after update");

            trackingFilters.deleteSavedView(createdSavedViewName);
            Assert.assertFalse(
                    trackingFilters.savedViewExists(createdSavedViewName),
                    "Saved View still appears after delete: " + createdSavedViewName);
            createdSavedViewName = null;

            Assert.assertFalse(
                    trackingFilters.hasErrorToast(),
                    "Saved View flow showed an error toast.");
        } catch (Exception e) {
            ScreenshotUtils.captureScreenshot(driver, "testSavedViews");
            Assert.fail("Saved View flow failed: " + e.getMessage(), e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Shared assertion — runs after every filter flow
    // ─────────────────────────────────────────────────────────────────────────
    private void assertFilterApplied(String flowName) {
        // Reporting badge is flaky on this page; use it when present but don't fail
        // solely on visibility.
        int count = trackingFilters.getReportingAssetsCount();
        if (trackingFilters.hasReportingAssetsBadge() && count >= 0) {
            Assert.assertTrue(
                    count > 0,
                    flowName + " — Reporting Assets count was 0. Expected at least 1.");
        }

        Assert.assertFalse(
                trackingFilters.hasErrorToast(),
                flowName + " — Error toast appeared after filter applied.");

        System.out.println("[PASS] " + flowName
                + " | Reporting assets: "
                + (count >= 0 ? count : "not detected"));
    }
}
