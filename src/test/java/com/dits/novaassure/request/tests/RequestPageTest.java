package com.dits.novaassure.request.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.jira.JiraIssue;
import com.dits.novaassure.pages.RequestPage;

/**
 * Optimised Request module test suite – Admin side.
 *
 * <h3>Execution sequence (strictly ordered via {@code dependsOnMethods})</h3>
 * <pre>
 * ── Navigation (once, no extra reloads) ──────────────────────────────────────
 *  1. verifyRequestPageLoads           – page structure check after setUp
 *
 * ── HAUL full lifecycle ───────────────────────────────────────────────────────
 *  2. verifyHaulTableHasRows           – baseline: at least 1 row exists
 *  3. submitHaulRequestEndToEnd        – (+) → asset → notify user → Submit
 *  4. changeHaulStatusToCanceled       – PENDING chip → CANCELED (depends on #3)
 *  5. submitSecondHaulRequest          – create another PENDING row
 *  6. changeHaulStatusToCompleted      – PENDING chip → COMPLETED (depends on #5)
 *
 * ── MAINTENANCE full lifecycle ────────────────────────────────────────────────
 *  7. verifyMaintenanceTableHasRows    – baseline (depends on HAUL flow done)
 *  8. submitMaintenanceRequestEndToEnd – (+) → asset → notify user → Submit
 *  9. changeMaintenanceStatusToCanceled– PENDING chip → CANCELED (depends on #8)
 *
 * ── Negative checks ───────────────────────────────────────────────────────────
 * 10. verifySubmitWithoutAssetIsBlocked – submit with no asset = validation / error
 * </pre>
 *
 * <h3>No redundant page navigations</h3>
 * <p>The {@code setUp} method opens the Request page once.  Individual tests do
 * <em>not</em> call {@code navigateToRequestPage()} – they rely on the state left
 * by the previous test in the chain.
 */
@JiraIssue("NOV-1960")
public class RequestPageTest extends BaseTest {

    private RequestPage requestPage;
    private String selectedHaulAsset;
    private String selectedMaintenanceAsset;

    // ── Known dev-environment data ────────────────────────────────────────────

    /**
     * Prioritised list of asset names (matched by {@code aria-label} on the
     * dropdown {@code <li>} element).
     *
     * <p>XPath: {@code //li[@aria-label='Sonar test']}
     *
     * <p>The test picks the first name found in the panel; add more names as
     * the dev dataset grows.
     */
    private static final List<String> ASSET_NAMES = List.of(
            "Sonar test",
            "radar 1"
    );

    /**
     * User(s) to select in the Notify User(s) multi-select.
     *
     * <p>XPath: {@code //span[@class='ng-star-inserted'][normalize-space()='Anshul Gill']}
     */
    private static final List<String> NOTIFY_USERS = List.of("Anshul Gill");
 
    /** Preferred Maintenance Types to select. */
    private static final List<String> MAINTENANCE_TYPES = List.of(
            "Preventative Maintenance",
            "Repair",
            "Inspection"
    );

    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Login, wait for the dashboard, then open the Request page via the sidebar.
     * The page is opened exactly once – all tests below reuse the already-open page.
     */
    @BeforeClass
    public void setUp() throws InterruptedException {
        String email    = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        elementUtils.waitForDocumentReady();

        requestPage = new RequestPage(driver);
        requestPage.openRequestPageFromSidebar();   // ← single navigation
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 1 – PAGE STRUCTURE (no navigation, page is already open from setUp)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Verifies the Request page loaded correctly: URL, both section headings visible,
     * no error toast.
     */
    @Test(priority = 1,
          testName  = "verifyRequestPageLoads",
          description = "After setUp the URL must contain '/request', both HAUL and "
                      + "MAINTENANCE sections must be visible, and no error toast shown.")
    public void verifyRequestPageLoads() {
        Assert.assertTrue(requestPage.isOnRequestPage(),
                "URL should contain '/request'. Actual: " + driver.getCurrentUrl());
        Assert.assertTrue(requestPage.isHaulSectionVisible(),
                "HAUL section heading must be visible.");
        Assert.assertTrue(requestPage.isMaintenanceSectionVisible(),
                "MAINTENANCE section heading must be visible.");
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast should appear on initial page load.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 2 – HAUL TABLE BASELINE
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Asserts the HAUL table has at least one row and all status chips are
     * from the allowed set (PENDING / COMPLETED / CANCELED / EXPIRED).
     */
    @Test(priority = 2,
          testName  = "verifyHaulTableHasRows",
          description = "HAUL table must have at least 1 row and valid status chip values.",
          dependsOnMethods = "verifyRequestPageLoads")
    public void verifyHaulTableHasRows() {
        int rows = requestPage.getHaulRowCount();
        Assert.assertTrue(rows > 0,
                "HAUL table should have at least 1 row. Found: " + rows);

        List<String> statuses = requestPage.getHaulStatusValues();
        System.out.println("[HAUL] Status chips found: " + statuses);

        List<String> allowed = List.of("PENDING", "COMPLETED", "CANCELED", "EXPIRED");
        for (String s : statuses) {
            Assert.assertTrue(allowed.contains(s),
                    "Unexpected HAUL status value: '" + s + "'");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 3 – HAUL ADD REQUEST  (creates the PENDING row used by test #4)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Full HAUL add-request flow (Admin side):
     * <ol>
     *   <li>Click the HAUL (+) button – Type is pre-set to "Haul" and disabled</li>
     *   <li>Open Asset dropdown ({@code //div[contains(text(),'Select asset')]}) and
     *       select the first matching asset from {@link #ASSET_NAMES}
     *       ({@code //li[@aria-label='Sonar test']})</li>
     *   <li>Open Notify User(s) multi-select
     *       ({@code //div[@class='p-multiselect-label p-placeholder']}) and select
     *       each user ({@code //span[@class='ng-star-inserted'][normalize-space()='Anshul Gill']})</li>
     *   <li>Click Submit – assert no error toast</li>
     * </ol>
     */
    @Test(priority = 3,
          testName  = "submitHaulRequestEndToEnd",
          description = "HAUL add-request: click (+) → select asset from list → "
                      + "select notify user(s) → submit → no error toast.",
          dependsOnMethods = "verifyHaulTableHasRows")
    public void submitHaulRequestEndToEnd() throws InterruptedException {
        // Open the HAUL modal – Type is auto-set to Haul and disabled
        requestPage.clickAddHaulRequest();
        Assert.assertTrue(requestPage.isRequestModalOpen(),
                "Add-Request modal should open after clicking HAUL (+).");

        // Asset
        selectedHaulAsset = requestPage.selectAssetFromList(ASSET_NAMES);
        System.out.println("[HAUL Add] Asset selected: " + selectedHaulAsset);
        Assert.assertNotNull(selectedHaulAsset,
                "An asset from " + ASSET_NAMES + " must be available in the dropdown.");

        // Notify User(s)
        requestPage.selectNotifyUsers(NOTIFY_USERS);
        System.out.println("[HAUL Add] Notify users: " + NOTIFY_USERS);

        // Submit
        requestPage.submitRequestModal();
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after submitting a valid HAUL request.");
        System.out.println("[HAUL Add] Request submitted successfully.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 4 – HAUL STATUS → CANCELED  (uses the PENDING row created by test #3)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Clicks the PENDING chip on the most recent HAUL row for the selected asset
     * and changes it to CANCELED.
     *
     * <p>Flow: PENDING chip click → status overlay → select CANCELED →
     * confirm dialog (if shown) → assert row shows CANCELED and no error toast.
     */
    @Test(priority = 4,
          testName  = "changeHaulStatusToCanceled",
          description = "HAUL status lifecycle – PENDING chip → CANCELED. "
                      + "No error toast; row must reflect CANCELED.",
          dependsOnMethods = "submitHaulRequestEndToEnd")
    public void changeHaulStatusToCanceled() throws InterruptedException {
        Assert.assertNotNull(selectedHaulAsset, "No haul asset was selected in the previous test.");
        requestPage.changeHaulRequestStatus(selectedHaulAsset, "CANCELED");
 
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after changing HAUL status to CANCELED.");
        Assert.assertTrue(requestPage.isHaulRequestVisibleWithStatus(selectedHaulAsset, "CANCELED"),
                "HAUL row for '" + selectedHaulAsset + "' should show CANCELED.");
        System.out.println("[HAUL Status] " + selectedHaulAsset + " → CANCELED ✔");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 5 – HAUL ADD REQUEST (second)  (creates fresh PENDING used by test #6)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Creates a second HAUL request so we have a fresh PENDING row to change
     * to COMPLETED in the next test.
     */
    @Test(priority = 5,
          testName  = "submitSecondHaulRequest",
          description = "Create a second HAUL request to produce a fresh PENDING row "
                      + "for the COMPLETED status-change test.",
          dependsOnMethods = "changeHaulStatusToCanceled")
    public void submitSecondHaulRequest() throws InterruptedException {
        requestPage.clickAddHaulRequest();
        Assert.assertTrue(requestPage.isRequestModalOpen(),
                "Add-Request modal should open (second HAUL request).");

        selectedHaulAsset = requestPage.selectAssetFromList(ASSET_NAMES);
        System.out.println("[HAUL Add 2] Asset selected: " + selectedHaulAsset);
        Assert.assertNotNull(selectedHaulAsset, "Asset must be available for second HAUL request.");

        requestPage.selectNotifyUsers(NOTIFY_USERS);
        requestPage.submitRequestModal();

        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after submitting the second HAUL request.");
        System.out.println("[HAUL Add 2] Second request submitted successfully.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 6 – HAUL STATUS → COMPLETED  (uses the PENDING row created by test #5)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Changes the fresh PENDING HAUL row (created in test #5) to COMPLETED.
     * This completes the full HAUL lifecycle before MAINTENANCE tests begin.
     */
    @Test(priority = 6,
          testName  = "changeHaulStatusToCompleted",
          description = "HAUL status lifecycle – PENDING chip → COMPLETED. "
                      + "No error toast; row must reflect COMPLETED.",
          dependsOnMethods = "submitSecondHaulRequest")
    public void changeHaulStatusToCompleted() throws InterruptedException {
        Assert.assertNotNull(selectedHaulAsset, "No haul asset was selected in the previous test.");
        requestPage.changeHaulRequestStatus(selectedHaulAsset, "COMPLETED");
 
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after changing HAUL status to COMPLETED.");
        Assert.assertTrue(requestPage.isHaulRequestVisibleWithStatus(selectedHaulAsset, "COMPLETED"),
                "HAUL row for '" + selectedHaulAsset + "' should show COMPLETED.");
        System.out.println("[HAUL Status] " + selectedHaulAsset + " → COMPLETED ✔");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 7 – MAINTENANCE TABLE BASELINE  (starts only after HAUL flow is done)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Asserts the MAINTENANCE table has at least one row.
     * Status chip check is informational (soft) – the dev env may have zero chips
     * before any maintenance request is created.
     *
     * <p>Depends on the completed HAUL lifecycle ({@code changeHaulStatusToCompleted}).
     */
    @Test(priority = 7,
          testName  = "verifyMaintenanceTableHasRows",
          description = "MAINTENANCE table must have at least 1 row (runs after full HAUL lifecycle).",
          dependsOnMethods = "changeHaulStatusToCompleted")
    public void verifyMaintenanceTableHasRows() {
        int rows = requestPage.getMaintenanceRowCount();
        Assert.assertTrue(rows > 0,
                "MAINTENANCE table should have at least 1 row. Found: " + rows);

        // Informational – do not fail if section has no chips yet
        List<String> statuses = requestPage.getMaintenanceStatusValues();
        System.out.println("[MAINTENANCE] Status chips found: " + statuses);

        List<String> allowed = List.of("PENDING", "COMPLETED", "CANCELED", "EXPIRED");
        for (String s : statuses) {
            Assert.assertTrue(allowed.contains(s),
                    "Unexpected MAINTENANCE status value: '" + s + "'");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 8 – MAINTENANCE ADD REQUEST  (creates PENDING row used by test #9)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Full MAINTENANCE add-request flow (mirrors the HAUL flow but uses the
     * MAINTENANCE (+) button – Type is pre-set to "Maintenance" and disabled).
     */
    @Test(priority = 8,
          testName  = "submitMaintenanceRequestEndToEnd",
          description = "MAINTENANCE add-request: click (+) → select asset → "
                      + "select notify user(s) → submit → no error toast.",
          dependsOnMethods = "verifyMaintenanceTableHasRows")
    public void submitMaintenanceRequestEndToEnd() throws InterruptedException {
        // Open the MAINTENANCE modal
        requestPage.clickAddMaintenanceRequest();
        Assert.assertTrue(requestPage.isRequestModalOpen(),
                "Add-Request modal should open after clicking MAINTENANCE (+).");

        // Asset
        selectedMaintenanceAsset = requestPage.selectAssetFromList(ASSET_NAMES);
        System.out.println("[MAINTENANCE Add] Asset selected: " + selectedMaintenanceAsset);
        Assert.assertNotNull(selectedMaintenanceAsset,
                "An asset from " + ASSET_NAMES + " must be available in the dropdown.");

        // Maintenance Type
        String selectedType = requestPage.selectMaintenanceType(MAINTENANCE_TYPES);
        System.out.println("[MAINTENANCE Add] Maintenance Type selected: " + selectedType);
        Assert.assertNotNull(selectedType, "A maintenance type must be selected.");

        // Notify User(s)
        requestPage.selectNotifyUsers(NOTIFY_USERS);
        System.out.println("[MAINTENANCE Add] Notify users: " + NOTIFY_USERS);

        // Submit
        requestPage.submitRequestModal();
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after submitting a valid MAINTENANCE request.");
        System.out.println("[MAINTENANCE Add] Request submitted successfully.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 9 – MAINTENANCE STATUS → CANCELED
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Changes the fresh PENDING MAINTENANCE row (created in test #8) to CANCELED.
     */
    @Test(priority = 9,
          testName  = "changeMaintenanceStatusToCanceled",
          description = "MAINTENANCE status lifecycle – PENDING chip → CANCELED. "
                      + "No error toast; row must reflect CANCELED.",
          dependsOnMethods = "submitMaintenanceRequestEndToEnd")
    public void changeMaintenanceStatusToCanceled() throws InterruptedException {
        Assert.assertNotNull(selectedMaintenanceAsset, "No maintenance asset was selected in the previous test.");
        requestPage.changeMaintenanceRequestStatus(selectedMaintenanceAsset, "CANCELED");
 
        Assert.assertFalse(requestPage.hasErrorToast(),
                "No error toast after changing MAINTENANCE status to CANCELED.");
        Assert.assertTrue(requestPage.isMaintenanceRequestVisibleWithStatus(selectedMaintenanceAsset, "CANCELED"),
                "MAINTENANCE row for '" + selectedMaintenanceAsset + "' should show CANCELED.");
        System.out.println("[MAINTENANCE Status] " + selectedMaintenanceAsset + " → CANCELED ✔");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 10 – NEGATIVE: submit without selecting an asset
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Submitting the Add-Request modal without selecting an Asset must either
     * keep the modal open (inline validation) or show an error toast.
     * Either outcome is acceptable; a silent success is not.
     */
    @Test(priority = 10,
          testName  = "verifySubmitWithoutAssetIsBlocked",
          description = "Submitting the HAUL modal with no asset selected must "
                      + "keep the modal open OR show a validation / error toast.",
          dependsOnMethods = "changeMaintenanceStatusToCanceled")
    public void verifySubmitWithoutAssetIsBlocked() throws InterruptedException {
        requestPage.clickAddHaulRequest();
        Assert.assertTrue(requestPage.isRequestModalOpen(),
                "Modal should open for the negative test.");

        // Submit immediately without selecting an asset
        requestPage.submitRequestModal();

        boolean modalStillOpen = requestPage.isRequestModalOpen();
        boolean errorToastShown = requestPage.hasErrorToast();

        Assert.assertTrue(modalStillOpen || errorToastShown,
                "Submitting without an asset should be blocked (modal stays open or error toast appears).");

        if (modalStillOpen) {
            requestPage.closeRequestModal();
        }
        System.out.println("[Negative] Submit-without-asset blocked: modalOpen=" + modalStillOpen
                + ", errorToast=" + errorToastShown);
    }
}
