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
 * Custom Reports Module — Full Automation Test (3-Step Wizard Flow)
 */
public class CustomReportsTest extends BaseTest {

    private Reports reportsPage;

    // ── Test data (generated per run) ──
    private String reportName;
    private static String automatedReportName;
    private static String reportDescription;
    private static ReportConfig reportConfig;

    // ── Target category ──
    private static final String CATEGORY = "Custom Reports";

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
        reportName         = "AUTO-CUSTOM-REPORT-" + suffix;
        automatedReportName = "AUTO-CUSTOM-AUTO-" + suffix;
        reportDescription  = "Automated test report for " + CATEGORY;

        // Build report configuration
        reportConfig = ReportConfig.with(
                Arrays.asList("Table"),               // components (Table is usually available for custom)
                null,                                 // data source: N/A for custom reports
                "Today",                              // date range preset
                "Hours",                              // time interval
                null,                                 // item filter
                5                                     // items to select from each dropdown
        );

        System.out.println("==========================================");
        System.out.println("[CustomReportsTest] Category  : " + CATEGORY);
        System.out.println("[CustomReportsTest] ReportName: " + reportName);
        System.out.println("==========================================");
    }

    @Test(priority = 1, description = "Click 'Reports' in sidebar")
    public void testNavigateToReports() throws InterruptedException {
        reportsPage.navigateToReportsModule();
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_01_listing");

        Assert.assertTrue(reportsPage.isReportsPageLoaded(), "Reports category listing did not load.");
        System.out.println("PASS: Reports category listing loaded.");
    }

    @Test(priority = 2, dependsOnMethods = "testNavigateToReports", description = "Verify categories")
    public void testVerifyAllReportCategories() throws InterruptedException {
        int found = 0;
        for (String cat : ALL_CATEGORIES) {
            if (reportsPage.isCategoryVisible(cat)) found++;
        }

        ScreenshotUtils.captureScreenshot(driver, "custom_reports_02_categories");

        int totalRows = reportsPage.getCategoryCount();
        Assert.assertTrue(totalRows >= 9, "Expected ≥9 categories but found: " + totalRows);
        System.out.println("PASS: " + totalRows + " categories found.");
    }

    @Test(priority = 3, dependsOnMethods = "testVerifyAllReportCategories", description = "Click '+' on Custom Reports")
    public void testOpenChildListing() throws InterruptedException {
        reportsPage.clickActionAddForCategory(CATEGORY);
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_03_wizard_step1");

        Assert.assertTrue(reportsPage.isChildListingLoaded(), "Wizard Step 1 did not load.");
        System.out.println("PASS: Wizard Step 1 loaded for " + CATEGORY);
    }

    @Test(priority = 4, dependsOnMethods = "testOpenChildListing", description = "Fill Step 1")
    public void testFillReportConfigAndNext() throws InterruptedException {
        reportsPage.fillCustomReportConfigStep(reportConfig);
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_04_step1_filled");

        reportsPage.clickNextFromConfig();
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_05_step2_preview");

        System.out.println("PASS: Step 1 filled and Next clicked.");
    }

    @Test(priority = 5, dependsOnMethods = "testFillReportConfigAndNext", description = "Verify Preview")
    public void testPreviewStepAndNext() throws InterruptedException {
        boolean previewLoaded = reportsPage.isPreviewStepLoaded();
        boolean toastShown = reportsPage.isPreviewSuccessToastVisible();
        Assert.assertTrue(previewLoaded || toastShown, "Preview did not load.");

        reportsPage.clickNextFromPreview();
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_06_step3");
        System.out.println("PASS: Preview step loaded.");
    }

    @Test(priority = 6, dependsOnMethods = "testPreviewStepAndNext", description = "Finalize and Save")
    public void testFinalizeAndSaveReport() throws InterruptedException {
        reportsPage.enterFinalReportName(reportName);
        reportsPage.enterFinalDescription(reportDescription);

        reportsPage.clickSaveReport();
        ScreenshotUtils.captureScreenshot(driver, "custom_reports_07_saved");

        boolean exists = reportsPage.isReportInChildListing(reportName);
        Assert.assertTrue(exists, "Report '" + reportName + "' not found.");
        System.out.println("PASS: Report '" + reportName + "' created.");
    }

    @Test(priority = 7, dependsOnMethods = "testFinalizeAndSaveReport", description = "Edit cycle")
    public void testEditManualReport() throws InterruptedException {
        reportsPage.clickEditLastReport();

        // For Custom Reports, there's no single Data Source to change.
        // We will just change the Date Range to "Yesterday" and save it.
        reportsPage.selectDateRangePreset("Yesterday");
        Thread.sleep(500);
        reportsPage.clickNextFromConfig();
        Thread.sleep(1500);
        reportsPage.clickNextFromPreview();
        Thread.sleep(1000);
        reportsPage.clickSaveReport();

        boolean stillExists = reportsPage.isReportInChildListing(reportName);
        Assert.assertTrue(stillExists, "Report missing after saving edit");
        System.out.println("PASS: Edited Custom Report and saved successfully.");
    }

    @Test(priority = 8, dependsOnMethods = "testEditManualReport", description = "Delete manual report")
    public void testDeleteReport() throws InterruptedException {
        reportsPage.clickDeleteReport(reportName);
        reportsPage.confirmDelete();

        boolean stillExists = reportsPage.isReportInChildListing(reportName);
        Assert.assertFalse(stillExists, "Report still present!");
        System.out.println("PASS: Report '" + reportName + "' deleted.");
    }

    @Test(priority = 9, dependsOnMethods = "testDeleteReport", description = "Create Automated Report")
    public void testCreateAutomatedReport() throws InterruptedException {
        reportsPage.clickAddSubReport();

        reportsPage.fillCustomReportConfigStep(reportConfig);
        reportsPage.clickNextFromConfig();
        Assert.assertTrue(reportsPage.isPreviewStepLoaded(), "Preview step did not load.");

        reportsPage.clickNextFromPreview();

        reportsPage.enterFinalReportName(automatedReportName);
        reportsPage.enterFinalDescription("Automated Custom Report");

        reportsPage.enableAutomatedReport();
        reportsPage.selectSchedulingPeriod("Weekly (Monday)");
        reportsPage.fillAutomatedReportScheduleDetails("18:00", null, "test@company.com");

        reportsPage.clickSaveReport();

        boolean exists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertTrue(exists, "Automated Report not found.");
        System.out.println("PASS: Automated Report '" + automatedReportName + "' created.");
    }

    @Test(priority = 10, dependsOnMethods = "testCreateAutomatedReport", description = "Edit Automated Report")
    public void testEditAutomatedReport() throws InterruptedException {
        reportsPage.clickEditLastReport();

        reportsPage.selectDateRangePreset("Yesterday");
        Thread.sleep(500);
        reportsPage.clickNextFromConfig();
        Thread.sleep(1500);
        reportsPage.clickNextFromPreview();
        Thread.sleep(1000);
        reportsPage.clickSaveReport();

        boolean stillExists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertTrue(stillExists, "Automated Report not found after edit.");
        System.out.println("PASS: Automated report edited.");
    }

    @Test(priority = 11, dependsOnMethods = "testEditAutomatedReport", description = "Delete Automated Report")
    public void testDeleteAutomatedReport() throws InterruptedException {
        reportsPage.clickDeleteReport(automatedReportName);
        reportsPage.confirmDelete();

        boolean stillExists = reportsPage.isReportInChildListing(automatedReportName);
        Assert.assertFalse(stillExists, "Automated Report still present!");
        System.out.println("PASS: Automated Report '" + automatedReportName + "' deleted.");
    }

    @Test(priority = 12, dependsOnMethods = "testNavigateToReports", alwaysRun = true, description = "Expand category")
    public void testExpandCategoryInParentListing() throws InterruptedException {
        reportsPage.navigateToReportsModule();
        reportsPage.expandCategory(CATEGORY);
        Thread.sleep(1000);
        System.out.println("PASS: '" + CATEGORY + "' expanded.");
    }
}
