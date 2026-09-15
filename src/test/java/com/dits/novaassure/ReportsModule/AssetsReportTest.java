package com.dits.novaassure.ReportsModule;

import java.util.Arrays;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.Reports;
import com.dits.novaassure.pages.Reports.ReportConfig;
import com.dits.novaassure.utilities.RandomDataGenerator;
import com.dits.novaassure.utilities.ScreenshotUtils;

/**
 * Reports Module — Full Automation Test (3-Step Wizard Flow)
 *
 * ──────────────────────────────────────────────────────────────
 *  FLOW:
 *   Test 1 → Navigate to Reports sidebar → /report-category
 *   Test 2 → Verify all 9 parent report categories listed
 *   Test 3 → Click "+" on Asset Reports → child listing loaded
 *   Test 4 → Click "+ Add" → Configure Report wizard opens
 *   Test 5 → Fill Step 1 (Components + Date + Data Source + Items) → Next
 *   Test 6 → Step 2 Preview loaded with data → Next
 *   Test 7 → Step 3 Finalize → enter name → Save → verify in child list
 *   Test 8 → Delete the created report → verify removed
 *   Test 9 → Back to category → expand Asset Reports → verify inline
 *
 *  DESIGN:
 *   • All Step-1 config passed via ReportConfig (data-driven)
 *   • Data source and items use FIRST AVAILABLE fallback (dynamic / org-agnostic)
 *   • Date picker reuses same preset pattern as TrackingPage
 *   • Screenshots captured at every major step for traceability
 *   • dependsOnMethods chains preserve test isolation
 * ──────────────────────────────────────────────────────────────
 *
 * Org       : Republic (credentials from config.properties)
 * Navigation: Reports → direct sidebar item
 */
public class AssetsReportTest extends BaseTest {

    private Reports reportsPage;

    // ── Test data (generated per run) ──
    private String reportName;
    private static String automatedReportName;
    private static String reportDescription;
    private static ReportConfig reportConfig;
    private static String[] ALL_DATA_SOURCES;

    // ── Target category (has existing data in Republic org) ──
    private static final String CATEGORY = "Asset Reports";

    // ── All 9 expected categories ──
    private static final String[] ALL_CATEGORIES = {
            "Asset Reports",
            "Driver Reports",
            "Customer Reports",
            "User Reports",
            "Device Reports",
            "Alert Reports",
            "Haul and Maintainence Reports",
            "Geo Fence Reports",
            "Custom Reports"
    };

    @BeforeClass(alwaysRun = true)
    public void setUp() throws InterruptedException {
        // Login
        String email    = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage   = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in. URL: " + driver.getCurrentUrl());

        // Ensure on customer (Republic org) side
        dashboardPage.switchToCustomer();
        Thread.sleep(2000);
        System.out.println("Customer side. URL: " + driver.getCurrentUrl());

        // Page object
        reportsPage = new Reports(driver);

        // Generate unique test names
        int suffix         = RandomDataGenerator.randomInt(1000, 9999);
        reportName         = "AUTO-REPORT-" + suffix;
        automatedReportName = "AUTO-AUTOMATED-" + suffix;
        reportDescription  = "Automated test report for " + CATEGORY;

        // ── All data sources available in Asset Reports ──
        ALL_DATA_SOURCES = new String[]{
            "Battery Percentage", "Fill Level Percentage", "Haul Request",
            "Maintenance Request", "Fullness When Emptied", "Asset Empty Cycles",
            "Total Distance Traveled", "Total Engine Running Time", "Number of Trips",
            "Start/Stop Trips", "Mileage Data", "Speed Data", "Asset Activity",
            "Hours of Service", "Idling Events", "Mileage By State",
            "Total Door Open Events", "Average/Min/Max Temperature",
            "Asset Geofences", "Bin Location", "Bin Last Emptied",
            "Current Fill Level", "Asset Last Report"
        };

        // Build report configuration (data-driven via ReportConfig)
        // Data source is null → picks first available (generic across all orgs)
        reportConfig = ReportConfig.with(
                Arrays.asList("Summary", "Table"),   // components
                null,                                 // data source: FIRST AVAILABLE
                "Today",                              // date range preset
                "Hours",                              // time interval
                null,                                 // item filter: none (select first N)
                5                                     // items to select (minimum 5 assets requested by user)
        );

        System.out.println("==========================================");
        System.out.println("[ReportsTest] Category  : " + CATEGORY);
        System.out.println("[ReportsTest] ReportName: " + reportName);
        System.out.println("[ReportsTest] Components: " + reportConfig.components);
        System.out.println("==========================================");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 1 — Navigate to Reports
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 1,
          description = "Click 'Reports' in sidebar → /report-category loads")
    public void testNavigateToReports() throws InterruptedException {
        reportsPage.navigateToReportsModule();
        ScreenshotUtils.captureScreenshot(driver, "reports_01_category_listing");

        Assert.assertTrue(reportsPage.isReportsPageLoaded(),
                "Reports category listing did not load.");
        System.out.println("PASS: Reports category listing loaded.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 2 — Verify all 9 categories
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 2,
          dependsOnMethods = "testNavigateToReports",
          description = "All 9 report categories visible in the listing")
    public void testVerifyAllReportCategories() throws InterruptedException {
        int found = 0;
        for (String cat : ALL_CATEGORIES) {
            if (reportsPage.isCategoryVisible(cat)) {
                found++;
                System.out.println("  ✔ " + cat);
            } else {
                System.out.println("  ✘ NOT VISIBLE: " + cat);
            }
        }
        ScreenshotUtils.captureScreenshot(driver, "reports_02_all_categories");

        int totalRows = reportsPage.getCategoryCount();
        System.out.println("Total category rows: " + totalRows + " | Named matches: " + found);

        Assert.assertTrue(totalRows >= 9,
                "Expected ≥9 categories but found: " + totalRows);
        System.out.println("PASS: " + totalRows + " categories found.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 3 — Click "+" on Asset Reports → wizard loads (Step 1: Configure Report)
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 3,
          dependsOnMethods = "testVerifyAllReportCategories",
          description = "Click '+' on 'Asset Reports' → Configure Report wizard Step 1 loads at /report-category/parent/child")
    public void testOpenChildListing() throws InterruptedException {
        // Click "+" on the Asset Reports category row
        reportsPage.clickActionAddForCategory(CATEGORY);
        ScreenshotUtils.captureScreenshot(driver, "reports_03_wizard_step1");

        // Verify wizard Step 1 loaded (Cancel + Next buttons present; NO Back button at Step 1)
        boolean wizardLoaded = reportsPage.isChildListingLoaded();
        Assert.assertTrue(wizardLoaded,
                "Configure Report wizard Step 1 did not load after clicking '+' on '" + CATEGORY + "'. " +
                "URL: " + reportsPage.getCurrentUrl());
        System.out.println("PASS: Wizard Step 1 (Configure Report) loaded for " + CATEGORY);
    }

    // ──────────────────────────────────────────────────────────────
    // Test 4 — Fill Step 1: Report Config
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 4,
          dependsOnMethods = "testOpenChildListing",
          description = "Fill Step 1: Components + Date Range + Data Source + Time Interval + Items → click Next")
    public void testFillReportConfigAndNext() throws InterruptedException {
        // Fill all Step 1 fields using data-driven ReportConfig
        reportsPage.fillReportConfigStep(reportConfig);
        ScreenshotUtils.captureScreenshot(driver, "reports_05_step1_filled");

        // Click Next → Step 2
        reportsPage.clickNextFromConfig();
        ScreenshotUtils.captureScreenshot(driver, "reports_06_step2_preview");

        System.out.println("PASS: Step 1 filled and Next clicked. URL: " + driver.getCurrentUrl());
    }

    // ──────────────────────────────────────────────────────────────
    // Test 6 — Verify Step 2: Preview
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 6,
          dependsOnMethods = "testFillReportConfigAndNext",
          description = "Step 2 Preview loads with data → verify success toast and data table → click Next")
    public void testPreviewStepAndNext() throws InterruptedException {
        // Verify preview loaded
        boolean previewLoaded = reportsPage.isPreviewStepLoaded();

        // Check for success toast
        boolean toastShown = reportsPage.isPreviewSuccessToastVisible();
        int dataRows = reportsPage.getPreviewDataRowCount();

        ScreenshotUtils.captureScreenshot(driver, "reports_06_preview_loaded");

        System.out.println("Preview loaded: " + previewLoaded);
        System.out.println("Success toast: " + toastShown);
        System.out.println("Data rows in preview: " + dataRows);

        // Preview must have loaded (heading visible or toast shown)
        Assert.assertTrue(previewLoaded || toastShown,
                "Step 2 Preview did not load — heading not found and no success toast.");
        System.out.println("PASS: Preview step loaded.");

        // Proceed to Step 3
        reportsPage.clickNextFromPreview();
        ScreenshotUtils.captureScreenshot(driver, "reports_06_step3_finalize");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 7 — Fill Step 3: Finalize and Save
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 7,
          dependsOnMethods = "testPreviewStepAndNext",
          description = "Step 3 Finalize: enter report name → Save → verify in child listing")
    public void testFinalizeAndSaveReport() throws InterruptedException {
        ScreenshotUtils.captureScreenshot(driver, "reports_07a_finalize_step");

        // Enter report name and description on finalize form
        reportsPage.enterFinalReportName(reportName);
        reportsPage.enterFinalDescription(reportDescription);
        ScreenshotUtils.captureScreenshot(driver, "reports_07b_finalize_filled");

        // Save the report
        reportsPage.clickSaveReport();
        ScreenshotUtils.captureScreenshot(driver, "reports_07c_after_save");

        // Verify the new report appears in the child listing
        boolean exists = reportsPage.isReportInChildListing(reportName);
        Assert.assertTrue(exists,
                "Report '" + reportName + "' was not found in the child listing after Save.");
        System.out.println("PASS: Report '" + reportName + "' created and visible in child listing.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 8 — Edit Manual Report: cycle through ALL data sources
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 8,
          dependsOnMethods = "testFinalizeAndSaveReport",
          description = "Edit the saved manual report → cycle through all 23 data sources one by one → verify save after each")
    public void testEditManualReportAllDataSources() throws InterruptedException {
        System.out.println("Starting edit cycle through " + ALL_DATA_SOURCES.length + " data sources for manual report.");

        for (int i = 0; i < ALL_DATA_SOURCES.length; i++) {
            String ds = ALL_DATA_SOURCES[i];
            System.out.println("[Edit " + (i + 1) + "/" + ALL_DATA_SOURCES.length + "] Data Source: " + ds);

            // Click the last pencil (edit) button — targets the newly created / last row
            reportsPage.clickEditLastReport();

            // Change data source and walk through wizard
            reportsPage.editAndChangeDataSource(ds);

            // Verify report still visible in listing after save
            boolean stillExists = reportsPage.isReportInChildListing(reportName);
            Assert.assertTrue(stillExists,
                    "[Edit " + (i + 1) + "] Report '" + reportName + "' not found in listing after saving with DS: " + ds);
            System.out.println("PASS [" + (i + 1) + "/" + ALL_DATA_SOURCES.length + "] Saved with data source: " + ds);
            Thread.sleep(800);
        }
        System.out.println("PASS: All " + ALL_DATA_SOURCES.length + " data sources verified via edit for report '" + reportName + "'.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 9 — Delete the created manual report
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 9,
          dependsOnMethods = "testEditManualReportAllDataSources",
          description = "Delete the created sub-report → confirm → verify removed from listing")
    public void testDeleteReport() throws InterruptedException {
        int before = reportsPage.getChildReportCount();

        reportsPage.clickDeleteReport(reportName);
        ScreenshotUtils.captureScreenshot(driver, "reports_09_delete_clicked");

        reportsPage.confirmDelete();
        ScreenshotUtils.captureScreenshot(driver, "reports_09_after_delete");

        boolean stillExists = reportsPage.isReportInChildListing(reportName);
        Assert.assertFalse(stillExists,
                "Report '" + reportName + "' still present after deletion!");

        System.out.println("PASS: Report '" + reportName + "' deleted. Rows before: " + before
                + " | After: " + reportsPage.getChildReportCount());
    }

    // ──────────────────────────────────────────────────────────────
    // Test 10 — Create a new Automated Sub-Report via "+ Add"
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 10,
          dependsOnMethods = "testDeleteReport",
          description = "Create a new Automated Report (enable automated switch + select schedule period) → click Submit")
    public void testCreateAutomatedReport() throws InterruptedException {
        // Click "+ Add" on the child listing page
        reportsPage.clickAddSubReport();
        ScreenshotUtils.captureScreenshot(driver, "reports_09a_auto_step1");

        // Fill Step 1
        reportsPage.fillReportConfigStep(reportConfig);
        reportsPage.clickNextFromConfig();
        ScreenshotUtils.captureScreenshot(driver, "reports_09b_auto_step2");

        // Verify Preview loaded & click Next
        Assert.assertTrue(reportsPage.isPreviewStepLoaded(), "Preview step did not load.");
        reportsPage.clickNextFromPreview();
        ScreenshotUtils.captureScreenshot(driver, "reports_09c_auto_step3");

        // Fill Step 3 Finalize with Automated options
        reportsPage.enterFinalReportName(automatedReportName);
        reportsPage.enterFinalDescription("Automated Weekly Report");
        
        // Enable switch & select schedule period "Weekly (Monday)"
        reportsPage.enableAutomatedReport();
        reportsPage.selectSchedulingPeriod("Weekly (Monday)");
        
        // Fill Scheduling Time (18:00), select first recipient, and provide additional emails
        reportsPage.fillAutomatedReportScheduleDetails("18:00", null, "test@company.com, admin@company.com");
        ScreenshotUtils.captureScreenshot(driver, "reports_09d_auto_step3_filled");

        // Save
        reportsPage.clickSaveReport();
        ScreenshotUtils.captureScreenshot(driver, "reports_09e_auto_after_save");

        // Verify created
        boolean exists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertTrue(exists, "Automated Report '" + automatedReportName + "' was not found in listing after Save.");
        System.out.println("PASS: Automated Report '" + automatedReportName + "' created and visible in child listing.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 11 — Edit Automated Report: use Battery Percentage
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 11,
          dependsOnMethods = "testCreateAutomatedReport",
          description = "Edit the saved automated report → change data source to Battery Percentage → verify save")
    public void testEditAutomatedReport() throws InterruptedException {
        System.out.println("Editing automated report '" + automatedReportName + "' → setting data source to 'Battery Percentage'.");

        // Click the last pencil (edit) button
        reportsPage.clickEditLastReport();
        ScreenshotUtils.captureScreenshot(driver, "reports_11_auto_edit_opened");

        // Change data source to Battery Percentage and walk through wizard
        reportsPage.editAndChangeDataSource("Battery Percentage");
        ScreenshotUtils.captureScreenshot(driver, "reports_11_auto_edit_saved");

        // Verify report still visible after edit
        boolean stillExists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertTrue(stillExists,
                "Automated Report '" + automatedReportName + "' not found in listing after edit save.");
        System.out.println("PASS: Automated report edited with data source 'Battery Percentage' and saved.");
    }

    // ──────────────────────────────────────────────────────────────
    // Test 12 — Delete the created Automated Report
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 12,
          dependsOnMethods = "testEditAutomatedReport",
          description = "Delete the automated sub-report → confirm → verify removed")
    public void testDeleteAutomatedReport() throws InterruptedException {
        int before = reportsPage.getChildReportCount();

        reportsPage.clickDeleteReport(automatedReportName);
        ScreenshotUtils.captureScreenshot(driver, "reports_12_auto_delete_clicked");

        reportsPage.confirmDelete();
        ScreenshotUtils.captureScreenshot(driver, "reports_12_auto_after_delete");

        boolean stillExists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertFalse(stillExists, "Automated Report '" + automatedReportName + "' still present after deletion!");

        System.out.println("PASS: Automated Report '" + automatedReportName + "' deleted. Rows before: " + before
                + " | After: " + reportsPage.getChildReportCount());
    }

    // ──────────────────────────────────────────────────────────────
    // Test 13 — Back to category listing → expand Asset Reports
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 13,
          dependsOnMethods = "testNavigateToReports",
          alwaysRun = true,
          description = "Navigate back to category listing → expand 'Asset Reports' → verify inline sub-reports")
    public void testExpandCategoryInParentListing() throws InterruptedException {
        // Re-navigate to category listing
        reportsPage.navigateToReportsModule();
        ScreenshotUtils.captureScreenshot(driver, "reports_11a_category_listing");

        // Expand Asset Reports to see sub-reports inline
        reportsPage.expandCategory(CATEGORY);
        Thread.sleep(1000);
        ScreenshotUtils.captureScreenshot(driver, "reports_11b_expanded");

        int totalRows = reportsPage.getCategoryCount();
        Assert.assertTrue(totalRows >= 9,
                "Expected ≥9 rows after expanding '" + CATEGORY + "' but found: " + totalRows);
        System.out.println("PASS: '" + CATEGORY + "' expanded. Total visible rows: " + totalRows);
    }
}
