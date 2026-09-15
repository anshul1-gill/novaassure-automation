package com.dits.novaassure.organization.revamp;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPageAngular;

/**
 * Organization Listing Page Tests (Angular Revamp)
 *
 * Covers:
 *   Search Functionality (exact title, partial title, junk data, clear)
 *   Toggle Activate/Deactivate with PrimeNG confirmation dialog
 *
 * Pre-condition: Logged in as Admin, navigated to Organizations Revamp.
 */
public class OrganizationListingAngularTest extends BaseTest {

    private AdminOrganizationPageAngular adminOrgPage;

    private String firstOrgTitle;
    private String partialTitle;
    private int initialRowCount;
    private String initialToggleClass;

    @BeforeClass
    public void setUp() throws InterruptedException {
        // 1. Login
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

        // 2. Switch to Admin
        dashboardPage.switchToAdmin();
        Thread.sleep(2000);

        adminOrgPage = new AdminOrganizationPageAngular(driver);

        // 3. Navigate to Organizations Revamp
        adminOrgPage.navigateToOrganizations();

        // 4. Capture dynamic data from the table
        initialRowCount = adminOrgPage.getVisibleRowCount();
        firstOrgTitle = adminOrgPage.getFirstOrgTitleText();
        partialTitle = firstOrgTitle.length() >= 4
            ? firstOrgTitle.substring(0, 4) : firstOrgTitle;

        System.out.println("======= LISTING PAGE (ANGULAR) SETUP =======");
        System.out.println("URL          : " + driver.getCurrentUrl());
        System.out.println("Row count    : " + initialRowCount);
        System.out.println("1st org title: " + firstOrgTitle);
        System.out.println("Partial term : " + partialTitle);
        System.out.println("=============================================");
    }

    // ══════════════════════════════════════════════════════════════
    //  SEARCH FUNCTIONALITY
    // ══════════════════════════════════════════════════════════════

    @Test(priority = 1, description = "Verify search box is visible on listing page")
    public void verifySearchBoxIsVisible() {
        Assert.assertTrue(adminOrgPage.isSearchBoxDisplayed(),
            "Search box should be visible on the organizations listing page");
        System.out.println("PASS — Search box is visible");
    }

    @Test(priority = 2, dependsOnMethods = "verifySearchBoxIsVisible",
          description = "Search org by exact title from listing")
    public void verifySearchByExactTitle() throws InterruptedException {
        System.out.println("Searching with exact title: '" + firstOrgTitle + "'");
        adminOrgPage.searchOrganization(firstOrgTitle);

        int filteredCount = adminOrgPage.getVisibleRowCount();
        System.out.println("Results for '" + firstOrgTitle + "': " + filteredCount);

        Assert.assertTrue(filteredCount > 0,
            "Search for '" + firstOrgTitle + "' should return at least one result");
        Assert.assertTrue(filteredCount <= initialRowCount,
            "Filtered count (" + filteredCount + ") should be <= initial (" + initialRowCount + ")");
        Assert.assertTrue(adminOrgPage.isOrgVisibleInTable(firstOrgTitle),
            "The searched org '" + firstOrgTitle + "' should be visible in filtered results");

        adminOrgPage.clearSearch();
        System.out.println("PASS — Exact title search works with data from listing");
    }

    @Test(priority = 3, dependsOnMethods = "verifySearchBoxIsVisible",
          description = "Search org by partial title from listing")
    public void verifySearchByPartialTitle() throws InterruptedException {
        System.out.println("Searching with partial title: '" + partialTitle + "'");
        adminOrgPage.searchOrganization(partialTitle);

        int filteredCount = adminOrgPage.getVisibleRowCount();
        System.out.println("Results for partial '" + partialTitle + "': " + filteredCount);

        Assert.assertTrue(filteredCount > 0,
            "Partial search '" + partialTitle + "' should return at least one result");

        adminOrgPage.clearSearch();
        System.out.println("PASS — Partial title search works");
    }

    @Test(priority = 4, dependsOnMethods = "verifySearchBoxIsVisible",
          description = "Search with junk data, verify no results, then clear")
    public void verifySearchWithJunkData() throws InterruptedException {
        String junkData = "@#$%&";
        System.out.println("Searching with junk data: '" + junkData + "'");
        adminOrgPage.searchOrganization(junkData);

        int filteredCount = adminOrgPage.getVisibleRowCount();
        System.out.println("Results for junk '" + junkData + "': " + filteredCount);

        Assert.assertEquals(filteredCount, 0,
            "Search for junk data '" + junkData + "' should return 0 results");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("organization"),
            "Should still be on organizations page after junk search. URL: " + currentUrl);

        adminOrgPage.clearSearch();
        int restoredCount = adminOrgPage.getVisibleRowCount();
        System.out.println("Row count after clearing junk search: " + restoredCount);

        Assert.assertTrue(restoredCount > 0,
            "Full list should be restored after clearing search");

        System.out.println("PASS — Junk search returns no results, clear restores list");
    }

    // ══════════════════════════════════════════════════════════════
    //  TOGGLE ACTIVATE/DEACTIVATE
    // ══════════════════════════════════════════════════════════════

    @Test(priority = 5, description = "Verify toggle icon is visible for each org")
    public void verifyToggleIconVisible() {
        if (!adminOrgPage.isToggleIconDisplayed()) {
            System.out.println("ERROR: Toggle icon not found! Dumping HTML for first row...");
            try {
                String html = driver.findElement(org.openqa.selenium.By.xpath("//tbody[contains(@class,'p-datatable-tbody')]/tr[1]")).getAttribute("innerHTML");
                System.out.println(html);
            } catch (Exception e) {
                System.out.println("Could not get row HTML: " + e.getMessage());
            }
        }
        Assert.assertTrue(adminOrgPage.isToggleIconDisplayed(),
            "Toggle status icon should be visible in the org table");

        int toggleCount = adminOrgPage.getToggleIconCount();
        int rowCount = adminOrgPage.getVisibleRowCount();
        System.out.println("Toggle icons: " + toggleCount + " | Table rows: " + rowCount);

        Assert.assertTrue(toggleCount > 0,
            "There should be at least one toggle icon on the page");
        System.out.println("PASS — Toggle icons are visible");
    }

    @Test(priority = 6, description = "Toggle shows confirmation dialog, clicking No cancels")
    public void verifyToggleDialogAndCancelWithNo() throws InterruptedException {
        initialToggleClass = adminOrgPage.getFirstToggleIconClass();
        System.out.println("Initial toggle class: " + initialToggleClass);

        adminOrgPage.clickFirstToggleIcon();

        Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(),
            "Confirmation dialog should appear after clicking toggle icon");

        String dialogText = adminOrgPage.getConfirmDialogText();
        System.out.println("Dialog message: " + dialogText);
        Assert.assertFalse(dialogText.isEmpty(),
            "Confirmation dialog should have a message");

        adminOrgPage.clickConfirmNo();
        adminOrgPage.waitForAllDialogsToClose();

        String afterCancelClass = adminOrgPage.getFirstToggleIconClass();
        System.out.println("Toggle class after No: " + afterCancelClass);
        Assert.assertEquals(afterCancelClass, initialToggleClass,
            "Status should remain unchanged after clicking 'No'");

        System.out.println("PASS — Dialog appears, 'No' cancels without change");
    }

    @Test(priority = 7, description = "Deactivate org by clicking Yes")
    public void verifyDeactivateOrg() throws InterruptedException {
        String beforeClass = adminOrgPage.getFirstToggleIconClass();
        System.out.println("Before deactivate: " + beforeClass);

        adminOrgPage.clickFirstToggleIcon();
        Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(), "Dialog should appear");
        adminOrgPage.clickConfirmYes();
        adminOrgPage.waitForAllDialogsToClose();

        // Wait explicitly for the backend to respond and the table to refresh the button state
        String afterClass = adminOrgPage.waitForToggleStatusToChange(beforeClass);
        System.out.println("After deactivate: " + afterClass);
        
        Assert.assertNotEquals(afterClass, beforeClass,
            "Status should change after deactivation. Before: " + beforeClass + " After: " + afterClass);

        System.out.println("PASS — Org deactivated, status updated in table");
    }

    @Test(priority = 8, description = "Re-activate org by clicking Yes (restore original state)")
    public void verifyReactivateOrg() throws InterruptedException {
        String beforeClass = adminOrgPage.getFirstToggleIconClass();
        System.out.println("Before reactivate: " + beforeClass);

        adminOrgPage.clickFirstToggleIcon();
        Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(), "Dialog should appear");
        adminOrgPage.clickConfirmYes();
        adminOrgPage.waitForAllDialogsToClose();

        // Wait explicitly for the backend to respond and the table to refresh the button state
        String afterClass = adminOrgPage.waitForToggleStatusToChange(beforeClass);
        System.out.println("After reactivate: " + afterClass);
        
        Assert.assertNotEquals(afterClass, beforeClass,
            "Status should change after reactivation. Before: " + beforeClass + " After: " + afterClass);
        Assert.assertEquals(afterClass, initialToggleClass,
            "Should be back to original state. Expected: " + initialToggleClass + " Got: " + afterClass);

        System.out.println("PASS — Org reactivated, back to original state");
    }
}
