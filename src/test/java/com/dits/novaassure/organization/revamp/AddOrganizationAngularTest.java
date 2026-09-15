package com.dits.novaassure.organization.revamp;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPageAngular;
import com.dits.novaassure.utilities.RandomDataGenerator;

/**
 * Add Organization Test (Angular Revamp)
 *
 * Flow:
 *   Login → Switch to Admin → Navigate to Organizations Revamp
 *   → Click Add Organization → Fill form → Upload logos → Submit
 *   → Verify success toast or redirect to listing
 */
public class AddOrganizationAngularTest extends BaseTest {

    private AdminOrganizationPageAngular adminOrgPage;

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

        // 3. Generate random test data (reuses RandomDataGenerator unchanged)
        orgTitle       = RandomDataGenerator.orgTitle();
        orgDomain      = RandomDataGenerator.orgDomain();
        pagesTitle     = RandomDataGenerator.pagesTitle();
        subjectPrefix  = RandomDataGenerator.subjectPrefix();
        orgEmail       = RandomDataGenerator.email();
        orgOrgEmail    = RandomDataGenerator.email();
        orgAddress     = RandomDataGenerator.address();
        orgPhone       = RandomDataGenerator.phoneNumberPlain();
        smtpHost       = "smtp.ditstek.com";
        smtpPort       = "587";
        smtpUsername   = RandomDataGenerator.email("ditstek.com");
        smtpPassword   = prop.getProperty("smtp.password", "TempSmtpPass123!").trim();

        System.out.println("======= ADD TEST DATA (ANGULAR) =======");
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
        System.out.println("=======================================");
    }

    @Test(priority = 1, description = "Verify Admin panel loads after switching role")
    public void verifyAdminPanelLoaded() {
        String currentUrl = driver.getCurrentUrl();
        System.out.println("Admin URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("admin"),
            "Should be on admin page after switching role. URL: " + currentUrl);
        System.out.println("PASS — Admin panel loaded successfully");
    }

    @Test(priority = 2, description = "Navigate to Organizations Revamp page")
    public void verifyNavigateToOrganizations() throws InterruptedException {
        adminOrgPage.navigateToOrganizations();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Organizations URL: " + currentUrl);
        Assert.assertTrue(currentUrl.contains("organization"),
            "Should be on organizations page. URL: " + currentUrl);
        System.out.println("PASS — Organizations page loaded successfully");
    }

    @Test(priority = 3, description = "Click Add Organization and verify form loads")
    public void verifyAddOrganizationFormLoads() throws InterruptedException {
        adminOrgPage.clickAddOrganization();

        Assert.assertTrue(adminOrgPage.isAddFormDisplayed(),
            "Add Organization form should be displayed. URL: " + driver.getCurrentUrl());
        System.out.println("PASS — Add Organization form loaded successfully");
    }

    @Test(priority = 4, description = "Try to add organization without filling to trigger mandatory fields validation")
    public void verifyMandatoryFieldsValidation() throws InterruptedException {
        adminOrgPage.clickAddButton();
        Assert.assertTrue(adminOrgPage.isAddFormDisplayed(), "Form should remain open when mandatory fields are missing.");
        Assert.assertTrue(adminOrgPage.isFormInvalid(), "Form should be marked as invalid.");
        System.out.println("PASS — Mandatory fields validation triggered successfully");
    }

    @Test(priority = 5, description = "Fill and submit Add Organization form with Flat Structure")
    public void verifyAddOrganizationFlatStructure() throws InterruptedException {
        // Logo upload path (reuse existing sample image)
        String logoPath = System.getProperty("user.dir")
            + "/src/test/resources/sample-images/images.jpeg";

        // Fill all text fields + radio buttons
        adminOrgPage.fillOrganizationForm(
            "Default", orgTitle, orgDomain, pagesTitle, subjectPrefix,
            orgEmail, orgOrgEmail, orgAddress, orgPhone,
            smtpHost, smtpPort, smtpUsername, smtpPassword);
        
        // Ensure hierarchy is Flat (which is default, but just to be explicit)
        adminOrgPage.setHierarchyType("FLAT");
        
        // Fill the new API key fields
        adminOrgPage.fillApiKeys("SampleGoogleKey123", "SampleHereKey123");

        // Upload logos
        adminOrgPage.uploadLoginLogo(logoPath);
        adminOrgPage.uploadDashboardLogo(logoPath);
        adminOrgPage.uploadSmallDashboardLogo(logoPath);
        adminOrgPage.uploadIconLogo(logoPath);

        System.out.println("Form filled with random test data (Flat) + logos uploaded");

        // Submit
        adminOrgPage.clickAddButton();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after submit (Flat): " + currentUrl);

        if (adminOrgPage.isErrorMessageDisplayed()) {
            System.err.println("ERROR MESSAGE TOAST (Flat): " + adminOrgPage.getErrorMessageText());
        }
        if (!currentUrl.contains("organization") || currentUrl.contains("/add")) {
            System.err.println("Dumping invalid fields for Add (Flat):");
            adminOrgPage.dumpInvalidFields();
        }

        Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
            "Form submission shows validation/errors. URL: " + currentUrl);

        Assert.assertTrue(
            adminOrgPage.isSuccessMessageDisplayed()
                || (currentUrl.contains("organization") && !currentUrl.contains("/add")),
            "Expected success message or redirect back to organizations list. URL: " + currentUrl);

        System.out.println("PASS — Organization '" + orgTitle + "' (Flat) added successfully!");
    }

    @Test(priority = 6, description = "Fill and submit Add Organization form with Multi-Level Hierarchy")
    public void verifyAddOrganizationMultiLevel() throws InterruptedException {
        // We are on the listing page after previous success. Open the add form again.
        adminOrgPage.clickAddOrganization();
        Assert.assertTrue(adminOrgPage.isAddFormDisplayed(), "Add Organization form should be displayed.");

        String logoPath = System.getProperty("user.dir")
            + "/src/test/resources/sample-images/images.jpeg";

        // Fill all text fields + radio buttons (append 'ML' to unique fields)
        String mlTitle = orgTitle + " ML";
        String mlDomain = orgDomain + "-ml";
        
        adminOrgPage.fillOrganizationForm(
            "Default", mlTitle, mlDomain, pagesTitle + " ML", subjectPrefix + "ML",
            "ml_" + orgEmail, "ml_" + orgOrgEmail, orgAddress, orgPhone,
            smtpHost, smtpPort, smtpUsername, smtpPassword);
        
        // Set hierarchy to Multi-Level
        adminOrgPage.setHierarchyType("MULTI_LEVEL");
        
        // Fill the new API key fields
        adminOrgPage.fillApiKeys("SampleGoogleKeyML", "SampleHereKeyML");

        // Upload logos
        adminOrgPage.uploadLoginLogo(logoPath);
        adminOrgPage.uploadDashboardLogo(logoPath);
        adminOrgPage.uploadSmallDashboardLogo(logoPath);
        adminOrgPage.uploadIconLogo(logoPath);

        System.out.println("Form filled with random test data (Multi-Level) + logos uploaded");

        // Submit
        adminOrgPage.clickAddButton();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after submit (Multi-Level): " + currentUrl);

        Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
            "Form submission shows validation/errors. URL: " + currentUrl);

        Assert.assertTrue(
            adminOrgPage.isSuccessMessageDisplayed()
                || (currentUrl.contains("organization") && !currentUrl.contains("/add")),
            "Expected success message or redirect back to organizations list. URL: " + currentUrl);

        System.out.println("PASS — Organization '" + mlTitle + "' (Multi-Level) added successfully!");
    }

    @Test(priority = 7, description = "Search and Edit the recently added organization")
    public void verifyEditOrganization() throws InterruptedException {
        // Go back to organizations list via UI if not already there
        String url = driver.getCurrentUrl();
        if (!url.endsWith("organization-list") && !url.endsWith("organizations")) {
            adminOrgPage.navigateToOrganizations();
        }

        // Search for the added organization
        adminOrgPage.clearSearch();
        adminOrgPage.searchOrganization(orgTitle);

        // Click on it
        adminOrgPage.clickFirstOrganization();

        // Click Edit
        adminOrgPage.clickEditOrganization();

        // Fill with updated data
        String updatedTitle = orgTitle + " Updated";
        adminOrgPage.fillEditOrganizationForm(
            updatedTitle, orgDomain, pagesTitle, subjectPrefix,
            orgEmail, orgOrgEmail, orgAddress, orgPhone,
            smtpHost, smtpPort, smtpUsername, smtpPassword);
        
        // Save
        adminOrgPage.clickUpdateButton();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after update: " + currentUrl);

        if (adminOrgPage.isErrorMessageDisplayed()) {
            System.err.println("ERROR MESSAGE TOAST (Edit): " + adminOrgPage.getErrorMessageText());
        }
        if (!currentUrl.contains("organization") || currentUrl.contains("/edit") || currentUrl.contains("/add")) {
            System.err.println("Dumping invalid fields for Edit:");
            adminOrgPage.dumpInvalidFields();
        }

        Assert.assertFalse(adminOrgPage.isErrorMessageDisplayed(),
            "Form update shows validation/errors. URL: " + currentUrl);

        Assert.assertTrue(
            adminOrgPage.isSuccessMessageDisplayed()
                || (currentUrl.contains("organization") && !currentUrl.contains("/edit")),
            "Expected success message or redirect back to organizations list. URL: " + currentUrl);

        System.out.println("PASS — Organization '" + updatedTitle + "' updated successfully!");
    }
}
