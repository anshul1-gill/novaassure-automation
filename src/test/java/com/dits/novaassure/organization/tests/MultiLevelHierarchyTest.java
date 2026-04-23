package com.dits.novaassure.organization.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class MultiLevelHierarchyTest extends BaseTest {

	private AdminOrganizationPage adminOrgPage;

	private String orgTitle;
	private String orgDomain;
	private String pagesTitle;
	private String subjectPrefix;
	private String orgEmail;
	private String orgOrgEmail;
	private String orgAddress;
	private String orgPhone;
	private String smtpHost;
	private String smtpPort;
	private String smtpUsername;
	private String smtpPassword;
	private String levelOneLabel;
	private String levelTwoLabel;
	private String levelThreeLabel;
	private String updatedLevelThreeLabel;
	private String bulkImportCsvPath;

	@BeforeClass
	public void setUp() throws InterruptedException {
		String email = prop.getProperty("email").trim();
		String password = prop.getProperty("password").trim();
		dashboardPage = loginPage.doLogin(email, password);
		Thread.sleep(3000);
		System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

		dashboardPage.switchToAdmin();
		Thread.sleep(2000);

		adminOrgPage = new AdminOrganizationPage(driver);

		orgTitle = RandomDataGenerator.orgTitle();
		orgDomain = RandomDataGenerator.orgDomain();
		pagesTitle = RandomDataGenerator.pagesTitle();
		subjectPrefix = RandomDataGenerator.subjectPrefix();
		orgEmail = RandomDataGenerator.email();
		orgOrgEmail = RandomDataGenerator.email();
		orgAddress = RandomDataGenerator.address();
		orgPhone = RandomDataGenerator.phoneNumberPlain();
		smtpHost = "smtp.ditstek.com";
		smtpPort = "587";
		smtpUsername = RandomDataGenerator.email("ditstek.com");
		smtpPassword = prop.getProperty("smtp.password", "TempSmtpPass123!").trim();
		levelOneLabel = "Area " + RandomDataGenerator.randomInt(100, 999);
		levelTwoLabel = "Business Unit " + RandomDataGenerator.randomInt(100, 999);
		levelThreeLabel = "Division " + RandomDataGenerator.randomInt(100, 999);
		updatedLevelThreeLabel = "Division Updated " + RandomDataGenerator.randomInt(100, 999);
		bulkImportCsvPath = System.getProperty("user.dir") + "/src/test/resources/sample_hierarchy.csv";

		System.out.println("======= MULTI-LEVEL HIERARCHY TEST DATA =======");
		System.out.println("Title          : " + orgTitle);
		System.out.println("Domain         : " + orgDomain);
		System.out.println("Pages Title    : " + pagesTitle);
		System.out.println("Subject Prefix : " + subjectPrefix);
		System.out.println("Email          : " + orgEmail);
		System.out.println("Org Email      : " + orgOrgEmail);
		System.out.println("Address        : " + orgAddress);
		System.out.println("Phone          : " + orgPhone);
		System.out.println("SMTP Host      : " + smtpHost);
		System.out.println("SMTP Port      : " + smtpPort);
		System.out.println("SMTP Username  : " + smtpUsername);
		System.out.println("SMTP Password  : [MASKED]");
		System.out.println("Level 1 Label  : " + levelOneLabel);
		System.out.println("Level 2 Label  : " + levelTwoLabel);
		System.out.println("Level 3 Label  : " + levelThreeLabel);
		System.out.println("Updated Level 3: " + updatedLevelThreeLabel);
		System.out.println("Bulk Import CSV: " + bulkImportCsvPath);
		System.out.println("================================================");
	}

	@Test(priority = 1, description = "Verify Admin panel loads after switching role")
	public void verifyAdminPanelLoaded() {
		String currentUrl = driver.getCurrentUrl();
		System.out.println("Admin URL: " + currentUrl);
		Assert.assertTrue(currentUrl.contains("admin"),
				"Should be on admin page after switching role. URL: " + currentUrl);
	}

	@Test(priority = 2, description = "Navigate to Organizations page")
	public void verifyNavigateToOrganizations() throws InterruptedException {
		adminOrgPage.navigateToOrganizations();
		Thread.sleep(2000);

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Organizations URL: " + currentUrl);
		Assert.assertTrue(currentUrl.contains("organizations"),
				"Should be on organizations page. URL: " + currentUrl);
	}

	@Test(priority = 3, description = "Open Add Organization form for multi-level hierarchy flow",
			dependsOnMethods = "verifyNavigateToOrganizations")
	public void verifyAddOrganizationFormLoads() throws InterruptedException {
		adminOrgPage.clickAddOrganization();

		Assert.assertTrue(adminOrgPage.isAddFormDisplayed(),
				"Add Organization form should be displayed. URL: " + driver.getCurrentUrl());
		System.out.println("Add Organization form loaded successfully");
	}

	@Test(priority = 4, description = "Create organization first before updating hierarchy type",
			dependsOnMethods = "verifyAddOrganizationFormLoads")
	public void verifyCreateOrganizationForHierarchyFlow() throws InterruptedException {
		String logoPath = System.getProperty("user.dir") + "/src/test/resources/sample-images/images.jpeg";

		adminOrgPage.fillOrganizationForm("Default", orgTitle, orgDomain, pagesTitle, subjectPrefix, orgEmail,
				orgOrgEmail, orgAddress, orgPhone, smtpHost, smtpPort, smtpUsername, smtpPassword);

		adminOrgPage.uploadLoginLogo(logoPath);
		adminOrgPage.uploadDashboardLogo(logoPath);
		adminOrgPage.uploadSmallDashboardLogo(logoPath);
		adminOrgPage.uploadIconLogo(logoPath);

		adminOrgPage.clickAddButton();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("URL after add submit: " + currentUrl);
		Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
				"Form submission shows validation/errors. URL: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isSuccessMessageDisplayed()
				|| currentUrl.contains("/admin/organizations/detail/")
				|| (currentUrl.contains("/admin/organizations") && !currentUrl.contains("/add")),
				"Expected success message or redirect after creating organization. URL: " + currentUrl);

		System.out.println("Organization '" + orgTitle + "' added successfully for hierarchy edit flow!");
	}

	@Test(priority = 5, description = "Open Edit Organization form for the created organization",
			dependsOnMethods = "verifyCreateOrganizationForHierarchyFlow")
	public void verifyEditOrganizationFormLoadsForHierarchyFlow() throws InterruptedException {
		adminOrgPage.clickEditOrganization();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Edit Organization URL: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isEditFormDisplayed(),
				"Edit Organization form should be displayed. URL: " + currentUrl);
	}

	@Test(priority = 6, description = "Update hierarchy type to MULTI_LEVEL from edit organization form",
			dependsOnMethods = "verifyEditOrganizationFormLoadsForHierarchyFlow")
	public void verifyUpdateHierarchyTypeToMultiLevel() throws InterruptedException {
		adminOrgPage.selectHierarchyType("MULTI_LEVEL");

		String selectedHierarchyType = adminOrgPage.getSelectedHierarchyType();
		System.out.println("Selected hierarchy type on edit form: " + selectedHierarchyType);
		Assert.assertEquals(selectedHierarchyType, "MULTI_LEVEL",
				"Hierarchy type should be set to MULTI_LEVEL on the edit form");

		adminOrgPage.clickEditButton();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("URL after hierarchy update submit: " + currentUrl);
		Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
				"Edit form submission shows validation/errors. URL: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isSuccessMessageDisplayed()
				|| currentUrl.contains("/admin/organizations/detail/")
				|| (currentUrl.contains("/admin/organizations") && !currentUrl.contains("/edit")),
				"Expected success message or redirect after updating hierarchy type. URL: " + currentUrl);
	}

	@Test(priority = 7, description = "Switch the organization from detail page actions dropdown",
			dependsOnMethods = "verifyUpdateHierarchyTypeToMultiLevel")
	public void verifySwitchOrganizationFromActionsDropdown() throws InterruptedException {
		Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
				"Should be on organization detail page before switching organization. URL: " + driver.getCurrentUrl());

		adminOrgPage.openActionsDropdown();
		Assert.assertTrue(adminOrgPage.isSwitchOrganizationLinkDisplayed(),
				"Switch option should be visible inside the actions dropdown");

		adminOrgPage.clickSwitchOrganization();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("URL after switch organization: " + currentUrl);
		Assert.assertFalse(currentUrl.contains("/edit"),
				"After switching organization, user should no longer remain on the edit page. URL: " + currentUrl);
	}

	@Test(priority = 8, description = "Navigate to Organization Level page from sidebar",
			dependsOnMethods = "verifySwitchOrganizationFromActionsDropdown")
	public void verifyNavigateToOrganizationLevel() throws InterruptedException {
		adminOrgPage.navigateToOrganizationLevel();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Organization Level URL: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isOrganizationLevelPageDisplayed(),
				"Organization Level page should be displayed after sidebar navigation. URL: " + currentUrl);
	}

	@Test(priority = 9, description = "Add first hierarchy level on Organization Level page",
			dependsOnMethods = "verifyNavigateToOrganizationLevel")
	public void verifyAddFirstOrganizationLevel() throws InterruptedException {
		adminOrgPage.addOrganizationLevel(levelOneLabel, "0", true, true, true);
		Assert.assertTrue(adminOrgPage.isOrganizationLevelVisible(levelOneLabel),
				"First organization level should be visible after adding: " + levelOneLabel);
		System.out.println("Added first organization level: " + levelOneLabel);
	}

	@Test(priority = 10, description = "Add second hierarchy level on Organization Level page",
			dependsOnMethods = "verifyAddFirstOrganizationLevel")
	public void verifyAddSecondOrganizationLevel() throws InterruptedException {
		adminOrgPage.addOrganizationLevel(levelTwoLabel, "1", true, true, true);
		Assert.assertTrue(adminOrgPage.isOrganizationLevelVisible(levelTwoLabel),
				"Second organization level should be visible after adding: " + levelTwoLabel);
		System.out.println("Added second organization level: " + levelTwoLabel);
	}

	@Test(priority = 11, description = "Add third hierarchy level on Organization Level page",
			dependsOnMethods = "verifyAddSecondOrganizationLevel")
	public void verifyAddThirdOrganizationLevel() throws InterruptedException {
		adminOrgPage.addOrganizationLevel(levelThreeLabel, "2", true, true, true);
		Assert.assertTrue(adminOrgPage.isOrganizationLevelVisible(levelThreeLabel),
				"Third organization level should be visible after adding: " + levelThreeLabel);
		System.out.println("Added third organization level: " + levelThreeLabel);
	}

	@Test(priority = 12, description = "Edit the third hierarchy level from the listing",
			dependsOnMethods = "verifyAddThirdOrganizationLevel")
	public void verifyEditThirdOrganizationLevel() throws InterruptedException {
		adminOrgPage.updateOrganizationLevel(levelThreeLabel, updatedLevelThreeLabel, "2", true, true, true);

		Assert.assertTrue(adminOrgPage.isOrganizationLevelVisible(updatedLevelThreeLabel),
				"Updated organization level should be visible after editing: " + updatedLevelThreeLabel);
		Assert.assertFalse(adminOrgPage.isOrganizationLevelVisible(levelThreeLabel),
				"Old organization level label should not remain visible after editing: " + levelThreeLabel);
		System.out.println("Edited third organization level: " + updatedLevelThreeLabel);
	}

	@Test(priority = 13, description = "Delete the updated hierarchy level from the listing",
			dependsOnMethods = "verifyEditThirdOrganizationLevel")
	public void verifyDeleteUpdatedOrganizationLevel() throws InterruptedException {
		adminOrgPage.deleteOrganizationLevel(updatedLevelThreeLabel);

		Assert.assertFalse(adminOrgPage.isOrganizationLevelVisible(updatedLevelThreeLabel),
				"Updated organization level should not be visible after deleting: " + updatedLevelThreeLabel);
		System.out.println("Deleted updated organization level: " + updatedLevelThreeLabel);
	}

	@Test(priority = 14, description = "Bulk import hierarchy levels from CSV",
			dependsOnMethods = "verifyDeleteUpdatedOrganizationLevel")
	public void verifyBulkImportHierarchyLevels() throws InterruptedException {
		adminOrgPage.bulkImportHierarchy(bulkImportCsvPath);

		Assert.assertFalse(adminOrgPage.isBulkImportDialogDisplayed(),
				"Bulk import dialog should close after importing the CSV");
		Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
				"Bulk import should not show an error message after importing the CSV");
		System.out.println("Bulk import completed successfully with CSV: " + bulkImportCsvPath);
	}

	@AfterClass(alwaysRun = true)
	public void assertDeferredFailures() {
		softAssert.assertAll();
	}
}
