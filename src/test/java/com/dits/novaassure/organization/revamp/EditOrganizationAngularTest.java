package com.dits.novaassure.organization.revamp;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPageAngular;
import com.dits.novaassure.utilities.RandomDataGenerator;

/**
 * Edit Organization Test (Angular Revamp)
 *
 * Flow:
 *   Login → Switch to Admin → Navigate to Organizations
 *   → Click first organization → Click Edit → Fill form with new data
 *   → Submit → Verify success toast or redirect
 */
public class EditOrganizationAngularTest extends BaseTest {

    private AdminOrganizationPageAngular adminOrgPage;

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

        // 3. Generate new random data for editing
        newTitle       = RandomDataGenerator.orgTitle();
        newDomain      = RandomDataGenerator.orgDomain();
        newPagesTitle  = RandomDataGenerator.pagesTitle();
        newSubjectPrefix = RandomDataGenerator.subjectPrefix();
        newEmail       = RandomDataGenerator.email();
        newOrgEmail    = RandomDataGenerator.email();
        newAddress     = RandomDataGenerator.address();
        newPhone       = RandomDataGenerator.phoneNumberPlain();
        newSmtpHost    = "smtp.ditstek.com";
        newSmtpPort    = "587";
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
        System.out.println("PASS — Admin panel loaded successfully");
    }

    @Test(priority = 2, description = "Navigate to Organizations page")
    public void verifyNavigateToOrganizations() throws InterruptedException {
        adminOrgPage.navigateToOrganizations();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Organizations URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("organizations"),
            "Should be on organizations page. URL: " + currentUrl);
        System.out.println("PASS — Organizations page loaded successfully");
    }

    @Test(priority = 3, description = "Click the first organization and verify detail page opens")
    public void verifyClickFirstOrganization() throws InterruptedException {
        adminOrgPage.clickFirstOrganization();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("After clicking first org. URL: " + currentUrl);
        Assert.assertTrue(adminOrgPage.isDetailPageDisplayed(),
            "Should be on organization detail page. URL: " + currentUrl);
        System.out.println("PASS — Organization detail page loaded successfully");
    }

    @Test(priority = 4, description = "Click Edit and verify edit form loads")
    public void verifyEditFormLoads() throws InterruptedException {
        adminOrgPage.clickEditOrganization();

        Assert.assertTrue(adminOrgPage.isEditFormDisplayed(),
            "Edit Organization form should be displayed. URL: " + driver.getCurrentUrl());
        System.out.println("PASS — Edit Organization form loaded successfully");
    }

    @Test(priority = 5, description = "Fill and submit Edit Organization form with new random data")
    public void verifyEditOrganization() throws InterruptedException {
        adminOrgPage.fillEditOrganizationForm(
            newTitle, newDomain, newPagesTitle, newSubjectPrefix,
            newEmail, newOrgEmail, newAddress, newPhone,
            newSmtpHost, newSmtpPort, newSmtpUsername, newSmtpPassword);

        System.out.println("Edit form filled with new random test data");

        adminOrgPage.clickUpdateButton();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after edit submit: " + currentUrl);

        Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
            "Edit form submission shows validation/errors. URL: " + currentUrl);

        Assert.assertTrue(
            adminOrgPage.isSuccessMessageDisplayed()
                || (currentUrl.contains("/organizations") && !currentUrl.contains("/edit")),
            "Expected success message or redirect after editing. URL: " + currentUrl);

        System.out.println("PASS — Organization '" + newTitle + "' edited successfully!");
    }
}