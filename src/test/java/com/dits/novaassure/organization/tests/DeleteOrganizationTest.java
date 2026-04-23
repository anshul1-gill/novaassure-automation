package com.dits.novaassure.organization.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class DeleteOrganizationTest extends BaseTest {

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

		System.out.println("======= DELETE FLOW TEST DATA =======");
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
		System.out.println("=====================================");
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

	@Test(priority = 3, description = "Create a temporary organization for delete flow",
			dependsOnMethods = "verifyNavigateToOrganizations")
	public void verifyCreateOrganizationForDeleteFlow() throws InterruptedException {
		adminOrgPage.clickAddOrganization();
		Assert.assertTrue(adminOrgPage.isAddFormDisplayed(),
				"Add Organization form should be displayed. URL: " + driver.getCurrentUrl());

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

		adminOrgPage.navigateToOrganizationsDirectly();
		Thread.sleep(2000);
	}

	@Test(priority = 4, description = "Verify the created organization is visible in listing",
			dependsOnMethods = "verifyCreateOrganizationForDeleteFlow")
	public void verifyCreatedOrganizationIsVisibleInListing() throws InterruptedException {
		adminOrgPage.searchOrganization(orgTitle);

		int filteredCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Search results for '" + orgTitle + "': " + filteredCount);

		Assert.assertTrue(filteredCount > 0,
				"Created organization should appear in search results for title: " + orgTitle);
		Assert.assertTrue(adminOrgPage.isOrgVisibleInTable(orgTitle),
				"Created organization should be visible in the table: " + orgTitle);
	}

	@Test(priority = 5, description = "Verify delete alert appears and cancel keeps organization",
			dependsOnMethods = "verifyCreatedOrganizationIsVisibleInListing")
	public void verifyDeleteOrganizationCancelFlow() throws InterruptedException {
		adminOrgPage.clickOrganizationByTitle(orgTitle);
		Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
				"Should be on organization detail page before delete cancel flow. URL: " + driver.getCurrentUrl());
		Assert.assertTrue(adminOrgPage.isDeleteOrganizationButtonDisplayed(),
				"Delete action should be visible on organization detail page");

		String detailUrlBeforeCancel = driver.getCurrentUrl();
		adminOrgPage.clickDeleteOrganization();

		Assert.assertTrue(adminOrgPage.isBrowserAlertDisplayed(),
				"Delete action should trigger a browser confirmation alert");

		String alertText = adminOrgPage.getBrowserAlertText();
		System.out.println("Delete alert text: " + alertText);
		Assert.assertFalse(alertText.isBlank(), "Delete confirmation alert text should not be blank");

		adminOrgPage.dismissBrowserAlert();
		Assert.assertEquals(driver.getCurrentUrl(), detailUrlBeforeCancel,
				"After cancelling delete, user should remain on the same detail page");

		adminOrgPage.navigateToOrganizationsDirectly();
		Thread.sleep(2000);
		adminOrgPage.searchOrganization(orgTitle);
		Assert.assertTrue(adminOrgPage.isOrgVisibleInTable(orgTitle),
				"Organization should still exist after cancelling delete");
	}

	@Test(priority = 6, description = "Verify organization can be deleted successfully",
			dependsOnMethods = "verifyDeleteOrganizationCancelFlow")
	public void verifyDeleteOrganizationConfirmFlow() throws InterruptedException {
		adminOrgPage.clickOrganizationByTitle(orgTitle);
		Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
				"Should be on organization detail page before confirming delete. URL: " + driver.getCurrentUrl());

		adminOrgPage.clickDeleteOrganization();
		Assert.assertTrue(adminOrgPage.isBrowserAlertDisplayed(),
				"Delete action should trigger a browser confirmation alert");

		adminOrgPage.acceptBrowserAlert();
		adminOrgPage.waitForDeleteCompletion();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("URL after delete confirm: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isSuccessMessageDisplayed()
				|| (currentUrl.contains("/admin/organizations") && !currentUrl.contains("/detail/")),
				"Expected success message or redirect back to organizations list after delete. URL: " + currentUrl);
	}

	@Test(priority = 7, description = "Verify deleted organization is no longer visible in listing",
			dependsOnMethods = "verifyDeleteOrganizationConfirmFlow")
	public void verifyDeletedOrganizationIsRemovedFromListing() throws InterruptedException {
		adminOrgPage.navigateToOrganizationsDirectly();
		Thread.sleep(2000);
		adminOrgPage.searchOrganization(orgTitle);

		int filteredCount = adminOrgPage.getVisibleRowCount();
		System.out.println("Search results after delete for '" + orgTitle + "': " + filteredCount);

		Assert.assertEquals(filteredCount, 0,
				"Deleted organization should not appear in search results for title: " + orgTitle);
		Assert.assertFalse(adminOrgPage.isOrgVisibleInTable(orgTitle),
				"Deleted organization row should no longer be visible in the table");
	}
}
