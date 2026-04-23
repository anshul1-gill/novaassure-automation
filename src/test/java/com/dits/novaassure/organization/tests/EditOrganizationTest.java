package com.dits.novaassure.organization.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class EditOrganizationTest extends BaseTest {

	private AdminOrganizationPage adminOrgPage;

	// Store the org ID we're editing so we can verify the correct org later
	private String editedOrgId;

	// New random test data for editing — generated once per run
	private String newTitle;
	private String newDomain;
	private String newPagesTitle;
	private String newSubjectPrefix;
	private String newEmail;
	private String newOrgEmail;
	private String newAddress;
	private String newPhone;
	private String newSmtpHost;
	private String newSmtpPort;
	private String newSmtpUsername;
	private String newSmtpPassword;

	@BeforeClass
	public void setUp() throws InterruptedException {
		// Step 1: Login with valid credentials
		String email = prop.getProperty("email").trim();
		String password = prop.getProperty("password").trim();
		dashboardPage = loginPage.doLogin(email, password);
		Thread.sleep(3000);
		System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

		// Step 2: Switch to Admin panel
		dashboardPage.switchToAdmin();
		Thread.sleep(2000);

		adminOrgPage = new AdminOrganizationPage(driver);

		// Step 3: Generate new random data for editing
		newTitle = RandomDataGenerator.orgTitle();
		newDomain = RandomDataGenerator.orgDomain();
		newPagesTitle = RandomDataGenerator.pagesTitle();
		newSubjectPrefix = RandomDataGenerator.subjectPrefix();
		newEmail = RandomDataGenerator.email();
		newOrgEmail = RandomDataGenerator.email();
		newAddress = RandomDataGenerator.address();
		newPhone = RandomDataGenerator.phoneNumberPlain();
		newSmtpHost = "smtp.ditstek.com";
		newSmtpPort = "587";
		newSmtpUsername = RandomDataGenerator.email("ditstek.com");
		newSmtpPassword = prop.getProperty("smtp.password", "TempSmtpPass123!").trim();

		System.out.println("======= EDIT TEST DATA (NEW VALUES) =======");
		System.out.println("New Title          : " + newTitle);
		System.out.println("New Domain         : " + newDomain);
		System.out.println("New Pages Title    : " + newPagesTitle);
		System.out.println("New Subject Prefix : " + newSubjectPrefix);
		System.out.println("New Email          : " + newEmail);
		System.out.println("New Org Email      : " + newOrgEmail);
		System.out.println("New Address        : " + newAddress);
		System.out.println("New Phone          : " + newPhone);
		System.out.println("New SMTP Host      : " + newSmtpHost);
		System.out.println("New SMTP Port      : " + newSmtpPort);
		System.out.println("New SMTP Username  : " + newSmtpUsername);
		System.out.println("New SMTP Password  : [MASKED]");
		System.out.println("============================================");
	}

	@Test(priority = 1, description = "Verify Admin panel loads after switching role")
	public void verifyAdminPanelLoaded() {
		String currentUrl = driver.getCurrentUrl();
		System.out.println("Admin URL: " + currentUrl);
		Assert.assertTrue(currentUrl.contains("admin"),
				"Should be on admin page after switching role. URL: " + currentUrl);
		System.out.println("Admin panel loaded successfully");
	}

	@Test(priority = 2, description = "Navigate to Organizations page")
	public void verifyNavigateToOrganizations() throws InterruptedException {
		adminOrgPage.navigateToOrganizations();
		Thread.sleep(2000);

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Organizations URL: " + currentUrl);
		Assert.assertTrue(currentUrl.contains("organizations"),
				"Should be on organizations page. URL: " + currentUrl);
		System.out.println("Organizations page loaded successfully");
	}

	@Test(priority = 3, description = "Click the first (top/newest) organization and verify detail page opens")
	public void verifyClickFirstOrganization() throws InterruptedException {
		adminOrgPage.clickFirstOrganization();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Detail page URL: " + currentUrl);
		Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
				"Should be on organization detail page. URL: " + currentUrl);
		System.out.println("Organization detail page loaded successfully");
	}

	@Test(priority = 4, description = "Click Edit icon and verify edit form loads")
	public void verifyEditFormLoads() throws InterruptedException {
		adminOrgPage.clickEditOrganization();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("Edit form URL: " + currentUrl);

		// Extract the org ID from the edit URL (e.g., /admin/organizations/edit/68 → "68")
		editedOrgId = currentUrl.replaceAll(".*/edit/(\\d+).*", "$1");
		System.out.println("Editing Organization ID: " + editedOrgId);

		Assert.assertTrue(adminOrgPage.isEditFormDisplayed(),
				"Edit Organization form should be displayed. URL: " + currentUrl);
		System.out.println("Edit Organization form loaded successfully");
	}

	@Test(priority = 5, description = "Fill and submit Edit Organization form with new random data")
	public void verifyEditOrganization() throws InterruptedException {

		adminOrgPage.fillEditOrganizationForm(newTitle, newDomain, newPagesTitle, newSubjectPrefix,
				newEmail, newOrgEmail, newAddress, newPhone,
				newSmtpHost, newSmtpPort, newSmtpUsername, newSmtpPassword);

		System.out.println("Edit form filled with new random test data");

		adminOrgPage.clickEditButton();

		String currentUrl = driver.getCurrentUrl();
		System.out.println("URL after edit submit: " + currentUrl);

		Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
				"Edit form submission shows validation/errors. URL: " + currentUrl);

		Assert.assertTrue(adminOrgPage.isSuccessMessageDisplayed()
				|| currentUrl.contains("/admin/organizations/detail/")
				|| (currentUrl.contains("/admin/organizations") && !currentUrl.contains("/edit")),
				"Expected success message or redirect after editing. URL: " + currentUrl);

		System.out.println("Organization edited successfully!");
	}

	@Test(priority = 6, description = "Verify edited values are displayed correctly on the detail page")
	public void verifyEditedValuesOnDetailPage() throws InterruptedException {
		// Navigate directly to the detail page of the org we just edited using its ID
		String detailUrl = "https://fleet.dev.novaassure.com/admin/organizations/detail/" + editedOrgId;
		System.out.println("Navigating to edited org detail page: " + detailUrl);
		driver.get(detailUrl);
		Thread.sleep(2000);

		Thread.sleep(1000);
		Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
				"Should be on detail page for verification. URL: " + driver.getCurrentUrl());

		// Verify updated values on the detail page
		String actualTitle = adminOrgPage.getDetailTitle();
		String actualDomain = adminOrgPage.getDetailDomain();
		String actualPagesTitle = adminOrgPage.getDetailPagesTitle();

		System.out.println("======= POST-EDIT VERIFICATION =======");
		System.out.println("Expected Title      : " + newTitle);
		System.out.println("Actual Title        : " + actualTitle);
		System.out.println("Expected Domain     : " + newDomain);
		System.out.println("Actual Domain       : " + actualDomain);
		System.out.println("Expected Pages Title: " + newPagesTitle);
		System.out.println("Actual Pages Title  : " + actualPagesTitle);
		System.out.println("=======================================");

		Assert.assertEquals(actualTitle, newTitle,
				"Title should be updated to: " + newTitle + " but was: " + actualTitle);

		Assert.assertEquals(actualDomain, newDomain,
				"Domain should be updated to: " + newDomain + " but was: " + actualDomain);

		Assert.assertEquals(actualPagesTitle, newPagesTitle,
				"Pages Title should be updated to: " + newPagesTitle + " but was: " + actualPagesTitle);

		System.out.println("All edited values verified successfully on the detail page!");
	}
}
