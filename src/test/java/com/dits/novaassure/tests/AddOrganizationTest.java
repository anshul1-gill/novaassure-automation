package com.dits.novaassure.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AddOrganizationTest extends BaseTest {

    private AdminOrganizationPage adminOrgPage;

    // Random test data — generated once per run so all logs are traceable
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
        // Step 1: Login with valid credentials
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        Thread.sleep(3000);
        System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

        // Step 2: Switch to Admin role
        dashboardPage.switchToAdmin();
        Thread.sleep(2000);

        // Step 3: Initialize page object
        adminOrgPage = new AdminOrganizationPage(driver);

        // Step 4: Generate random test data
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
        smtpPassword = "SmtpPass" + RandomDataGenerator.randomInt(1000, 9999);

        System.out.println("======= RANDOM TEST DATA =======");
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
        System.out.println("SMTP Password  : " + smtpPassword);
        System.out.println("================================");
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

    @Test(priority = 3, description = "Click Add Organization and verify form loads")
    public void verifyAddOrganizationFormLoads() throws InterruptedException {
        adminOrgPage.clickAddOrganization();

        Assert.assertTrue(adminOrgPage.isAddFormDisplayed(),
                "Add Organization form should be displayed. URL: " + driver.getCurrentUrl());
        System.out.println("Add Organization form loaded successfully");
    }

    @Test(priority = 4, description = "Fill and submit Add Organization form with random data")
    public void verifyAddOrganization() throws InterruptedException {
        // Sample logo image path (same image used for all 4 logo uploads)
        String logoPath = System.getProperty("user.dir")
                + "/src/test/resources/sample-images/images.jpeg";

        // Fill the form with randomly generated test data
        adminOrgPage.fillOrganizationForm(
            "Default",          // Type
            orgTitle,           // Title
            orgDomain,          // Domain
            pagesTitle,         // Pages Title
            subjectPrefix,      // Subject Prefix
            orgEmail,           // Email
            orgOrgEmail,        // Org Email
            orgAddress,         // Address
            orgPhone,           // Phone
            smtpHost,           // SMTP Host
            smtpPort,           // SMTP Port
            smtpUsername,       // SMTP Username
            smtpPassword        // SMTP Password
        );

        // Upload logo images
        adminOrgPage.uploadLoginLogo(logoPath);
        adminOrgPage.uploadDashboardLogo(logoPath);
        adminOrgPage.uploadSmallDashboardLogo(logoPath);
        adminOrgPage.uploadIconLogo(logoPath);

        System.out.println("Form filled with random test data + logos uploaded");

        // Click Add button to submit
        adminOrgPage.clickAddButton();

        // Verify outcome: redirect back OR success message; also confirm no error message
        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL after submit: " + currentUrl);

        Assert.assertFalse(
            adminOrgPage.isErrorMessageDisplayed(),
            "Form submission shows validation/errors. URL: " + currentUrl
        );

        Assert.assertTrue(
            adminOrgPage.isSuccessMessageDisplayed() ||
            (currentUrl.contains("/admin/organizations") && !currentUrl.contains("/add")),
            "Expected success message or redirect back to organizations list. URL: " + currentUrl
        );
        System.out.println("Organization '" + orgTitle + "' added successfully!");
    }
}