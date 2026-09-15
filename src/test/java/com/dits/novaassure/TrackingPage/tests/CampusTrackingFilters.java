package com.dits.novaassure.TrackingPage.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.AdminOrganizationPage;
import com.dits.novaassure.pages.CustomerRevamp;
import com.dits.novaassure.pages.DashboardPage;
import com.dits.novaassure.pages.TrackingPage;

public class CampusTrackingFilters extends BaseTest {

    private static final String ORGANIZATION_NAME = "Nova Assure";
    private static final String CUSTOMER_NAME = "Air quality";
    private static final String CAMPUS_NODE = "Campus";
    private static final String HOME_NODE = "ECKER HOME";

    private AdminOrganizationPage adminOrganizationPage;
    private CustomerRevamp customerRevamp;
    private TrackingPage trackingPage;
    private DashboardPage currentDashboardPage;

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();

        dashboardPage = loginPage.doLogin(email, password);
        currentDashboardPage = new DashboardPage(driver);
        adminOrganizationPage = new AdminOrganizationPage(driver);
        customerRevamp = new CustomerRevamp(driver);
        trackingPage = new TrackingPage(driver);

        currentDashboardPage.switchToAdmin();
        adminOrganizationPage.navigateToOrganizations();
        adminOrganizationPage.searchOrganization(ORGANIZATION_NAME);
        adminOrganizationPage.clickOrganizationByTitle(ORGANIZATION_NAME);
        adminOrganizationPage.openActionsDropdown();
        adminOrganizationPage.clickSwitchOrganization();

        customerRevamp.navigateToCustomersRevamp();
        customerRevamp.searchCustomer(CUSTOMER_NAME);
        customerRevamp.clickSwitchToCustomerByName(CUSTOMER_NAME);

        loginPage = new DashboardPage(driver).logout();
        dashboardPage = loginPage.doLogin(email, password);
        currentDashboardPage = new DashboardPage(driver);
        trackingPage.openTrackingFromSidebar();
    }

    @Test(priority = 1, description = "Verify Campus customer tracking tree can be opened for Air quality")
    public void verifyCampusCustomerTrackingTreeFlow() throws InterruptedException {
        trackingPage.selectTreeNode(CAMPUS_NODE);
        trackingPage.expandTreeNode(HOME_NODE);
        trackingPage.selectTreeNode(HOME_NODE);

        Assert.assertTrue(trackingPage.isTreeNodeVisible(CAMPUS_NODE),
                "Campus node should be visible on Tracking page.");
        Assert.assertTrue(trackingPage.isTreeNodeVisible(HOME_NODE),
                "ECKER HOME node should be visible on Tracking page.");
    }
}
