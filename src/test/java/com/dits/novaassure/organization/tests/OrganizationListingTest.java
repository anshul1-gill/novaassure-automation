package com.dits.novaassure.organization.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;

/**
 * Organization Listing Page Tests
 *
 * Covers:
 *   Section 12 — Search Functionality (NOVA_ORG_084–092)
 *   Section 13 — Toggle Activate/Deactivate (NOVA_ORG_093–105)
 *
 * Pre-condition: Logged in as Admin, on Organizations listing page.
 * Search data is pulled dynamically from the listing table.
 */
public class OrganizationListingTest extends BaseTest {

	private AdminOrganizationPage adminOrgPage;

	// Dynamic data captured from the listing page
	private String firstOrgTitle;   // Full title from first row
	private String partialTitle;    // First 4 chars for partial search
	private int initialRowCount;
	private String initialToggleClass;

	@BeforeClass
	public void setUp() throws InterruptedException {
		// Step 1: Login
		String email = prop.getProperty("email").trim();
		String password = prop.getProperty("password").trim();
		dashboardPage = loginPage.doLogin(email, password);
		Thread.sleep(3000);
		System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

		// Step 2: Switch to Admin
		dashboardPage.switchToAdmin();
		Thread.sleep(2000);

		adminOrgPage = new AdminOrganizationPage(driver);

		// Step 3: Navigate to Organizations listing page
		adminOrgPage.navigateToOrganizations();
		Thread.sleep(2000);

		// Step 4: Capture dynamic data from the table
		initialRowCount = adminOrgPage.getVisibleRowCount();
		firstOrgTitle = adminOrgPage.getFirstOrgTitleText();
		partialTitle = firstOrgTitle.length() >= 4 ? firstOrgTitle.substring(0, 4) : firstOrgTitle;

		System.out.println("======= LISTING PAGE TEST SETUP =======");
		System.out.println("URL         : " + driver.getCurrentUrl());
		System.out.println("Row count   : " + initialRowCount);
		System.out.println("1st org title: " + firstOrgTitle);
		System.out.println("Partial term : " + partialTitle);
		System.out.println("========================================");
	}

	// ================================================================
	//  SECTION 12: SEARCH FUNCTIONALITY (NOVA_ORG_084–092)
	// ================================================================

	@Test(priority = 1, description = "NOVA_ORG_084 - Verify search box is visible on listing page")
	public void verifySearchBoxIsVisible() {
		Assert.assertTrue(adminOrgPage.isSearchBoxDisplayed(),
				"Search box should be visible on the organizations listing page");
		System.out.println("NOVA_ORG_084 PASSED — Search box is visible");
	}

	@Test(priority = 2, description = "NOVA_ORG_085 - Search org by exact title from listing",
			dependsOnMethods = "verifySearchBoxIsVisible")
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

		// Clear for next test
		adminOrgPage.clearSearch();
		System.out.println("NOVA_ORG_085 PASSED — Exact title search works with data from listing");
	}

	@Test(priority = 3, description = "NOVA_ORG_086 - Search org by partial title from listing",
			dependsOnMethods = "verifySearchBoxIsVisible")
	public void verifySearchByPartialTitle() throws InterruptedException {
		System.out.println("Searching with partial title: '" + partialTitle + "'");
		adminOrgPage.searchOrganization(partialTitle);

		int filteredCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Results for partial '" + partialTitle + "': " + filteredCount);

		Assert.assertTrue(filteredCount > 0,
				"Partial search '" + partialTitle + "' should return at least one result");

		// Clear for next test
		adminOrgPage.clearSearch();
		System.out.println("NOVA_ORG_086 PASSED — Partial title search works");
	}

	@Test(priority = 4, description = "NOVA_ORG_087 + 088 + 091 - Search with junk data (@#$%&), verify no results, then clear",
			dependsOnMethods = "verifySearchBoxIsVisible")
	public void verifySearchWithJunkData() throws InterruptedException {
		String junkData = "@#$%&";
		System.out.println("Searching with junk data: '" + junkData + "'");
		adminOrgPage.searchOrganization(junkData);

		int filteredCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Results for junk '" + junkData + "': " + filteredCount);

		// NOVA_ORG_087 — No results expected
		Assert.assertEquals(filteredCount, 0,
				"Search for junk data '" + junkData + "' should return 0 results");

		// NOVA_ORG_091 — Page should not crash
		String currentUrl = driver.getCurrentUrl();
		Assert.assertTrue(currentUrl.contains("organizations"),
				"Should still be on organizations page after junk search. URL: " + currentUrl);

		// NOVA_ORG_088 — Clear search restores full list
		adminOrgPage.clearSearch();
		int restoredCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Row count after clearing junk search: " + restoredCount);

		Assert.assertTrue(restoredCount > 0,
				"Full list should be restored after clearing search");

		System.out.println("NOVA_ORG_087/088/091 PASSED — Junk search returns no results, clear restores list");
	}

	// ================================================================
	//  SECTION 13: TOGGLE ACTIVATE/DEACTIVATE (NOVA_ORG_093–105)
	// ================================================================

	@Test(priority = 5, description = "NOVA_ORG_093 - Verify toggle icon is visible for each org")
	public void verifyToggleIconVisible() {
		Assert.assertTrue(adminOrgPage.isToggleIconDisplayed(),
				"Toggle status icon should be visible in the org table");

		int toggleCount = adminOrgPage.getToggleIconCount();
		int rowCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Toggle icons: " + toggleCount + " | Table rows: " + rowCount);

		Assert.assertTrue(toggleCount > 0,
				"There should be at least one toggle icon on the page");
		System.out.println("NOVA_ORG_093 PASSED — Toggle icons are visible");
	}

	@Test(priority = 6, description = "NOVA_ORG_094 + 095 - Toggle shows confirmation dialog, clicking No cancels")
	public void verifyToggleDialogAndCancelWithNo() throws InterruptedException {
		// Capture initial state
		initialToggleClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("Initial toggle class: " + initialToggleClass);

		// Click toggle icon
		adminOrgPage.clickFirstToggleIcon();

		// Verify confirmation dialog appears
		Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(),
				"Confirmation dialog should appear after clicking toggle icon");

		String dialogText = adminOrgPage.getConfirmDialogText();
		System.out.println("Dialog message: " + dialogText);
		Assert.assertFalse(dialogText.isEmpty(),
				"Confirmation dialog should have a message");

		// Click No to cancel
		adminOrgPage.clickConfirmNo();
		adminOrgPage.waitForAllDialogsToClose();

		// Verify status didn't change
		String afterCancelClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("Toggle class after No: " + afterCancelClass);
		Assert.assertEquals(afterCancelClass, initialToggleClass,
				"Status should remain unchanged after clicking 'No'");

		System.out.println("NOVA_ORG_094/095 PASSED — Dialog appears, 'No' cancels without change");
	}

	@Test(priority = 7, description = "NOVA_ORG_096 + 097 - Deactivate org by clicking Yes")
	public void verifyDeactivateOrg() throws InterruptedException {
		String beforeClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("Before deactivate: " + beforeClass);

		// Click toggle → Yes
		adminOrgPage.clickFirstToggleIcon();
		Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(), "Dialog should appear");
		adminOrgPage.clickConfirmYes();
		adminOrgPage.waitForAllDialogsToClose();

		// Verify status changed
		String afterClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("After deactivate: " + afterClass);
		Assert.assertNotEquals(afterClass, beforeClass,
				"Status should change after deactivation. Before: " + beforeClass + " After: " + afterClass);

		System.out.println("NOVA_ORG_096/097 PASSED — Org deactivated, status updated in table");
	}

	@Test(priority = 8, description = "NOVA_ORG_098 + 099 - Re-activate org by clicking Yes (restore original state)")
	public void verifyReactivateOrg() throws InterruptedException {
		String beforeClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("Before reactivate: " + beforeClass);

		// Click toggle → Yes
		adminOrgPage.clickFirstToggleIcon();
		Assert.assertTrue(adminOrgPage.isConfirmDialogDisplayed(), "Dialog should appear");
		adminOrgPage.clickConfirmYes();
		adminOrgPage.waitForAllDialogsToClose();

		// Verify status changed back to original
		String afterClass = adminOrgPage.getFirstToggleIconClass();
		System.out.println("After reactivate: " + afterClass);
		Assert.assertNotEquals(afterClass, beforeClass,
				"Status should change after reactivation. Before: " + beforeClass + " After: " + afterClass);
		Assert.assertEquals(afterClass, initialToggleClass,
				"Should be back to original state. Expected: " + initialToggleClass + " Got: " + afterClass);

		System.out.println("NOVA_ORG_098/099 PASSED — Org reactivated, back to original state");
	}
}
